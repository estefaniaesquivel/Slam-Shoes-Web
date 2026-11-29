package com.slamshoes.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.slamshoes.dto.CarritoItemDTO;
import com.slamshoes.model.Carrito;
import com.slamshoes.model.CarritoDetalle;
import com.slamshoes.model.Oferta;
import com.slamshoes.model.Producto;
import com.slamshoes.model.ProductoTalla;
import com.slamshoes.repository.CarritoDetalleRepository;
import com.slamshoes.repository.CarritoRepository;
import com.slamshoes.repository.ProductoRepository;
import com.slamshoes.repository.ProductoTallaRepository;

// REFACTOR: Extract Class
// RAZON: Antes CarritoController concentraba 5 dependencias (CarritoRepository, CarritoDetalleRepository,
// ProductoTallaRepository, ProductoRepository y OfertaService) y hacía en la capa HTTP el armado de artículos, la
// búsqueda de tallas, la aplicación de ofertas y la sincronización. Ahora toda esa lógica vive en este @Service y el
// controlador solo traduce HTTP a llamadas del servicio
@Service
public class CarritoService implements ICarritoService {

    private final CarritoRepository carritoRepository;
    private final CarritoDetalleRepository carritoDetalleRepository;
    private final ProductoTallaRepository productoTallaRepository;
    private final ProductoRepository productoRepository;
    private final OfertaService ofertaService;

    public CarritoService(CarritoRepository carritoRepository,
                          CarritoDetalleRepository carritoDetalleRepository,
                          ProductoTallaRepository productoTallaRepository,
                          ProductoRepository productoRepository,
                          OfertaService ofertaService) {
        this.carritoRepository = carritoRepository;
        this.carritoDetalleRepository = carritoDetalleRepository;
        this.productoTallaRepository = productoTallaRepository;
        this.productoRepository = productoRepository;
        this.ofertaService = ofertaService;
    }

    @Override
    @Transactional
    public Carrito obtenerCarritoPorUsuario(Long idUsuario) {
        return obtenerOCrearCarrito(idUsuario);
    }

    // Carrito del usuario con los datos listos para mostrarse (se restaura al iniciar sesión)
    @Override
    @Transactional(readOnly = true)
    public List<CarritoItemDTO> obtenerItems(Long idUsuario) {
        Optional<Carrito> carrito = carritoRepository.findByIdUsuario(idUsuario);
        if (carrito.isEmpty()) {
            return List.of();
        }
        // Las ofertas vigentes se consultan UNA vez para todo el carrito (antes, una consulta por artículo)
        Map<Long, Oferta> ofertas = ofertaService.mejorPorProducto(ofertaService.vigentes());
        return carritoDetalleRepository.findByIdCarrito(carrito.get().getIdCarrito()).stream()
                .map(d -> construirCarritoItemDTO(d, ofertas))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CarritoDetalle> obtenerDetalles(Long idCarrito) {
        return carritoDetalleRepository.findByIdCarrito(idCarrito);
    }

    @Override
    @Transactional
    public List<CarritoDetalle> sincronizarCarrito(Long idCarrito, List<CarritoDetalle> nuevosDetalles) {
        Optional<Carrito> existente = carritoRepository.findById(idCarrito);
        Carrito carrito = existente.orElseGet(() -> {
            Carrito sinGuardar = new Carrito();
            sinGuardar.setIdCarrito(idCarrito);
            return sinGuardar;
        });
        carrito.reemplazarDetalles(nuevosDetalles);

        // Limpiamos los elementos anteriores usando la consulta explícita y guardamos los nuevos
        carritoDetalleRepository.deleteByIdCarrito(idCarrito);
        carritoDetalleRepository.saveAll(carrito.getDetalles());

        existente.ifPresent(c -> {
            c.setFechaActualizacion(LocalDateTime.now());
            carritoRepository.save(c);
        });
        return carritoDetalleRepository.findByIdCarrito(idCarrito);
    }

    @Override
    @Transactional
    public void eliminarItem(Long idCarrito, Long idVariante) {
        carritoDetalleRepository.deleteByIdCarritoAndIdVariante(idCarrito, idVariante);
    }

    //pasos privados

    // REFACTOR: Extract Method
    // RAZON: Antes el "buscar el carrito o crearlo" estaba en una lambda orElseGet dentro del controlador. Ahora es un
    // método con nombre que lee de corrido: si existe lo devuelve, si no lo crea y lo guarda
    private Carrito obtenerOCrearCarrito(Long idUsuario) {
        return carritoRepository.findByIdUsuario(idUsuario)
                .orElseGet(() -> {
                    Carrito nuevoCarrito = new Carrito();
                    nuevoCarrito.setIdUsuario(idUsuario);
                    nuevoCarrito.setFechaActualizacion(LocalDateTime.now());
                    return carritoRepository.save(nuevoCarrito);
                });
    }

    // REFACTOR: Extract Method
    // RAZON: Antes obtenerItems() tenía dentro de un map() de 12 líneas la búsqueda de la talla, del producto, el cálculo
    // del precio y la creación del DTO, con "return null" para los huérfanos. Ahora cada línea se convierte en un
    // CarritoItemDTO en este método y los huérfanos se descartan con Optional.empty()
    private Optional<CarritoItemDTO> construirCarritoItemDTO(CarritoDetalle detalle, Map<Long, Oferta> ofertas) {
        Optional<ProductoTalla> variante = validarExistenciaVariante(detalle.getIdVariante());
        if (variante.isEmpty()) {
            return Optional.empty();
        }
        ProductoTalla v = variante.get();
        Producto p = productoRepository.findById(v.getIdProducto()).orElse(null);
        if (p == null) {
            return Optional.empty();
        }
        return Optional.of(new CarritoItemDTO(p.getIdProducto(), v.getIdVariante(), p.getNombre(),
                precioConOferta(p, ofertas), p.getImagenUrl(), v.getTalla(), v.getColor(), detalle.getCantidad()));
    }

    // REFACTOR: Extract Method
    // RAZON: Antes el control "¿esa talla todavía existe?" era un findById(...).orElse(null) seguido de un if dentro de
    // la lambda. Ahora se pregunta por su nombre. No lanza excepción para no cambiar el comportamiento actual: las
    // líneas cuya talla ya no existe simplemente no se muestran
    private Optional<ProductoTalla> validarExistenciaVariante(Long idVariante) {
        return productoTallaRepository.findById(idVariante);
    }

    // REFACTOR: Replace Temp with Query
    // RAZON: Antes el precio final se guardaba en una variable temporal "precio" calculada con dos llamadas anidadas
    // (precioFinal + mejorDeProducto, que consultaba la base una vez por artículo). Ahora la pregunta "¿cuánto cuesta
    // este producto con su oferta?" es un método, y la oferta sale del mapa ya cargado
    private double precioConOferta(Producto producto, Map<Long, Oferta> ofertas) {
        double precioBase = producto.getPrecio() == null ? 0 : producto.getPrecio();
        return ofertaService.precioFinal(precioBase, ofertas.get(producto.getIdProducto()));
    }
}
