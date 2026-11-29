package com.slamshoes.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "carrito")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito")
    private Long idCarrito;

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    // Getters y Setters
    public Long getIdCarrito() { return idCarrito; }
    public void setIdCarrito(Long idCarrito) { this.idCarrito = idCarrito; }
    
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }
    
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    // REFACTOR: Encapsulate Collection
    // RAZON: Antes las líneas de un carrito se manejaban sueltas: el controlador recibía una List<CarritoDetalle>, le
    // ponía el idCarrito a cada elemento con un ciclo y las guardaba una por una, sin que el Carrito supiera nada de
    // sus líneas. Ahora el Carrito guarda su colección en un campo privado, la entrega solo en versión de solo lectura
    // (getDetalles) y la única forma de cambiarla es reemplazarDetalles(), que asigna el idCarrito a cada línea
    @Transient
    private List<CarritoDetalle> detalles = new ArrayList<>();

    /** Líneas del carrito en memoria, en solo lectura. No es una columna ni se envía en el JSON. */
    @JsonIgnore
    public List<CarritoDetalle> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }

    /** Sustituye las líneas del carrito; cada una queda asociada a este carrito. */
    public void reemplazarDetalles(List<CarritoDetalle> nuevos) {
        detalles.clear();
        for (CarritoDetalle d : nuevos) {
            d.setIdCarrito(idCarrito);
            detalles.add(d);
        }
    }
}
