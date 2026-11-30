package com.slamshoes.proveedores;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.slamshoes.broker.EstadoRespuesta;
import com.slamshoes.broker.ProveedorServicio;
import com.slamshoes.broker.Respuesta;
import com.slamshoes.broker.Solicitud;
import com.slamshoes.dto.RegistroDTO;
import com.slamshoes.dto.UsuarioPublicoDTO;
import com.slamshoes.exception.CorreoYaRegistradoException;
import com.slamshoes.exception.CredencialesInvalidasException;
import com.slamshoes.exception.ValidacionException;
import static com.slamshoes.providers.ProveedorUtil.mapa;
import com.slamshoes.service.IUsuarioService;

// REFACTOR: Extract Class (la lógica sale; queda un adaptador)
// RAZÓN: Antes esta clase tenía las validaciones, la comparación BCrypt, el armado del usuario y tres dependencias
// @Autowired (repositorio, servicio y codificador). Esa lógica ahora vive en UsuarioService; aquí solo se traducen los
// parámetros del Broker a llamadas de IUsuarioService y las excepciones a EstadoRespuesta. El servicio "usuarios" sigue
// registrado en el Broker (monitoreo y /api/gateway/usuarios) sin duplicar reglas de negocio.
/**
 * Proveedor del servicio "usuarios" para el Broker: adaptador delgado hacia {@link IUsuarioService}.
 *
 * Operaciones:
 *  - autenticar {correo, contrasena}          -> datos públicos del usuario (NO_AUTORIZADO si no coincide)
 *  - registrar  {nombre, correo, contrasena}  -> usuario creado (CONFLICTO si el correo ya existe)
 *
 * El controlador REST de usuarios ya no pasa por aquí: llama directo al servicio.
 */
@Component
public class ServicioUsuariosJpa implements ProveedorServicio {

    private static final String NOMBRE_CLASE = "ServicioUsuariosJpa";
    private static final Set<String> OPERACIONES = Set.of("autenticar", "registrar");

    private final IUsuarioService usuarioService;

    /**
     * @param usuarioService servicio con las reglas de negocio de cuentas
     */
    public ServicioUsuariosJpa(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public String getNombreServicio() {
        return "usuarios";
    }

    @Override
    public Set<String> getOperacionesSoportadas() {
        return OPERACIONES;
    }

    @Override
    public Respuesta ejecutar(Solicitud solicitud) {
        String id = solicitud.getIdSolicitud();
        Map<String, Object> p = solicitud.getParametros();
        try {
            switch (solicitud.getOperacion()) {
                case "autenticar":
                    return Respuesta.exito(id, resultado(usuarioService.autenticar(
                            texto(p.get("correo")), texto(p.get("contrasena")))));
                case "registrar":
                    return Respuesta.exito(id, resultado(usuarioService.registrar(leerRegistro(p))));
                default:
                    return Respuesta.error(id, EstadoRespuesta.OPERACION_NO_SOPORTADA,
                            "Operacion no soportada: " + solicitud.getOperacion());
            }
        } catch (CredencialesInvalidasException e) {
            return Respuesta.error(id, EstadoRespuesta.NO_AUTORIZADO, e.getMessage());
        } catch (CorreoYaRegistradoException e) {
            return Respuesta.error(id, EstadoRespuesta.CONFLICTO, e.getMessage());
        } catch (ValidacionException e) {
            return Respuesta.error(id, EstadoRespuesta.PARAMETROS_INVALIDOS, e.getMessage());
        }
    }

    private static RegistroDTO leerRegistro(Map<String, Object> p) {
        RegistroDTO datos = new RegistroDTO();
        datos.setNombre(texto(p.get("nombre")));
        datos.setCorreo(texto(p.get("correo")));
        datos.setContrasena(texto(p.get("contrasena")));
        return datos;
    }

    /** Datos que pueden salir del proveedor: nunca el hash de la contraseña. */
    private static Map<String, Object> resultado(UsuarioPublicoDTO u) {
        return mapa("atendidoPor", NOMBRE_CLASE, "idUsuario", u.idUsuario(), "nombre", u.nombre(),
                "correo", u.correo(), "rol", u.rol() == null ? null : u.rol().name(), "fechaRegistro", u.fechaRegistro());
    }

    // No se recorta: la contraseña debe viajar tal cual; el servicio recorta nombre y correo.
    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}