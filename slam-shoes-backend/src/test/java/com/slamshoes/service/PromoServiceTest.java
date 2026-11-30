package com.slamshoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.slamshoes.dto.PromoPortadaDTO;
import com.slamshoes.model.Novedad;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.NovedadRepository;
import com.slamshoes.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class PromoServiceTest {

    @Mock private NovedadRepository novedadRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private OfertaService ofertaService;

    @Test
    void obtenerPortadasDevuelveDtoConPortadaYTotalDeProductosActivos() {
        Novedad novedad = new Novedad();
        novedad.setIdProducto(7L);
        Producto productoActivo = new Producto();
        productoActivo.setIdProducto(7L);
        productoActivo.setActivo(true);
        productoActivo.setImagenUrl("portada.webp");
        Producto productoInactivo = new Producto();
        productoInactivo.setIdProducto(8L);
        productoInactivo.setActivo(false);
        productoInactivo.setImagenUrl("inactiva.webp");
        when(novedadRepository
                .findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaInicioDesc(
                        any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(novedad));
        when(ofertaService.mejorVisiblePorProducto()).thenReturn(Map.of());
        when(productoRepository.findAllById(List.of(7L))).thenReturn(List.of(productoActivo, productoInactivo));
        when(productoRepository.findAllById(List.of())).thenReturn(List.of());

        IPromoService service = new PromoService(novedadRepository, productoRepository, ofertaService);

        assertThat(service.obtenerPortadas())
                .containsExactly(
                        Map.entry("novedades", new PromoPortadaDTO("portada.webp", 1)),
                        Map.entry("ofertas", new PromoPortadaDTO(null, 0)));
    }
}
