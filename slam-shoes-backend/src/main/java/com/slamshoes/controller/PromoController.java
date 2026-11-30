package com.slamshoes.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.PromoPortadaDTO;
import com.slamshoes.service.IPromoService;

/*REFACTOR: Extract Class y Move Method
RAZON: La consulta cruzada de novedades, ofertas y productos, así como el armado de portadas y totales, se movió a PromoService y PromoPortadaDTO.*/
/**
 * Resumen de los bloques "Novedades" y "Ofertas" del inicio.
 * Ya no usa ninguna columna portada_url: la portada de cada bloque es la imagen
 * (imagen_url) del primer producto activo que está vigente en ese bloque.
 */
@RestController
@RequestMapping("/api/promos")
@CrossOrigin(origins = "*")
public class PromoController {

    private final IPromoService promoService;

    public PromoController(IPromoService promoService) {
        this.promoService = promoService;
    }

    // GET /api/promos/portadas
    // { "novedades": { "portada": "https://...", "total": 3 }, "ofertas": { "portada": null, "total": 0 } }
    @GetMapping("/portadas")
    public Map<String, PromoPortadaDTO> portadas() {
        return promoService.obtenerPortadas();
    }
}
