package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Coleccion;
import com.slamshoes.model.Producto;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: Las consultas de colecciones y productos relacionados, incluido el filtro de productos activos, se movieron a CatalogoService.*/
@RestController
@RequestMapping("/api/colecciones")
@CrossOrigin(origins = "*")
public class ColeccionController {

    private final ICatalogoService catalogoService;

    public ColeccionController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // Colecciones activas de la tabla "colecciones" (Home y menú del encabezado)
    @GetMapping
    public List<Coleccion> listarColecciones() {
        return catalogoService.listarColeccionesActivas();
    }

    // Una colección (nombre, descripción e imagen)
    @GetMapping("/{id}")
    public ResponseEntity<Coleccion> obtenerColeccion(@PathVariable Long id) {
        return catalogoService.obtenerColeccion(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Catálogo de la colección (productos.id_coleccion); se omiten los desactivados
    @GetMapping("/{id}/productos")
    public ResponseEntity<List<Producto>> listarProductosDeColeccion(@PathVariable Long id) {
        return catalogoService.listarProductosColeccion(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
