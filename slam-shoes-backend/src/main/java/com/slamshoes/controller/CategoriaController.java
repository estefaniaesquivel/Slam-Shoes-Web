package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Categoria;
import com.slamshoes.model.Producto;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: Las consultas de categorías y productos relacionados, incluido el filtro de productos activos, se movieron a CatalogoService.*/
@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
public class CategoriaController {

    private final ICatalogoService catalogoService;

    public CategoriaController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public List<Categoria> listar() {
        return catalogoService.listarCategorias();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> obtener(@PathVariable Long id) {
        return catalogoService.obtenerCategoria(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Catálogo: productos activos relacionados mediante productos.id_categoria
    @GetMapping("/{id}/productos")
    public ResponseEntity<List<Producto>> listarProductos(@PathVariable Long id) {
        return catalogoService.listarProductosCategoria(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
