package com.slamshoes.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.OfertaProductoDTO;
import com.slamshoes.dto.OfertaResumenDTO;
import com.slamshoes.model.Oferta;
import com.slamshoes.model.Producto;
import com.slamshoes.service.OfertaService;

@RestController
@RequestMapping("/api/ofertas")
@CrossOrigin(origins = "*")
public class OfertaController {

    // REFACTOR: Extract Class
    // RAZON: Antes este controlador tenía además un ProductoRepository con aDTO() y productosPorId() para armar la
    // respuesta. Ahora solo depende de OfertaService (esos métodos se movieron allí) y la dependencia se inyecta por
    // constructor, así que el controlador queda limitado a manejar HTTP.
    private final OfertaService ofertaService;

    public OfertaController(OfertaService ofertaService) {
        this.ofertaService = ofertaService;
    }

    // Ofertas vigentes en bruto
    @GetMapping("/vigentes")
    public List<Oferta> listarVigentes() {
        return ofertaService.vigentes();
    }

    // TODAS las ofertas activas que no han terminado (vigentes hoy y programadas), un producto por oferta.
    // Los productos se leen en UNA sola consulta (antes era una consulta por oferta).
    @GetMapping("/productos")
    public List<OfertaProductoDTO> productosEnOferta(@RequestParam(required = false) String nombre) {
        // ?nombre=BUEN FIN limita a las ofertas con ese nombre
        Map<Long, Oferta> ofertas = ofertaService.mejorVisiblePorProducto(nombre);
        Map<Long, Producto> productos = ofertaService.productosPorId(ofertas.keySet());
        return ofertas.values().stream()
                .map(o -> {
                    Producto p = productos.get(o.getIdProducto());
                    return (p == null || Boolean.FALSE.equals(p.getActivo())) ? null : ofertaService.aDTO(o, p);
                })
                .filter(dto -> dto != null)
                .sorted(Comparator.comparing(OfertaProductoDTO::vigente).reversed()
                        .thenComparing(Comparator.comparing(OfertaProductoDTO::porcentajeDescuento).reversed()))
                .toList();
    }

    // Mejor oferta de cada producto en ligero: sirve para pintar la etiqueta de descuento en todas las tarjetas
    @GetMapping("/resumen")
    public List<OfertaResumenDTO> resumen() {
        Map<Long, Oferta> ofertas = ofertaService.mejorVisiblePorProducto();
        Map<Long, Producto> productos = ofertaService.productosPorId(ofertas.keySet());
        return ofertas.values().stream()
                .map(o -> {
                    Producto prod = productos.get(o.getIdProducto());
                    Double precio = prod == null || prod.getPrecio() == null ? 0.0 : prod.getPrecio();
                    return new OfertaResumenDTO(
                            o.getIdProducto(), o.getNombre(), o.getPorcentajeDescuento(),
                            ofertaService.precioFinal(precio == null ? 0 : precio, o),
                            o.getFechaInicio(), o.getFechaFin(), ofertaService.esVigente(o));
                })
                .toList();
    }

    // Oferta (vigente o programada) de un producto (404 si no tiene)
    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<OfertaProductoDTO> ofertaDeProducto(@PathVariable Long idProducto) {
        return ofertaService.ofertaDeProducto(idProducto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Nombres distintos de las ofertas visibles (columna ofertas.nombre): alimentan el menú desplegable "Ofertas"
    @GetMapping("/nombres")
    public List<String> nombres() {
        return ofertaService.visibles().stream()
                .map(Oferta::getNombre)
                .filter(n -> n != null && !n.isBlank())
                .map(String::trim)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}
