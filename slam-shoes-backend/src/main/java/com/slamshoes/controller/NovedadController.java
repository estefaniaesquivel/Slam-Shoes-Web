package com.slamshoes.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Producto;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: La consulta de novedades vigentes y la carga ordenada de sus productos se movieron a CatalogoService para aislar el acceso a repositorios.*/
@RestController
@RequestMapping("/api/novedades")
@CrossOrigin(origins = "*")
public class NovedadController {

    private final ICatalogoService catalogoService;

    public NovedadController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // Productos que son novedad en este momento (hoy dentro de fecha_inicio - fecha_fin)
    @GetMapping("/productos")
    public List<Producto> productosNovedad() {
        return catalogoService.listarProductosNovedad();
    }
}
