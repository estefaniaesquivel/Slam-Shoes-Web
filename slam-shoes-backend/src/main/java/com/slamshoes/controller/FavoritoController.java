package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Favorito;
import com.slamshoes.model.Producto;
import com.slamshoes.service.IFavoritoService;

@RestController
@RequestMapping("/api/favoritos")
@CrossOrigin(origins = "*")
public class FavoritoController {

    // REFACTOR: Move Method
    // RAZON: Antes este controlador tenía FavoritoRepository y ProductoRepository y decidía aquí cómo evitar duplicados y
    // cómo armar la lista de productos favoritos. Ahora esa lógica está en FavoritoService y el controlador solo conoce
    // IFavoritoService, inyectado por constructor; las rutas y el JSON de respuesta son los mismos
    private final IFavoritoService favoritoService;

    public FavoritoController(IFavoritoService favoritoService) {
        this.favoritoService = favoritoService;
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Favorito> listarFavoritosPorUsuario(@PathVariable Long idUsuario) {
        return favoritoService.listarFavoritosPorUsuario(idUsuario);
    }

    // Productos favoritos del usuario (para restaurarlos al iniciar sesión)
    @GetMapping("/usuario/{idUsuario}/productos")
    public List<Producto> listarProductosFavoritos(@PathVariable Long idUsuario) {
        return favoritoService.listarProductosFavoritos(idUsuario);
    }

    @PostMapping
    public Favorito agregarFavorito(@RequestBody Favorito favorito) {
        return favoritoService.agregarFavorito(favorito);
    }

    @DeleteMapping
    public ResponseEntity<Void> eliminarFavorito(@RequestParam Long idUsuario, @RequestParam Long idProducto) {
        favoritoService.eliminarFavorito(idUsuario, idProducto);
        return ResponseEntity.noContent().build();
    }
}
