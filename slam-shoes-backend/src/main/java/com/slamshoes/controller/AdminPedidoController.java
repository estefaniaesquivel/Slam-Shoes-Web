package com.slamshoes.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.PedidoFilaDTO;
import com.slamshoes.model.enums.EstadoPedido;
import com.slamshoes.service.IPedidoService;

// REFACTOR: Remove Middle Man
// RAZON: Antes cada ruta se convertía en una solicitud HTTP al Broker (pedidos.listarPedidosAdmin, contarPedidos,
// concretarPedido...) que se llamaba a sí mismo; una sola pantalla generaba varias llamadas encadenadas. Ahora llama
// directo a IPedidoService.

// REFACTOR: Parameterize Method (inverso: métodos tipados)
// RAZON: Antes concretar, reabrir y noConcretado delegaban en un método privado cambiarEstado(String operacion, id) que
// mandaba cadenas ("concretarPedido", "reabrirPedido", "cancelarPedido") a gateway.transicionarPedido; un texto mal
// escrito fallaba en ejecución. Ahora cada ruta llama a su método tipado del servicio (concretar, reabrir,
// noConcretado) y el método cambiarEstado desapareció.

/**
 * Pedidos del panel del administrador (RF-27 a RF-31). Solo maneja HTTP.
 * <pre>
 * GET    /api/admin/pedidos?estado=PENDIENTE|CONCRETADO
 * GET    /api/admin/pedidos/conteo
 * PUT    /api/admin/pedidos/{id}/concretar
 * PUT    /api/admin/pedidos/{id}/reabrir
 * DELETE /api/admin/pedidos/{id}                  (no concretado)
 * </pre>
 */
@RestController
@RequestMapping("/api/admin/pedidos")
@CrossOrigin(origins = "*")
public class AdminPedidoController {

    private final IPedidoService pedidoService;

    /**
     * @param pedidoService casos de uso de pedidos
     */
    public AdminPedidoController(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /**
     * Pedidos en proceso (por defecto) o concretados, con el nombre del cliente y sus productos.
     *
     * @param estado {@code PENDIENTE} o {@code CONCRETADO}
     * @return lista de pedidos; 400 si el estado no es válido
     */
    @GetMapping
    public List<PedidoFilaDTO> listar(@RequestParam(defaultValue = "PENDIENTE") String estado) {
        return pedidoService.listarAdmin(EstadoPedido.paraListado(estado));
    }

    /**
     * Contadores del panel; {@code total} es el número de pedidos en proceso (el globo rojo del encabezado).
     *
     * @return {@code {total, enProceso, concretados}}
     */
    @GetMapping("/conteo")
    public Map<String, Object> conteo() {
        Map<EstadoPedido, Long> conteo = pedidoService.conteo();
        long enProceso = conteo.getOrDefault(EstadoPedido.PENDIENTE, 0L);
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("total", enProceso);
        cuerpo.put("enProceso", enProceso);
        cuerpo.put("concretados", conteo.getOrDefault(EstadoPedido.CONCRETADO, 0L));
        return cuerpo;
    }

    /**
     * Marca el pedido como concretado.
     *
     * @param idPedido pedido
     * @return {@code {idPedido, estado}}
     */
    @PutMapping("/{idPedido}/concretar")
    public ResponseEntity<Map<String, Object>> concretar(@PathVariable Long idPedido) {
        pedidoService.concretar(idPedido);
        return ResponseEntity.ok(respuestaEstado(idPedido, EstadoPedido.CONCRETADO));
    }

    /**
     * Deshace "concretado" (error de dedo): el pedido vuelve a la lista de en proceso.
     *
     * @param idPedido pedido
     * @return {@code {idPedido, estado}}
     */
    @PutMapping("/{idPedido}/reabrir")
    public ResponseEntity<Map<String, Object>> reabrir(@PathVariable Long idPedido) {
        pedidoService.reabrir(idPedido);
        return ResponseEntity.ok(respuestaEstado(idPedido, EstadoPedido.PENDIENTE));
    }

    /**
     * "No concretado": se elimina el pedido y el stock regresa al inventario.
     *
     * @param idPedido pedido
     * @return {@code {idPedido, eliminado: true}}
     */
    @DeleteMapping("/{idPedido}")
    public ResponseEntity<Map<String, Object>> noConcretado(@PathVariable Long idPedido) {
        pedidoService.noConcretado(idPedido);
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("idPedido", idPedido);
        cuerpo.put("eliminado", true);
        return ResponseEntity.ok(cuerpo);
    }

    private Map<String, Object> respuestaEstado(Long idPedido, EstadoPedido estado) {
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("idPedido", idPedido);
        cuerpo.put("estado", estado.name());
        return cuerpo;
    }
}
