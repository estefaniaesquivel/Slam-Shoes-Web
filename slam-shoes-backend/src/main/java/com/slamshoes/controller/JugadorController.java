package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Jugador;
import com.slamshoes.model.Producto;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: Las consultas de jugadores y productos relacionados, incluido el filtro de productos activos, se movieron a CatalogoService.*/
@RestController
@RequestMapping("/api/jugadores")
@CrossOrigin(origins = "*")
public class JugadorController {

    private final ICatalogoService catalogoService;

    public JugadorController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // 1. Lista de jugadores de la tabla "jugadores" (alimenta el menú "Por Jugador")
    @GetMapping
    public List<Jugador> listarJugadores() {
        return catalogoService.listarJugadores();
    }

    // 2. Un jugador (nombre e imagen_url del banner de su página)
    @GetMapping("/{id}")
    public ResponseEntity<Jugador> obtenerJugador(@PathVariable Long id) {
        return catalogoService.obtenerJugador(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. Catálogo de tenis indexados al jugador (productos.id_jugador); se omiten los desactivados
    @GetMapping("/{id}/productos")
    public ResponseEntity<List<Producto>> listarProductosDeJugador(@PathVariable Long id) {
        return catalogoService.listarProductosJugador(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
