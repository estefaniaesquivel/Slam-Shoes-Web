package com.slamshoes.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.slamshoes.dto.PedidoRequestDTO;
import com.slamshoes.exception.PedidoVacioException;
import com.slamshoes.exception.StockInsuficienteException;
import com.slamshoes.exception.TransicionEstadoInvalidaException;
import com.slamshoes.service.IPedidoService;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private IPedidoService pedidoService;

    private MockMvc mockMvc;

    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new PedidoController(pedidoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void pedidoSinProductosRetorna400ConMensajeDeError() throws Exception {
                setUp();

        when(pedidoService.crearPedido(any(PedidoRequestDTO.class)))
                .thenThrow(new PedidoVacioException("El pedido no tiene productos"));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idUsuario\":1,\"direccionEnvio\":\"Calle 1\",\"items\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El pedido no tiene productos"));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idUsuario\":1,\"direccionEnvio\":\"Calle 1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El pedido no tiene productos"));
    }

    @Test
    void stockInsuficienteRetorna409ConMensajeDeError() throws Exception {
                setUp();

        when(pedidoService.crearPedido(any(PedidoRequestDTO.class)))
                .thenThrow(new StockInsuficienteException("Sin stock suficiente de \"Runner\" talla 27 (disponibles: 0)"));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idUsuario\":1,\"direccionEnvio\":\"Calle 1\",\"items\":[{\"idVariante\":2,\"cantidad\":1}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Sin stock suficiente de \"Runner\" talla 27 (disponibles: 0)"));
    }

    @Test
    void transicionDeEstadoInvalidaRetorna409ConMensajeDeError() throws Exception {
        setUp();

        when(pedidoService.crearPedido(any(PedidoRequestDTO.class)))
                .thenThrow(new TransicionEstadoInvalidaException("El pedido no está en proceso"));

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idUsuario\":1,\"direccionEnvio\":\"Calle 1\",\"items\":[{\"idVariante\":2,\"cantidad\":1}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El pedido no está en proceso"));
    }
}
