package com.slamshoes.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.ProductoTalla;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method
RAZON: La consulta de tallas y el filtro de variantes con stock se movieron a CatalogoService para retirar lógica de repositorio del controlador.*/

@RestController
@RequestMapping("/api/producto-tallas")
@CrossOrigin(origins = "*")
public class ProductoTallaController {

    private final ICatalogoService catalogoService;

    public ProductoTallaController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // Todas las variantes con stock (id_producto, color, talla): alimenta los filtros de talla y color
    @GetMapping("/resumen")
    public List<ProductoTalla> resumen() {
        return catalogoService.listarTallasConStock();
    }

    @GetMapping("/producto/{idProducto}")
    public List<ProductoTalla> obtenerPorProducto(@PathVariable Long idProducto) {
        return catalogoService.listarTallasProducto(idProducto);
    }
}