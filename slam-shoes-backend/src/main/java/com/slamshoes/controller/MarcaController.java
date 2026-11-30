package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Marca;
import com.slamshoes.model.Producto;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: Las consultas de marcas y productos relacionados, incluido el filtro de productos activos, se movieron a CatalogoService.*/
@RestController
@RequestMapping("/api/marcas")
@CrossOrigin(origins = "*")
public class MarcaController {

    private final ICatalogoService catalogoService;

    public MarcaController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public List<Marca> listar() {
        return catalogoService.listarMarcasActivas();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Marca> obtener(@PathVariable Long id) {
        return catalogoService.obtenerMarca(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Catálogo: productos activos relacionados mediante productos.id_marca
    @GetMapping("/{id}/productos")
    public ResponseEntity<List<Producto>> listarProductos(@PathVariable Long id) {
        return catalogoService.listarProductosMarca(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
