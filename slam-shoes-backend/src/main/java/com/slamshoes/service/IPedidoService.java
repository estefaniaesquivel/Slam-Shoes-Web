package com.slamshoes.service;

import java.util.List;
import java.util.Map;

import com.slamshoes.dto.PedidoClienteDTO;
import com.slamshoes.dto.PedidoFilaDTO;
import com.slamshoes.dto.PedidoRequestDTO;
import com.slamshoes.exception.PedidoVacioException;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.exception.StockInsuficienteException;
import com.slamshoes.exception.TransicionEstadoInvalidaException;
import com.slamshoes.exception.ValidacionException;
import com.slamshoes.model.Pedido;
import com.slamshoes.model.enums.EstadoPedido;

// REFACTOR: Extract Interface
// RAZON: Antes los controladores de pedidos dependían de BrokerGateway y de cadenas de operación ("crearPedido",
// "concretarPedido"...), imposibles de simular con un tipo concreto. Ahora dependen de esta interfaz: las pruebas
// de los controladores usan un IPedidoService simulado y los controladores no saben nada del Broker.

/**
 * Casos de uso de pedidos para clientes y administradores (RF-16, RF-17, RF-27 a RF-31).
 */
public interface IPedidoService {

    /**
     * Crea un pedido: valida usuario, dirección y stock, calcula el total con ofertas vigentes, guarda pedido y
     * detalle, descuenta existencias y vacía el carrito. Todo en una sola transacción.
     *
     * @param req datos del pedido
     * @return pedido guardado, en estado PENDIENTE
     * @throws ValidacionException si faltan datos o una talla/producto ya no existe
     * @throws PedidoVacioException si el pedido no trae productos
     * @throws StockInsuficienteException si alguna talla no tiene existencias suficientes
     */
    Pedido crearPedido(PedidoRequestDTO req);

    /**
     * Historial de un cliente, del más reciente al más antiguo.
     *
     * @param idUsuario cliente
     * @return pedidos con sus productos
     */
    List<PedidoClienteDTO> pedidosDeUsuario(Long idUsuario);

    /**
     * Pedidos del panel del administrador con el nombre del cliente y sus productos.
     *
     * @param estado {@code PENDIENTE} (más antiguos primero) o {@code CONCRETADO} (más recientes primero)
     * @return pedidos en ese estado
     * @throws ValidacionException si el estado es nulo
     */
    List<PedidoFilaDTO> listarAdmin(EstadoPedido estado);

    /**
     * Cuenta los pedidos por estado (el globo rojo del encabezado usa PENDIENTE).
     *
     * @return mapa con una clave por cada estado
     */
    Map<EstadoPedido, Long> conteo();

    /**
     * PENDIENTE a CONCRETADO. El stock descontado se queda descontado.
     *
     * @param idPedido pedido
     * @throws RecursoNoEncontradoException si el pedido no existe
     * @throws TransicionEstadoInvalidaException si el pedido no está en proceso
     */
    void concretar(Long idPedido);

    /**
     * CONCRETADO a PENDIENTE (corrige un error de dedo).
     *
     * @param idPedido pedido
     * @throws RecursoNoEncontradoException si el pedido no existe
     * @throws TransicionEstadoInvalidaException si el pedido no está concretado
     */
    void reabrir(Long idPedido);

    /**
     * "No concretado": elimina un pedido en proceso y devuelve el stock al inventario.
     *
     * @param idPedido pedido
     * @throws RecursoNoEncontradoException si el pedido no existe
     * @throws TransicionEstadoInvalidaException si el pedido no está en proceso
     */
    void noConcretado(Long idPedido);
}
