package com.slamshoes.service;

import com.slamshoes.dto.RegistroDTO;
import com.slamshoes.dto.UsuarioPublicoDTO;
import com.slamshoes.exception.CorreoYaRegistradoException;
import com.slamshoes.exception.CredencialesInvalidasException;
import com.slamshoes.exception.ValidacionException;

// REFACTOR: Extract Interface
// RAZÓN: Antes UsuarioController dependía de BrokerGateway y de cadenas de operación ("usuarios", "autenticar",
// "registrar") y UsuarioService solo exponía registrarUsuario(Usuario) y validarLogin(...) a un proveedor. Ahora el
// controlador y el proveedor del Broker dependen de esta interfaz: las pruebas simulan un IUsuarioService y el controlador
// ya no sabe nada del Broker.

/**
 * Casos de uso de cuentas de usuario: iniciar sesión y registro público (RF-01, RF-02, RF-04).
 */
public interface IUsuarioService {

    /**
     * Valida correo y contraseña (BCrypt) y devuelve los datos públicos de la cuenta.
     *
     * @param correo     correo escrito en el formulario
     * @param contrasena contraseña en texto plano
     * @return datos públicos de la cuenta (sin hash)
     * @throws ValidacionException           si falta el correo o la contraseña
     * @throws CredencialesInvalidasException si no coinciden con ninguna cuenta
     */
    UsuarioPublicoDTO autenticar(String correo, String contrasena);

    /**
     * Crea una cuenta nueva siempre con rol CLIENTE y contraseña encriptada.
     *
     * @param datos nombre, correo y contraseña del formulario
     * @return datos públicos de la cuenta creada
     * @throws ValidacionException           si faltan datos, la contraseña es corta o el correo no tiene "@"
     * @throws CorreoYaRegistradoException   si el correo ya existe
     */
    UsuarioPublicoDTO registrar(RegistroDTO datos);
}