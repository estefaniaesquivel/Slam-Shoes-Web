package com.slamshoes.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.slamshoes.exception.RecursoNoEncontradoException;

class GlobalExceptionHandlerTest {

    @Test
    void recursoNoEncontradoSeConvierteEnHttp404() {
        ResponseEntity<?> respuesta = new GlobalExceptionHandler()
                .manejarRecursoNoEncontrado(new RecursoNoEncontradoException("No existe el recurso"));

        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(respuesta.getBody()).isEqualTo(java.util.Map.of("error", "No existe el recurso"));
    }
}
