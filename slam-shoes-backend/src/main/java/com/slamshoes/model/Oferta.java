package com.slamshoes.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ofertas")
public class Oferta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_oferta")
    private Long idOferta;

    @Column(name = "id_producto")
    private Long idProducto;

    private String nombre; // opcional, ej. 'BUEN FIN'

    @Column(name = "porcentaje_descuento")
    private Double porcentajeDescuento;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    private Boolean activa;

    public Oferta() {}

    public Long getIdOferta() { return idOferta; }
    public void setIdOferta(Long idOferta) { this.idOferta = idOferta; }
    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Double getPorcentajeDescuento() { return porcentajeDescuento; }
    public void setPorcentajeDescuento(Double porcentajeDescuento) { this.porcentajeDescuento = porcentajeDescuento; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }
    public Boolean getActiva() { return activa; }
    public void setActiva(Boolean activa) { this.activa = activa; }

    // REFACTOR: Move Method
    // RAZON: Antes OfertaService.esVigente(Oferta) y OfertaService.precioFinal(precio, Oferta) solo leían campos de la
    // oferta (fechas y porcentaje), o sea, eran "envidia de funciones". Ahora la regla de vigencia y el cálculo del
    // precio viven en la propia Oferta; OfertaService conserva sus métodos públicos y solo delega.
    // RESPONSABLE: Integrante 3 - Agus
    /** {@code true} si "ahora" cae dentro del periodo inicio-fin de la oferta. */
    public boolean esVigente() {
        return estaDentroDeVigencia(LocalDateTime.now());
    }

    // REFACTOR: Decompose Conditional
    // RAZON: Antes la condición "!inicio.isAfter(ahora) && !fin.isBefore(ahora)" estaba escrita en línea dentro de
    // OfertaService.esVigente() y había que descifrarla. Ahora tiene nombre (estaDentroDeVigencia) y recibe la fecha como
    // parámetro, de modo que se puede probar con fechas fijas sin depender del reloj.
    // RESPONSABLE: Integrante 3 - Agus
    public boolean estaDentroDeVigencia(LocalDateTime ahora) {
        return !fechaInicio.isAfter(ahora) && !fechaFin.isBefore(ahora);
    }

    // REFACTOR: Decompose Conditional
    // RAZON: Antes precioFinal() calculaba con el porcentaje sin comprobar que fuera un número utilizable. Ahora el
    // predicado tieneDescuentoValido() dice cuándo hay descuento (porcentaje mayor que 0 y hasta 100) y
    // calcularPrecioConDescuento() lo usa como guarda.
    // RESPONSABLE: Integrante 3 - Agus
    public boolean tieneDescuentoValido() {
        return porcentajeDescuento != null && porcentajeDescuento > 0 && porcentajeDescuento <= 100;
    }

    /** precio * (1 - porcentaje/100), redondeado a 2 decimales (sin descuento válido devuelve el precio redondeado). */
    public double calcularPrecioConDescuento(double precio) {
        if (!tieneDescuentoValido()) {
            return redondear(precio);
        }
        return redondear(precio * (1 - porcentajeDescuento / 100.0));
    }

    // REFACTOR: Consolidate Conditional Expression
    // RAZON: Antes el filtro por nombre de OfertaService.mejorVisiblePorProducto(nombre) juntaba en una sola lambda tres
    // condiciones "sin filtro" (nulo, vacío) y "coincide" (comparar sin mayúsculas ni espacios). Ahora las condiciones
    // "sin filtro" se consolidan en sinFiltro(nombre) y el filtro completo es coincideConNombre(nombre).
    // RESPONSABLE: Integrante 3 - Agus
    public boolean coincideConNombre(String filtro) {
        if (sinFiltro(filtro)) {
            return true;
        }
        return nombre != null && nombre.trim().equalsIgnoreCase(filtro.trim());
    }

    private static boolean sinFiltro(String filtro) {
        return filtro == null || filtro.isBlank();
    }

    // REFACTOR: Decompose Conditional
    // RAZON: Antes OfertaService.mejorPorProducto escribía "actual == null || o.porcentaje > actual.porcentaje" dentro del
    // ciclo. Ahora la pregunta "¿esta oferta le gana a la otra?" es esMejorQue(otra).
    // RESPONSABLE: Integrante 3 - Agus
    public boolean esMejorQue(Oferta otra) {
        return otra == null || porcentajeDescuento > otra.porcentajeDescuento;
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
