package com.slamshoes.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock private ProductoRepository productoRepository;

    @Test
    void listarVariantesMapeaOrdenaYConservaElProductoActualAunqueEsteInactivo() {
        Producto actual = producto(2L, "Modelo", false);
        Producto varianteActiva = producto(1L, "Modelo", true);
        Producto varianteInactiva = producto(3L, "Modelo", false);
        when(productoRepository.findById(2L)).thenReturn(Optional.of(actual));
        when(productoRepository.findByModeloIgnoreCase("Modelo"))
                .thenReturn(List.of(varianteInactiva, actual, varianteActiva));

        IProductoService service = new ProductoService(productoRepository);

        assertThat(service.listarVariantes(2L).orElseThrow())
                .containsExactly(
                        new VarianteModeloDTO(1L, "Modelo 1", "imagen-1.webp"),
                        new VarianteModeloDTO(2L, "Modelo 2", "imagen-2.webp"));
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
