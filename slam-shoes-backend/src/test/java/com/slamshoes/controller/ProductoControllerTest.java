package com.slamshoes.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.model.Marca;
import com.slamshoes.model.Producto;
import com.slamshoes.service.IProductoService;

@WebMvcTest(controllers = ProductoController.class)
@Import(GlobalExceptionHandler.class)
class ProductoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private IProductoService productoService;

    @Test
    void listarProductosDevuelve200ConContratoJson() throws Exception {
        Producto producto = producto(10L, "Tenis", "Nike");
        when(productoService.listarProductos()).thenReturn(List.of(producto));

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProducto").value(10))
                .andExpect(jsonPath("$[0].nombre").value("Tenis"))
                .andExpect(jsonPath("$[0].marca").value("Nike"));
    }

    @Test
    void obtenerProductoYVariantesDevuelve200ConJsonTipado() throws Exception {
        Producto producto = producto(10L, "Tenis", "Nike");
        when(productoService.obtenerProductoPorId(10L)).thenReturn(producto);
        when(productoService.listarVariantes(10L))
                .thenReturn(Optional.of(List.of(new VarianteModeloDTO(10L, "Tenis", "tenis.webp"))));

        mockMvc.perform(get("/api/productos/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idProducto").value(10))
                .andExpect(jsonPath("$.marca").value("Nike"));

        mockMvc.perform(get("/api/productos/10/variantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idProducto").value(10))
                .andExpect(jsonPath("$[0].imagenUrl").value("tenis.webp"));
    }

    @Test
    void obtenerProductoInexistenteDevuelve404ConError() throws Exception {
        when(productoService.obtenerProductoPorId(404L))
                .thenThrow(new RecursoNoEncontradoException("No existe el producto con id 404"));

        mockMvc.perform(get("/api/productos/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe el producto con id 404"));
    }

    private Producto producto(Long id, String nombre, String nombreMarca) {
        Marca marca = new Marca();
        marca.setNombre(nombreMarca);
        Producto producto = new Producto();
        producto.setIdProducto(id);
        producto.setNombre(nombre);
        producto.setMarcaRelacion(marca);
        return producto;
    }
}
