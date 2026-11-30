package com.slamshoes.service;

import java.util.Map;

import com.slamshoes.dto.PromoPortadaDTO;

public interface IPromoService {

    Map<String, PromoPortadaDTO> obtenerPortadas();
}
