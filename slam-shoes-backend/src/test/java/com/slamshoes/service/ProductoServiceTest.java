package com.slamshoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.model.Marca;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.MarcaRepository;
import com.slamshoes.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock private ProductoRepository productoRepository;
    @Mock private MarcaRepository marcaRepository;

    @Test
    void listarProductosDevuelveLosProductosDelRepositorio() {
        Producto primero = producto(1L, "Modelo A", true);
        Producto segundo = producto(2L, "Modelo B", true);
        when(productoRepository.findAll()).thenReturn(List.of(primero, segundo));

        IProductoService service = new ProductoService(productoRepository, marcaRepository);

        assertThat(service.listarProductos()).containsExactly(primero, segundo);
        verify(productoRepository).findAll();
    }

    @Test
    void obtenerProductoPorIdDevuelveElExistenteYLanzaExcepcionSiNoExiste() {
        Producto existente = producto(10L, "Modelo", true);
        when(productoRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(productoRepository.findById(404L)).thenReturn(Optional.empty());

        IProductoService service = new ProductoService(productoRepository, marcaRepository);

        assertThat(service.obtenerProductoPorId(10L)).isSameAs(existente);
        assertThatThrownBy(() -> service.obtenerProductoPorId(404L))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void listarVariantesMapeaOrdenaYConservaElProductoActualAunqueEsteInactivo() {
        Producto actual = producto(2L, "Modelo", false);
        Producto varianteActiva = producto(1L, "Modelo", true);
        Producto varianteInactiva = producto(3L, "Modelo", false);
        when(productoRepository.findById(2L)).thenReturn(Optional.of(actual));
        when(productoRepository.findById(404L)).thenReturn(Optional.empty());
        when(productoRepository.findByModeloIgnoreCase("Modelo"))
                .thenReturn(List.of(varianteInactiva, actual, varianteActiva));

        IProductoService service = new ProductoService(productoRepository, marcaRepository);

        assertThat(service.listarVariantes(2L).orElseThrow())
                .containsExactly(
                        new VarianteModeloDTO(1L, "Modelo 1", "imagen-1.webp"),
                        new VarianteModeloDTO(2L, "Modelo 2", "imagen-2.webp"));
        assertThat(service.listarVariantes(404L)).isEmpty();
    }

    @Test
    void guardarProductoDerivaElNombreDeMarcaYNoConservaUnCampoDuplicado() {
        Marca marca = new Marca();
        marca.setNombre("Nike");
        when(marcaRepository.findById(5L)).thenReturn(Optional.of(marca));
        when(productoRepository.save(any(Producto.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Producto producto = new Producto();
        producto.setIdMarca(5L);

        IProductoService service = new ProductoService(productoRepository, marcaRepository);
        service.guardarProducto(producto);

        assertThat(producto.getMarca()).isEqualTo("Nike");
        assertThat(Arrays.stream(Producto.class.getDeclaredFields())
                .noneMatch(campo -> campo.getName().equals("marca"))).isTrue();
    }

    @Test
    void actualizarProductoPersisteCambiosYActualizaLaMarcaRelacionada() {
        Producto existente = producto(1L, "Modelo anterior", true);
        Marca marca = new Marca();
        marca.setIdMarca(8L);
        marca.setNombre("Adidas");
        Producto detalles = producto(null, "Modelo nuevo", false);
        detalles.setNombre("Tenis actualizado");
        detalles.setIdMarca(8L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(marcaRepository.findById(8L)).thenReturn(Optional.of(marca));
        when(productoRepository.save(existente)).thenReturn(existente);

        IProductoService service = new ProductoService(productoRepository, marcaRepository);

        assertThat(service.actualizarProducto(1L, detalles)).containsSame(existente);
        assertThat(existente.getNombre()).isEqualTo("Tenis actualizado");
        assertThat(existente.getModelo()).isEqualTo("Modelo nuevo");
        assertThat(existente.getMarca()).isEqualTo("Adidas");
        verify(productoRepository).save(existente);
    }

    @Test
    void eliminarProductoIndicaSiExistiaYLoBorra() {
        Producto existente = producto(3L, "Modelo", true);
        when(productoRepository.findById(3L)).thenReturn(Optional.of(existente));
        when(productoRepository.findById(404L)).thenReturn(Optional.empty());

        IProductoService service = new ProductoService(productoRepository, marcaRepository);

        assertThat(service.eliminarProducto(3L)).isTrue();
        assertThat(service.eliminarProducto(404L)).isFalse();
        verify(productoRepository).delete(existente);
    }

    private Producto producto(Long id, String modelo, Boolean activo) {
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombre("Modelo " + id);
        producto.setModelo(modelo);
        producto.setImagenUrl("imagen-" + id + ".webp");
        producto.setActivo(activo);
        return producto;
    }
}
