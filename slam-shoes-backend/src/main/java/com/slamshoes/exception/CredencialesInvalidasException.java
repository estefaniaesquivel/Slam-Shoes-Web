package com.slamshoes.exception;

// REFACTOR: Replace Error Code with Exception
// RAZÓN: Antes el login devolvía el estado NO_AUTORIZADO dentro de una Respuesta del Broker y el controlador lo traducía a
// 401. Ahora UsuarioService lanza esta excepción y GlobalExceptionHandler responde HTTP 401 con {"error": mensaje}. El
// mensaje es el mismo para correo inexistente y contraseña incorrecta para no revelar cuál de los dos falló.
/**
 * Se lanza cuando el correo o la contraseña no coinciden con ninguna cuenta.
 */
public class CredencialesInvalidasException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje estándar que ya ve el frontend.
     */
    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}