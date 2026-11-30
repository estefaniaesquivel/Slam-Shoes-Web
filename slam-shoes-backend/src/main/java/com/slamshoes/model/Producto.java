package com.slamshoes.model;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/*REFACTOR: Replace Magic Number/String
RAZON: Se eliminó el campo marca duplicado; el nombre se obtiene de la relación Marca asociada a idMarca, manteniendo la salida JSON como texto.*/

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @Column(name = "id_categoria")
    private Long idCategoria;

    @Column(name = "id_jugador")
    private Long idJugador;

    @Column(name = "id_coleccion")
    private Long idColeccion; // Llave foránea hacia la tabla colecciones

    @Column(name = "id_marca")
    private Long idMarca; // Llave foránea hacia la tabla marcas

    @JsonIgnore
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_marca", insertable = false, updatable = false)
    private Marca marcaRelacion;

    private String nombre;
    
    @Column(columnDefinition = "TEXT")
    private String descripcion;
    
    private Double precio;

    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;

    private Boolean activo;

    private String modelo;

    @Column(name = "es_tendencia")
    private Boolean esTendencia;

    // Constructores
    public Producto() {}

    // Getters y Setters
    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }

    public Long getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Long idCategoria) { this.idCategoria = idCategoria; }

    public Long getIdJugador() { return idJugador; }
    public void setIdJugador(Long idJugador) { this.idJugador = idJugador; }

    public Long getIdColeccion() { return idColeccion; }
    public void setIdColeccion(Long idColeccion) { this.idColeccion = idColeccion; }

    public Long getIdMarca() { return idMarca; }
    public void setIdMarca(Long idMarca) {
        if (!Objects.equals(this.idMarca, idMarca)) {
            marcaRelacion = null;
        }
        this.idMarca = idMarca;
    }

    @JsonProperty(value = "marca", access = JsonProperty.Access.READ_ONLY)
    public String getMarca() {
        return marcaRelacion == null ? null : marcaRelacion.getNombre();
    }

    @JsonIgnore
    public void setMarcaRelacion(Marca marcaRelacion) {
        this.marcaRelacion = marcaRelacion;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public String getImagenUrl() { return imagenUrl; }
    public void setImagenUrl(String imagenUrl) { this.imagenUrl = imagenUrl; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public Boolean getEsTendencia() { return esTendencia; }
    public void setEsTendencia(Boolean esTendencia) { this.esTendencia = esTendencia; }
}