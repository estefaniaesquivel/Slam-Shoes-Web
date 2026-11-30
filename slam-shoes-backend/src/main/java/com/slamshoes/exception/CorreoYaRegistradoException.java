package com.slamshoes.exception;

// REFACTOR: Replace Error Code with Exception
// RAZÓN: Antes el registro devolvía un estado CONFLICTO dentro de una Respuesta del Broker y el controlador lo traducía a
// 409 con RespuestaHttp. Ahora UsuarioService lanza esta excepción y GlobalExceptionHandler responde HTTP 409 con
// {"error": mensaje}.
/**
 * Se lanza al registrar una cuenta con un correo que ya existe.
 */
public class CorreoYaRegistradoException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje estándar que ya ve el frontend.
     */
    public CorreoYaRegistradoException() {
        super("Ese correo ya está registrado");
    }
}