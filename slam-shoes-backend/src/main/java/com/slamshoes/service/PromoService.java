package com.slamshoes.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.slamshoes.dto.PromoPortadaDTO;
import com.slamshoes.model.Novedad;
import com.slamshoes.model.Oferta;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.NovedadRepository;
import com.slamshoes.repository.ProductoRepository;

/*REFACTOR: Extract Class y Move Method
RAZON: Se movió aquí la consulta combinada de novedades y ofertas y la preparación de los datos de portada que PromoController armaba directamente.*/

@Service
public class PromoService implements IPromoService {

    private final NovedadRepository novedadRepository;
    private final ProductoRepository productoRepository;
    private final OfertaService ofertaService;

    public PromoService(
            NovedadRepository novedadRepository,
            ProductoRepository productoRepository,
            OfertaService ofertaService) {
        this.novedadRepository = novedadRepository;
        this.productoRepository = productoRepository;
        this.ofertaService = ofertaService;
    }

    @Override
    public Map<String, PromoPortadaDTO> obtenerPortadas() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Long> idsNovedades = novedadRepository
                .findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaInicioDesc(ahora, ahora)
                .stream()
                .map(Novedad::getIdProducto)
                .distinct()
                .toList();

        List<Long> idsOfertas = ofertaService.mejorVisiblePorProducto().values().stream()
                .sorted((a, b) -> {
                    int porVigencia = Boolean.compare(ofertaService.esVigente(b), ofertaService.esVigente(a));
                    return porVigencia != 0 ? porVigencia
                            : Double.compare(b.getPorcentajeDescuento(), a.getPorcentajeDescuento());
                })
                .map(Oferta::getIdProducto)
                .toList();

        Map<String, PromoPortadaDTO> portadas = new LinkedHashMap<>();
        portadas.put("novedades", bloque(idsNovedades));
        portadas.put("ofertas", bloque(idsOfertas));
        return portadas;
    }

    private PromoPortadaDTO bloque(List<Long> idsEnOrden) {
        Map<Long, Producto> activos = new LinkedHashMap<>();
        productoRepository.findAllById(idsEnOrden).stream()
                .filter(producto -> !Boolean.FALSE.equals(producto.getActivo()))
                .forEach(producto -> activos.put(producto.getIdProducto(), producto));

        Optional<String> portada = idsEnOrden.stream()
                .map(activos::get)
                .filter(producto -> producto != null
                        && producto.getImagenUrl() != null
                        && !producto.getImagenUrl().isBlank())
                .map(Producto::getImagenUrl)
                .findFirst();

        return new PromoPortadaDTO(portada.orElse(null), activos.size());
    }
}
