package com.slamshoes.dto;

import java.time.LocalDateTime;

import com.slamshoes.model.Usuario;
import com.slamshoes.model.enums.RolUsuario;

// REFACTOR: Extract Class
// RAZÓN: Antes ServicioUsuariosJpa armaba a mano un Map con los datos "públicos" del usuario (mapa("idUsuario", ...,
// "rol", ...)) para no exponer el hash. Ahora este record es el único contrato de salida: no tiene campo de contraseña, así
// que es imposible filtrarla por accidente, y lo comparten el controlador, el servicio y el proveedor del Broker.
/**
 * Datos de una cuenta que pueden salir del servidor (nunca incluye la contraseña ni su hash).
 *
 * @param idUsuario     identificador de la cuenta
 * @param nombre        nombre completo
 * @param correo        correo de acceso
 * @param rol           rol de la cuenta
 * @param fechaRegistro momento en que se creó la cuenta
 */
public record UsuarioPublicoDTO(Long idUsuario, String nombre, String correo, RolUsuario rol,
                                LocalDateTime fechaRegistro) {

    /**
     * Copia los campos públicos de una entidad.
     *
     * @param u usuario guardado
     * @return su versión pública
     */
    public static UsuarioPublicoDTO desde(Usuario u) {
        return new UsuarioPublicoDTO(u.getIdUsuario(), u.getNombre(), u.getCorreo(), u.getRol(), u.getFechaRegistro());
    }
}