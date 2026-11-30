package com.slamshoes.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.model.Banner;
import com.slamshoes.model.Categoria;
import com.slamshoes.model.Coleccion;
import com.slamshoes.model.Jugador;
import com.slamshoes.model.Marca;
import com.slamshoes.service.ICatalogoService;

@WebMvcTest(controllers = {
        BannerController.class,
        CategoriaController.class,
        ColeccionController.class,
        JugadorController.class,
        MarcaController.class,
        NovedadController.class,
        ProductoImagenController.class,
        ProductoTallaController.class
})
@Import(GlobalExceptionHandler.class)
class CatalogoControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ICatalogoService catalogoService;

    @Test
    void bannersYCategoriaDevuelven200ConElJsonEsperado() throws Exception {
        Banner primero = new Banner();
        primero.setIdBanner(1L);
        primero.setTitulo("Principal");
        primero.setOrden(1);
        Banner segundo = new Banner();
        segundo.setIdBanner(2L);
        segundo.setTitulo("Secundario");
        segundo.setOrden(2);
        when(catalogoService.listarBannersActivos()).thenReturn(List.of(primero, segundo));

        Categoria categoria = new Categoria();
        categoria.setIdCategoria(5L);
        categoria.setNombre("Running");
        when(catalogoService.obtenerCategoria(5L)).thenReturn(categoria);

        mockMvc.perform(get("/api/banners"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orden").value(1))
                .andExpect(jsonPath("$[1].orden").value(2));

        mockMvc.perform(get("/api/categorias/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idCategoria").value(5))
                .andExpect(jsonPath("$.nombre").value("Running"));
    }

    @Test
    void controladoresDeCatalogoDevuelven404CuandoFaltaElRecurso() throws Exception {
        when(catalogoService.obtenerCategoria(404L))
                .thenThrow(new RecursoNoEncontradoException("No existe la categoría con id 404"));
        when(catalogoService.obtenerColeccion(404L))
                .thenThrow(new RecursoNoEncontradoException("No existe la colección con id 404"));
        when(catalogoService.obtenerJugador(404L))
                .thenThrow(new RecursoNoEncontradoException("No existe el jugador con id 404"));
        when(catalogoService.obtenerMarca(404L))
                .thenThrow(new RecursoNoEncontradoException("No existe la marca con id 404"));

        mockMvc.perform(get("/api/categorias/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe la categoría con id 404"));
        mockMvc.perform(get("/api/colecciones/404")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/jugadores/404")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/marcas/404")).andExpect(status().isNotFound());
    }
}
