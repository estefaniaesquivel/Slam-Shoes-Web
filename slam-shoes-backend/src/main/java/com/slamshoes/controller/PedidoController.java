package com.slamshoes.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.PedidoClienteDTO;
import com.slamshoes.dto.PedidoRequestDTO;
import com.slamshoes.model.Pedido;
import com.slamshoes.service.IPedidoService;

// REFACTOR: Remove Middle Man
// RAZON: Antes este controlador armaba un Map con los parámetros, se lo mandaba por HTTP al Broker
// (gateway.crearPedido, gateway.enviar("pedidos", "consultarHistorial", ...)) y traducía la Respuesta de vuelta con
// RespuestaHttp. El Broker solo reenviaba la llamada al proveedor de la misma aplicación. Ahora llama directo a
// IPedidoService y los errores los resuelve GlobalExceptionHandler; las rutas y el JSON de respuesta son los mismos.

/**
 * Controlador de pedidos del cliente (RF-16, RF-17). Solo maneja HTTP; la lógica está en {@link IPedidoService}.
 */
@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
public class PedidoController {

    /*REFACTOR: Remove Setting Method
    RAZON: La dependencia se inyecta por constructor y queda inmutable, lo que permite crear el controlador con un gateway simulado en pruebas sin iniciar Spring.
    */
    private final IPedidoService pedidoService;

    public PedidoController(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /** Confirmar compra: responde 201 con {@code {idPedido, total, estado}}. */
    @PostMapping
    public ResponseEntity<Map<String, Object>> crearPedido(@RequestBody PedidoRequestDTO req) {
        Pedido pedido = pedidoService.crearPedido(req);
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("idPedido", pedido.getIdPedido());
        cuerpo.put("total", pedido.getTotal());
        cuerpo.put("estado", pedido.getEstado().name());
        return ResponseEntity.status(201).body(cuerpo);
    }

    /** Mis pedidos: historial del cliente, el más reciente primero. */
    @GetMapping("/usuario/{idUsuario}")
    public List<PedidoClienteDTO> pedidosDeUsuario(@PathVariable Long idUsuario) {
        return pedidoService.pedidosDeUsuario(idUsuario);
    }
}
