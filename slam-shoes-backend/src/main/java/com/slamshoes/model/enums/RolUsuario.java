package com.slamshoes.model.enums;
// RAZÓN: Antes el rol era un String suelto ("CLIENTE", "ADMIN") escrito a mano en UsuarioService y comparado con
// literales en otros lugares; un error de dedo ("Cliente", "ADMINISTRADOR") se guardaba sin aviso. Ahora solo existen los
// valores de este enum. Con @Enumerated(STRING) la base de datos sigue guardando exactamente "CLIENTE" y "ADMIN", y el JSON
// que ve el frontend (usuario.rol === 'ADMIN') no cambia.
/**
 * Roles posibles de una cuenta. El nombre de cada constante es el texto que se guarda en {@code usuarios.rol}.
 */
public enum RolUsuario {
    CLIENTE,
    ADMIN
}
