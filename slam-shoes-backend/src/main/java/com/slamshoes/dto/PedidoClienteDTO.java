package com.slamshoes.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.slamshoes.model.enums.EstadoPedido;

// Pedido tal como lo ve el cliente en "Mis pedidos". Lo arma PedidoService.pedidosDeUsuario.
public record PedidoClienteDTO(
        Long idPedido,
        LocalDateTime fecha,
        Double total,
        EstadoPedido estado,
        String direccionEnvio,
        String metodoPago,
        List<LineaPedidoDTO> lineas) {}