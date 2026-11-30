package com.slamshoes.dto;

// REFACTOR: Extract Class
// RAZÓN: Antes PUT /api/perfiles/usuario/{id} recibía la entidad PerfilCliente completa como @RequestBody, de modo que el
// cliente HTTP podía mandar idPerfil o idUsuario y la entidad necesitaba setters públicos para todo. Ahora el cuerpo se lee
// en este DTO con solo los tres campos editables, y la entidad deja de tener setters abiertos.
/**
 * Datos editables del perfil de un cliente. El método de pago llega como texto y el servicio lo valida contra
 * {@link com.slamshoes.model.enums.MetodoPago}.
 */
public class PerfilClienteDTO {
    private String direccion;
    private String metodoPago;
    private String tallaPreferida;

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public String getTallaPreferida() { return tallaPreferida; }
    public void setTallaPreferida(String tallaPreferida) { this.tallaPreferida = tallaPreferida; }
}