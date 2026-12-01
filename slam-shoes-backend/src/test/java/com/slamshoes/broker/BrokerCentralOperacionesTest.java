package com.slamshoes.broker;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas del cambio en {@link BrokerCentral}: un proveedor sin lista de operaciones no se pre-valida. 
 * El Arrange se propne con un proveedor llamado catalogo
*/
class BrokerCentralOperacionesTest {
    
    private static ProveedorServicio proveedor(Set<String> operaciones) {
        return new ProveedorServicio() {
            @Override
            public Respuesta ejecutar(Solicitud s) {
                return Respuesta.exito(s.getIdSolicitud(), "ok");
            }

            @Override
            public String getNombreServicio() {
                return "catalogo";
            }

            @Override
            public Set<String> getOperacionesSoportadas() {
                return operaciones;
            }
        };
    }

    /**En el Act se prepara con el metodo "procesar" en la clase original{@link BrokerCentral} 
     * que pide parámetros de {@link Solicitud} que pide una operacion igual a la que se declara en el 
     * registro en {@link RegistroServicios}, se pone a proposito una operacion desconocida para que se rechace
     * en este caso "otra"
    */
    /**En este caso el assert verifica que el estado de la respuesta es {@link EstadoRespuesta#OPERACION_NO_SOPORTADA} 
     * ya que la operacion "otra" no esta declarada en el registro de operaciones del proveedor
    */
    @Test
    @DisplayName("Con operaciones declaradas, una operacion desconocida se rechaza")
    void validaCuandoHayLista() {
        RegistroServicios registro = new RegistroServicios();
        registro.registrar("catalogo", proveedor(Set.of("listarProductos")));
        Respuesta r = new BrokerCentral(registro).procesar(new Solicitud("catalogo", "otra", null));
        assertEquals(EstadoRespuesta.OPERACION_NO_SOPORTADA, r.getEstado());
    }


    /**
     * En este caso el assert verifica que el estado de la respuesta es {@link EstadoRespuesta#EXITO}
     * ya que no hay operaciones declaradas en el registro de operaciones del proveedor, por lo que la solicitud 
     * se reenvia al proveedor sin validacion. Si el Set.of se llenara con alguna operacion como "listarProductos" o "otra", 
     * la solicitud seria rechazada y el assert fallaria.
     */
    @Test
    @DisplayName("Sin operaciones declaradas (registro minimo {servicio,url}) la solicitud se reenvia al proveedor")
    void noValidaSinLista() {
        RegistroServicios registro = new RegistroServicios();
        registro.registrar("catalogo", proveedor(Set.of()));
        Respuesta r = new BrokerCentral(registro).procesar(new Solicitud("catalogo", "cualquiera", null));
        assertEquals(EstadoRespuesta.EXITO, r.getEstado());
    }
}
