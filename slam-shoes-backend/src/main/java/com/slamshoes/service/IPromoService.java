package com.slamshoes.service;

import java.util.Map;

import com.slamshoes.dto.PromoPortadaDTO;

/*REFACTOR: Extract Interface
RAZON: Define el contrato de promociones para que PromoController dependa de una abstracción fácil de sustituir en pruebas web.*/

public interface IPromoService {

    Map<String, PromoPortadaDTO> obtenerPortadas();
}
