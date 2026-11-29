package com.slamshoes.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.slamshoes.dto.OfertaProductoDTO;
import com.slamshoes.model.Oferta;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.OfertaRepository;
import com.slamshoes.repository.ProductoRepository;

@Service
public class OfertaService {

    private final OfertaRepository ofertaRepository;
    private final ProductoRepository productoRepository;

    public OfertaService(OfertaRepository ofertaRepository, ProductoRepository productoRepository) {
        this.ofertaRepository = ofertaRepository;
        this.productoRepository = productoRepository;
    }

    // Ofertas activas cuyo periodo incluye el momento actual
    public List<Oferta> vigentes() {
        LocalDateTime ahora = LocalDateTime.now();
        return ofertaRepository.findByActivaTrueAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(ahora, ahora);
    }

    // Todas las ofertas activas que aún no terminaron: las vigentes hoy y las programadas a futuro.
    // Se usan para LISTAR y mostrar el descuento; el cobro sigue usando solo las vigentes.
    public List<Oferta> visibles() {
        return ofertaRepository.findByActivaTrueAndFechaFinGreaterThanEqual(LocalDateTime.now());
    }

    // REFACTOR: Move Method
    // RAZON: Antes la regla de vigencia (comparar inicio y fin contra la hora actual) estaba escrita aquí, leyendo solo
    // campos de la Oferta. Ahora la regla vive en Oferta.esVigente() y este método se conserva únicamente para que
    // ServicioProductosJpa, PromoController y OfertaController sigan llamándolo sin cambios.
    public boolean esVigente(Oferta o) {
        return o.esVigente();
    }

    // Mejor oferta visible por producto: si tiene una vigente gana esa; si no, la futura de mayor descuento
    public Map<Long, Oferta> mejorVisiblePorProducto() {
        return mejorVisiblePorProducto(null);
    }

    // Igual, pero solo con las ofertas que se llaman "nombre" (null = todas). Sirve al menú Ofertas > nombre.
    public Map<Long, Oferta> mejorVisiblePorProducto(String nombre) {
        // REFACTOR: Consolidate Conditional Expression
        // RAZON: Antes el filtro era una lambda con tres condiciones encadenadas (nulo, vacío, nombre igual sin
        // mayúsculas ni espacios). Ahora se llama a Oferta.coincideConNombre(nombre), que ya las consolida.
        List<Oferta> todas = visibles().stream()
                .filter(o -> o.coincideConNombre(nombre))
                .toList();
        Map<Long, Oferta> mejores = new HashMap<>(mejorPorProducto(todas.stream().filter(Oferta::esVigente).toList()));
        mejorPorProducto(todas.stream().filter(o -> !o.esVigente()).toList())
                .forEach(mejores::putIfAbsent);
        return mejores;
    }

    // Si un producto tiene varias ofertas vigentes se queda con la de mayor descuento
    public Map<Long, Oferta> mejorPorProducto(List<Oferta> ofertas) {
        Map<Long, Oferta> mejores = new HashMap<>();
        for (Oferta o : ofertas) {
            if (o.esMejorQue(mejores.get(o.getIdProducto()))) {
                mejores.put(o.getIdProducto(), o);
            }
        }
        return mejores;
    }

    public Optional<Oferta> mejorDeProducto(Long idProducto) {
        return Optional.ofNullable(mejorPorProducto(vigentes()).get(idProducto));
    }

    // precio * (1 - porcentaje/100), redondeado a 2 decimales
    // REFACTOR: Move Method
    // RAZON: Antes el cálculo del precio con descuento se hacía aquí con las partes de la oferta. Ahora lo hace
    // Oferta.calcularPrecioConDescuento(precio); este método solo cubre el caso "sin oferta" y mantiene su firma.
    public double precioFinal(double precio, Oferta oferta) {
        if (oferta == null) return Math.round(precio * 100.0) / 100.0;
        return oferta.calcularPrecioConDescuento(precio);
    }

    // REFACTOR: Move Method
    // RAZON: Antes OfertaController.aDTO(Oferta, Producto) armaba el OfertaProductoDTO dentro de la capa HTTP,
    // preguntándole al servicio la vigencia y el precio final de cada oferta. Ahora lo arma el servicio, que ya
    // tiene esos datos, y el controlador solo recibe el DTO terminado.
    public OfertaProductoDTO aDTO(Oferta o, Producto p) {
        return new OfertaProductoDTO(
                o.getIdOferta(), o.getNombre(), o.getPorcentajeDescuento(),
                o.getFechaInicio(), o.getFechaFin(), o.esVigente(),
                precioFinal(p.getPrecio() == null ? 0 : p.getPrecio(), o), p);
    }

    // REFACTOR: Move Method
    // RAZON: Antes OfertaController tenía su propio ProductoRepository solo para leer varios productos de una vez
    // (productosPorId). Ahora esa consulta está en OfertaService y el controlador ya no toca repositorios.
    // Lee varios productos en una sola consulta
    public Map<Long, Producto> productosPorId(Collection<Long> ids) {
        return productoRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Producto::getIdProducto, Function.identity()));
    }

    // Oferta (vigente o programada) de un producto con el producto ya cargado; vacío si no tiene oferta o el producto no existe
    public Optional<OfertaProductoDTO> ofertaDeProducto(Long idProducto) {
        Oferta oferta = mejorVisiblePorProducto().get(idProducto);
        if (oferta == null) return Optional.empty();
        return productoRepository.findById(idProducto).map(p -> aDTO(oferta, p));
    }
}
