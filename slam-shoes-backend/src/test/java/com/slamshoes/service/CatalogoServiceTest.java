package com.slamshoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.slamshoes.model.Banner;
import com.slamshoes.model.Producto;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.repository.BannerRepository;
import com.slamshoes.repository.CategoriaRepository;
import com.slamshoes.repository.ColeccionRepository;
import com.slamshoes.repository.JugadorRepository;
import com.slamshoes.repository.MarcaRepository;
import com.slamshoes.repository.NovedadRepository;
import com.slamshoes.repository.ProductoImagenRepository;
import com.slamshoes.repository.ProductoRepository;
import com.slamshoes.repository.ProductoTallaRepository;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock private BannerRepository bannerRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private ColeccionRepository coleccionRepository;
    @Mock private JugadorRepository jugadorRepository;
    @Mock private MarcaRepository marcaRepository;
    @Mock private NovedadRepository novedadRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private ProductoImagenRepository productoImagenRepository;
    @Mock private ProductoTallaRepository productoTallaRepository;

    private CatalogoService service;

    @BeforeEach
    void setUp() {
        service = new CatalogoService(
                bannerRepository, categoriaRepository, coleccionRepository, jugadorRepository,
                marcaRepository, novedadRepository, productoRepository, productoImagenRepository,
                productoTallaRepository);
    }

    @Test
    void listarProductosCategoriaFiltraDesactivadosYConservaCategoriaInexistenteComoAusente() {
        Producto activo = producto(1L, true);
        Producto sinEstado = producto(2L, null);
        Producto inactivo = producto(3L, false);
        when(categoriaRepository.existsById(10L)).thenReturn(true);
        when(categoriaRepository.existsById(99L)).thenReturn(false);
        when(productoRepository.findByIdCategoria(10L)).thenReturn(List.of(activo, sinEstado, inactivo));

        assertThat(service.listarProductosCategoria(10L).orElseThrow())
                .containsExactly(activo, sinEstado);
        assertThat(service.listarProductosCategoria(99L)).isEmpty();
    }

    @Test
    void obtenerEntidadesPorIdInexistenteLanzaRecursoNoEncontrado() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        when(coleccionRepository.findById(99L)).thenReturn(Optional.empty());
        when(jugadorRepository.findById(99L)).thenReturn(Optional.empty());
        when(marcaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerCategoria(99L)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> service.obtenerColeccion(99L)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> service.obtenerJugador(99L)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThatThrownBy(() -> service.obtenerMarca(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void filtraProductosActivosPorCategoriaMarcaColeccionYJugador() {
        Producto activo = producto(1L, true);
        Producto sinEstado = producto(2L, null);
        Producto inactivo = producto(3L, false);
        List<Producto> asociados = List.of(activo, sinEstado, inactivo);
        when(categoriaRepository.existsById(5L)).thenReturn(true);
        when(marcaRepository.existsById(5L)).thenReturn(true);
        when(coleccionRepository.existsById(5L)).thenReturn(true);
        when(jugadorRepository.existsById(5L)).thenReturn(true);
        when(productoRepository.findByIdCategoria(5L)).thenReturn(asociados);
        when(productoRepository.findByIdMarca(5L)).thenReturn(asociados);
        when(productoRepository.findByIdColeccion(5L)).thenReturn(asociados);
        when(productoRepository.findByIdJugador(5L)).thenReturn(asociados);

        assertThat(service.listarProductosCategoria(5L).orElseThrow()).containsExactly(activo, sinEstado);
        assertThat(service.listarProductosMarca(5L).orElseThrow()).containsExactly(activo, sinEstado);
        assertThat(service.listarProductosColeccion(5L).orElseThrow()).containsExactly(activo, sinEstado);
        assertThat(service.listarProductosJugador(5L).orElseThrow()).containsExactly(activo, sinEstado);
    }

    @Test
    void listarBannersActivosConservaElOrdenDeLaConsulta() {
        Banner primero = new Banner();
        primero.setOrden(1);
        Banner segundo = new Banner();
        segundo.setOrden(2);
        when(bannerRepository.findByActivoTrueOrderByOrdenAsc()).thenReturn(List.of(primero, segundo));

        assertThat(service.listarBannersActivos()).containsExactly(primero, segundo);
    }

    private Producto producto(Long id, Boolean activo) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setActivo(activo);
        return producto;
    }
}
