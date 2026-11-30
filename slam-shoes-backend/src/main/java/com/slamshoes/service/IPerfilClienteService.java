package com.slamshoes.service;

import com.slamshoes.dto.PerfilClienteDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.exception.ValidacionException;
import com.slamshoes.model.PerfilCliente;

// REFACTOR: Extract Interface
// RAZÓN: Antes PerfilClienteController inyectaba dos repositorios y no había forma de simular el perfil en una prueba sin
// base de datos. Ahora el controlador depende de esta interfaz y las pruebas usan un IPerfilClienteService simulado.

/**
 * Casos de uso del perfil de un cliente: dirección, método de pago y talla preferida (RF-04, RF-17).
 */
public interface IPerfilClienteService {

    /**
     * Devuelve el perfil del cliente; si aún no lo ha llenado, un perfil vacío (no se guarda).
     *
     * @param idUsuario cliente dueño del perfil
     * @return perfil guardado o vacío
     * @throws RecursoNoEncontradoException si el cliente no existe
     */
    PerfilCliente obtener(Long idUsuario);

    /**
     * Crea o actualiza el perfil del cliente.
     *
     * @param idUsuario cliente dueño del perfil
     * @param datos     dirección, método de pago (texto) y talla
     * @return perfil guardado
     * @throws RecursoNoEncontradoException si el cliente no existe
     * @throws ValidacionException          si el método de pago no es válido
     */
    PerfilCliente guardar(Long idUsuario, PerfilClienteDTO datos);
}