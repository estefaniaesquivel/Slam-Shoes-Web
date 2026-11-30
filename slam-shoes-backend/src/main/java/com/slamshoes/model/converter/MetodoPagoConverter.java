package com.slamshoes.model.converter;

import com.slamshoes.model.enums.MetodoPago;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// REFACTOR: Replace Type Code with Class (enum)
// RAZÓN: perfiles_cliente.metodo_pago ya guarda el texto "Tarjeta de débito"/"Tarjeta de crédito" y no se debe migrar. Con
// este convertidor la entidad usa el enum MetodoPago y la columna sigue siendo el mismo texto, sin cambios en Supabase.
/**
 * Traduce {@link MetodoPago} al texto guardado en la columna {@code metodo_pago} y de regreso.
 */
@Converter
public class MetodoPagoConverter implements AttributeConverter<MetodoPago, String> {

    @Override
    public String convertToDatabaseColumn(MetodoPago metodo) {
        return metodo == null ? null : metodo.getTexto();
    }

    @Override
    public MetodoPago convertToEntityAttribute(String texto) {
        return MetodoPago.desdeBaseDeDatos(texto);
    }
}