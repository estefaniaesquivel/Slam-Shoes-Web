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
import com.slamshoes.model.Oferta;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.NovedadRepository;
import com.slamshoes.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class PromoServiceTest {

    @Mock private NovedadRepository novedadRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private OfertaService ofertaService;

    @Test
    void obtenerPortadasCombinaNovedadesYOfertasVisiblesFiltrandoProductosInactivos() {
        Novedad novedad = new Novedad();
        novedad.setIdProducto(7L);
        Producto productoNovedad = producto(7L, true, "novedad.webp");
        Producto productoOferta = producto(8L, true, "oferta.webp");
        Producto productoInactivo = producto(9L, false, "inactiva.webp");
        Oferta ofertaVigente = oferta(8L, 20.0);
        Oferta ofertaProgramada = oferta(9L, 40.0);
        when(novedadRepository
                .findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaInicioDesc(
                        any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(novedad));
        when(ofertaService.mejorVisiblePorProducto())
                .thenReturn(Map.of(8L, ofertaVigente, 9L, ofertaProgramada));
        when(ofertaService.esVigente(ofertaVigente)).thenReturn(true);
        when(ofertaService.esVigente(ofertaProgramada)).thenReturn(false);
        when(productoRepository.findAllById(List.of(7L))).thenReturn(List.of(productoNovedad));
        when(productoRepository.findAllById(List.of(8L, 9L)))
                .thenReturn(List.of(productoOferta, productoInactivo));

        IPromoService service = new PromoService(novedadRepository, productoRepository, ofertaService);

        assertThat(service.obtenerPortadas())
                .containsExactly(
                        Map.entry("novedades", new PromoPortadaDTO("novedad.webp", 1)),
                        Map.entry("ofertas", new PromoPortadaDTO("oferta.webp", 1)));
    }

    private Producto producto(Long id, boolean activo, String imagen) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setActivo(activo);
        producto.setImagenUrl(imagen);
        return producto;
    }

    private Oferta oferta(Long idProducto, double descuento) {
        Oferta oferta = new Oferta();
        oferta.setIdProducto(idProducto);
        oferta.setPorcentajeDescuento(descuento);
        return oferta;
    }
}
