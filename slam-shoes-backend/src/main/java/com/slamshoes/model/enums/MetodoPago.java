package com.slamshoes.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

// REFACTOR: Replace Type Code with Class (enum)
// RAZÓN: Antes los métodos de pago eran dos textos sueltos en un Set<String> dentro de PerfilClienteController
// (METODOS_PAGO) y cada comprobación era un contains() sobre cadenas. Ahora el enum es la única lista de valores válidos
// y conserva el texto que ya existe en la base de datos y en el frontend ("Tarjeta de débito", "Tarjeta de crédito"), por
// eso @JsonValue y el convertidor devuelven ese texto y no el nombre de la constante.
/**
 * Métodos de pago que un cliente puede guardar en su perfil.
 */
public enum MetodoPago {
    TARJETA_DEBITO("Tarjeta de débito"),
    TARJETA_CREDITO("Tarjeta de crédito");

    private final String texto;

    MetodoPago(String texto) {
        this.texto = texto;
    }

    /**
     * @return texto visible que se guarda en la base de datos y se muestra en el frontend
     */
    @JsonValue
    public String getTexto() {
        return texto;
    }

    /**
     * Convierte el texto recibido de un formulario. Vacío o nulo significa "sin método de pago".
     *
     * @param texto texto enviado por el cliente
     * @return el método de pago, o {@code null} si el texto viene vacío
     * @throws com.slamshoes.exception.ValidacionException si el texto no corresponde a ningún método
     */
    public static MetodoPago desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        MetodoPago encontrado = buscar(texto);
        if (encontrado == null) {
            throw new com.slamshoes.exception.ValidacionException("Método de pago no válido");
        }
        return encontrado;
    }

    /**
     * Versión tolerante para leer la base de datos: un texto desconocido (dato viejo) se trata como "sin método".
     *
     * @param texto valor guardado en {@code perfiles_cliente.metodo_pago}
     * @return el método de pago, o {@code null} si es vacío o desconocido
     */
    public static MetodoPago desdeBaseDeDatos(String texto) {
        return texto == null ? null : buscar(texto);
    }

    private static MetodoPago buscar(String texto) {
        for (MetodoPago m : values()) {
            if (m.texto.equals(texto)) {
                return m;
            }
        }
        return null;
    }
}
