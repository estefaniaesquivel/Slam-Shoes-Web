package com.slamshoes.proveedores;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.slamshoes.broker.EstadoRespuesta;
import com.slamshoes.broker.ProveedorServicio;
import com.slamshoes.broker.Respuesta;
import com.slamshoes.broker.Solicitud;
import com.slamshoes.dto.ItemPedidoDTO;
import com.slamshoes.dto.LineaPedidoDTO;
import com.slamshoes.dto.PedidoClienteDTO;
import com.slamshoes.dto.PedidoFilaDTO;
import com.slamshoes.dto.PedidoRequestDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.exception.StockInsuficienteException;
import com.slamshoes.exception.TransicionEstadoInvalidaException;
import com.slamshoes.exception.ValidacionException;
import com.slamshoes.model.Pedido;
import com.slamshoes.model.enums.EstadoPedido;
import static com.slamshoes.providers.ProveedorUtil.convertirALong;
import static com.slamshoes.providers.ProveedorUtil.mapa;
import static com.slamshoes.providers.ProveedorUtil.obtenerLong;
import com.slamshoes.service.IPedidoService;

// REFACTOR: Extract Class (la lógica sale; queda un adaptador)
// RAZON: Antes esta clase tenía 350 líneas con TODA la lógica de pedidos (validar, calcular con ofertas, guardar,
// descontar stock, listar, cambiar estados) y 8 repositorios @Autowired. Esa lógica ahora vive en PedidoService; aquí
// solo se traducen los parámetros del Broker a llamadas del servicio y las excepciones a EstadoRespuesta. Así el servicio
// "pedidos" sigue registrado en el Broker (monitoreo y /api/gateway/pedidos) sin duplicar reglas de negocio.
// RESPONSABLE: Integrante 4 - Estefanía
// REFACTOR: Parameterize Method (inverso: llamadas tipadas en lugar de una sola con parámetro de estado)
// RAZON: Antes concretarPedido y reabrirPedido compartían cambiarEstado(id, parametros, EstadoPedido) y decidían con un
// if cuál transición aplicar. Ahora cada operación llama directo a su método tipado del servicio (concretar, reabrir,
// noConcretado) y ese método privado desapareció.
// RESPONSABLE: Integrante 4 - Estefanía
/**
 * Proveedor del servicio "pedidos" para el Broker: adaptador delgado hacia {@link IPedidoService}.
 *
 * <p>Operaciones: {@code crearPedido}, {@code consultarHistorial}, {@code listarPedidosAdmin}, {@code contarPedidos},
 * {@code concretarPedido}, {@code reabrirPedido} y {@code cancelarPedido}. Los controladores REST de pedidos ya no
 * pasan por aquí: llaman directo al servicio.</p>
 */
@Component
public class ServicioPedidosJpa implements ProveedorServicio {

    private static final String NOMBRE_CLASE = "ServicioPedidosJpa";
    private static final Set<String> OPERACIONES = Set.of("crearPedido", "consultarHistorial",
            "listarPedidosAdmin", "contarPedidos", "concretarPedido", "reabrirPedido", "cancelarPedido");

    private final IPedidoService pedidoService;

    /**
     * @param pedidoService servicio con las reglas de negocio de pedidos
     */
    public ServicioPedidosJpa(IPedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @Override
    public String getNombreServicio() {
        return "pedidos";
    }

    @Override
    public Set<String> getOperacionesSoportadas() {
        return OPERACIONES;
    }

    /**
     * Ejecuta la operación pedida. Las excepciones de negocio se convierten en la Respuesta equivalente
     * (400 parámetros inválidos, 409 conflicto); cualquier otra la reporta el Broker como ERROR_PROVEEDOR.
     */
    @Override
    public Respuesta ejecutar(Solicitud solicitud) {
        String id = solicitud.getIdSolicitud();
        Map<String, Object> p = solicitud.getParametros();
        try {
            switch (solicitud.getOperacion()) {
                case "crearPedido":
                    return Respuesta.exito(id, resultadoCrear(pedidoService.crearPedido(leerPedido(p))));
                case "consultarHistorial":
                    return Respuesta.exito(id, resultadoHistorial(obtenerLong(p, "idUsuario")));
                case "listarPedidosAdmin":
                    return Respuesta.exito(id, resultadoAdmin(EstadoPedido.paraListado(
                            p.get("estado") == null ? null : p.get("estado").toString())));
                case "contarPedidos":
                    Map<EstadoPedido, Long> c = pedidoService.conteo();
                    return Respuesta.exito(id, mapa("atendidoPor", NOMBRE_CLASE,
                            "enProceso", c.get(EstadoPedido.PENDIENTE), "concretados", c.get(EstadoPedido.CONCRETADO)));
                case "concretarPedido":
                    pedidoService.concretar(obtenerLong(p, "idPedido"));
                    return Respuesta.exito(id, mapa("atendidoPor", NOMBRE_CLASE,
                            "idPedido", obtenerLong(p, "idPedido"), "estado", EstadoPedido.CONCRETADO.name()));
                case "reabrirPedido":
                    pedidoService.reabrir(obtenerLong(p, "idPedido"));
                    return Respuesta.exito(id, mapa("atendidoPor", NOMBRE_CLASE,
                            "idPedido", obtenerLong(p, "idPedido"), "estado", EstadoPedido.PENDIENTE.name()));
                case "cancelarPedido":
                    pedidoService.noConcretado(obtenerLong(p, "idPedido"));
                    return Respuesta.exito(id, mapa("atendidoPor", NOMBRE_CLASE,
                            "idPedido", obtenerLong(p, "idPedido"), "eliminado", true));
                default:
                    return Respuesta.error(id, EstadoRespuesta.OPERACION_NO_SOPORTADA,
                            "Operacion no soportada: " + solicitud.getOperacion());
            }
        } catch (StockInsuficienteException | TransicionEstadoInvalidaException e) {
            return Respuesta.error(id, EstadoRespuesta.CONFLICTO, e.getMessage());
        } catch (ValidacionException | RecursoNoEncontradoException | IllegalArgumentException e) {
            // PedidoVacioException es un IllegalArgumentException, por eso también cae aquí
            return Respuesta.error(id, EstadoRespuesta.PARAMETROS_INVALIDOS, e.getMessage());
        }
    }

    // ------------------------------------------------------------------ traducción de parámetros y resultados

    /** Convierte los parámetros del Broker en el DTO del servicio; los valores mal formados lanzan IllegalArgumentException. */
    private PedidoRequestDTO leerPedido(Map<String, Object> p) {
        Object metodo = p.get("metodoPago");
        Object direccion = p.get("direccionEnvio");
        List<ItemPedidoDTO> items = new ArrayList<>();
        Object crudo = p.get("items");
        if (crudo instanceof List<?> lista) {
            for (Object item : lista) {
                if (!(item instanceof Map<?, ?> linea)) {
                    throw new IllegalArgumentException("Producto o cantidad no válidos");
                }
                items.add(new ItemPedidoDTO(convertirALong(linea.get("idVariante"), "items.idVariante"),
                        (int) Math.min(convertirALong(linea.get("cantidad"), "items.cantidad"), Integer.MAX_VALUE)));
            }
        }
        return new PedidoRequestDTO(obtenerLong(p, "idUsuario"),
                direccion == null ? null : direccion.toString(), metodo == null ? null : metodo.toString(), items);
    }

    private Map<String, Object> resultadoCrear(Pedido pedido) {
        return mapa("atendidoPor", NOMBRE_CLASE, "idPedido", pedido.getIdPedido(), "idUsuario", pedido.getIdUsuario(),
                "total", pedido.getTotal(), "estado", pedido.getEstado().name(),
                "direccionEnvio", pedido.getDireccionEnvio());
    }

    private Map<String, Object> resultadoHistorial(long idUsuario) {
        List<Map<String, Object>> pedidos = new ArrayList<>();
        for (PedidoClienteDTO d : pedidoService.pedidosDeUsuario(idUsuario)) {
            pedidos.add(mapa("idPedido", d.idPedido(), "fecha", d.fecha(), "total", d.total(), "estado", d.estado(),
                    "direccionEnvio", d.direccionEnvio(), "metodoPago", d.metodoPago(), "lineas", lineas(d.lineas())));
        }
        return mapa("atendidoPor", NOMBRE_CLASE, "idUsuario", idUsuario, "totalPedidos", pedidos.size(),
                "pedidos", pedidos);
    }

    private Map<String, Object> resultadoAdmin(EstadoPedido estado) {
        List<Map<String, Object>> pedidos = new ArrayList<>();
        for (PedidoFilaDTO d : pedidoService.listarAdmin(estado)) {
            pedidos.add(mapa("idPedido", d.idPedido(), "idUsuario", d.idUsuario(), "nombreCliente", d.nombreCliente(),
                    "fecha", d.fecha(), "total", d.total(), "estado", d.estado(), "direccionEnvio", d.direccionEnvio(),
                    "metodoPago", d.metodoPago(), "lineas", lineas(d.lineas())));
        }
        return mapa("atendidoPor", NOMBRE_CLASE, "estado", estado.name(), "totalPedidos", pedidos.size(),
                "pedidos", pedidos);
    }

    private List<Map<String, Object>> lineas(List<LineaPedidoDTO> lineas) {
        List<Map<String, Object>> salida = new ArrayList<>();
        for (LineaPedidoDTO l : lineas) {
            salida.add(mapa("idProducto", l.idProducto(), "nombre", l.nombre(), "imagenUrl", l.imagenUrl(),
                    "talla", l.talla(), "color", l.color(), "cantidad", l.cantidad(),
                    "precioUnitario", l.precioUnitario()));
        }
        return salida;
    }
}
