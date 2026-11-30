package com.slamshoes.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.ProductoImagen;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method
RAZON: La consulta de imágenes por producto se movió a CatalogoService para centralizar el acceso al catálogo fuera de la capa web.*/

@RestController
@RequestMapping("/api/producto-imagenes")
@CrossOrigin(origins = "*")
public class ProductoImagenController {

    private final ICatalogoService catalogoService;

    public ProductoImagenController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/producto/{idProducto}")
    public List<ProductoImagen> obtenerPorProducto(@PathVariable Long idProducto) {
        return catalogoService.listarImagenesProducto(idProducto);
    }
}