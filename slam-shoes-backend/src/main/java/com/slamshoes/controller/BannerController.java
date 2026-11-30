package com.slamshoes.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.model.Banner;
import com.slamshoes.service.ICatalogoService;

/*REFACTOR: Extract Class y Move Method

RAZON: La consulta de banners activos se movió a CatalogoService para que el controlador no acceda directamente al repositorio.*/
@RestController
@RequestMapping("/api/banners")
@CrossOrigin(origins = "*")
public class BannerController {

    private final ICatalogoService catalogoService;

    public BannerController(ICatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    // Banners activos del carrusel de inicio, en el orden definido por la columna "orden"
    @GetMapping
    public List<Banner> listarActivos() {
        return catalogoService.listarBannersActivos();
    }
}
