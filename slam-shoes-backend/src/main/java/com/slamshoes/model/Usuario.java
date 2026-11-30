package com.slamshoes.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.slamshoes.model.enums.RolUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// REFACTOR: Remove Setting Method (y Encapsulate Field)
// RAZÓN: Antes Usuario tenía setters públicos para todo, incluidos idUsuario, contrasenaHash, rol y fechaRegistro, y
// UsuarioService los llamaba desde fuera (setRol("CLIENTE"), setFechaRegistro(now), setContrasenaHash(...)). Cualquier clase
// podía cambiar el rol o el hash de una cuenta. Ahora esos cuatro campos solo se fijan al crear la cuenta con
// registrarCliente; Hibernate sigue llenándolos por acceso a campo, así que no hace falta ningún setter.
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    private String nombre;
    private String correo;

    @JsonIgnore
    @Column(name = "contrasena_hash")
    private String contrasenaHash;

    // REFACTOR: Replace Type Code with Class (enum)
    // RAZÓN: Antes era un String; ahora es RolUsuario y la columna sigue guardando "CLIENTE" o "ADMIN".
    @Enumerated(EnumType.STRING)
    private RolUsuario rol;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    /** Constructor sin argumentos que exige JPA; el código de la aplicación usa {@link #registrarCliente}. */
    protected Usuario() {}

    // REFACTOR: Replace Constructor with Factory Method
    // RAZÓN: Antes el registro hacía new Usuario() y luego cuatro setters en distinto orden en ServicioUsuariosJpa y
    // UsuarioService (el "hash" llevaba primero la contraseña en texto plano). Ahora este método deja la cuenta completa:
    // rol siempre CLIENTE, fecha de registro actual y el hash ya calculado por el servicio.
    /**
     * Crea una cuenta nueva de cliente lista para guardarse.
     *
     * @param nombre         nombre completo
     * @param correo         correo de acceso
     * @param contrasenaHash contraseña ya encriptada con BCrypt (nunca texto plano)
     * @return la cuenta con rol CLIENTE y fecha de registro actual
     */
    public static Usuario registrarCliente(String nombre, String correo, String contrasenaHash) {
        Usuario u = new Usuario();
        u.nombre = nombre;
        u.correo = correo;
        u.contrasenaHash = contrasenaHash;
        u.rol = RolUsuario.CLIENTE;
        u.fechaRegistro = LocalDateTime.now();
        return u;
    }

    // Getters
    public Long getIdUsuario() { return idUsuario; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasenaHash() { return contrasenaHash; }

    public RolUsuario getRol() { return rol; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}