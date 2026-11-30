package com.slamshoes.dto;

/*REFACTOR: Replace Record/Array with Object
RAZON: Encapsula portada y total en un tipo explícito, sustituyendo el mapa dinámico de datos de cada bloque promocional.*/

public record PromoPortadaDTO(String portada, int total) {}
