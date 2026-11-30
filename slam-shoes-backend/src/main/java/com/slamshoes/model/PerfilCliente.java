package com.slamshoes.model;

import com.slamshoes.model.converter.MetodoPagoConverter;
import com.slamshoes.model.enums.MetodoPago;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// REFACTOR: Remove Setting Method (y Encapsulate Field)
// RAZÓN: Antes el controlador llenaba la entidad con cinco setters públicos (setIdUsuario, setDireccion, setMetodoPago...)
// y decidía fuera de ella cuándo un texto vacío significaba null. Ahora la entidad se crea con vacioPara(idUsuario) y se
// modifica solo con actualizarDatos, que normaliza los vacíos a null en un único lugar.
@Entity
@Table(name = "perfiles_cliente")
public class PerfilCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perfil")
    private Long idPerfil;

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(columnDefinition = "TEXT")
    private String direccion;

    // REFACTOR: Replace Type Code with Class (enum)
    // RAZÓN: Antes era un String validado contra un Set de textos en el controlador; ahora es MetodoPago y la columna
    // conserva el mismo texto gracias a MetodoPagoConverter.
    @Convert(converter = MetodoPagoConverter.class)
    @Column(name = "metodo_pago")
    private MetodoPago metodoPago;

    @Column(name = "talla_preferida")
    private String tallaPreferida;

    /** Constructor sin argumentos que exige JPA. */
    protected PerfilCliente() {}

    /**
     * Perfil en blanco para un cliente que aún no lo ha llenado (todavía no se guarda).
     *
     * @param idUsuario cliente dueño del perfil
     * @return perfil vacío ligado al cliente
     */
    public static PerfilCliente vacioPara(Long idUsuario) {
        PerfilCliente p = new PerfilCliente();
        p.idUsuario = idUsuario;
        return p;
    }

    /**
     * Reemplaza los datos editables; un texto vacío se guarda como {@code null}.
     *
     * @param direccion      dirección de envío
     * @param metodoPago     método de pago ya validado, o {@code null}
     * @param tallaPreferida talla favorita (texto libre)
     */
    public void actualizarDatos(String direccion, MetodoPago metodoPago, String tallaPreferida) {
        this.direccion = direccion;
        this.metodoPago = metodoPago;
        this.tallaPreferida = tallaPreferida == null || tallaPreferida.isBlank() ? null : tallaPreferida;
    }

    public Long getIdPerfil() { return idPerfil; }
    public Long getIdUsuario() { return idUsuario; }
    public String getDireccion() { return direccion; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public String getTallaPreferida() { return tallaPreferida; }
}