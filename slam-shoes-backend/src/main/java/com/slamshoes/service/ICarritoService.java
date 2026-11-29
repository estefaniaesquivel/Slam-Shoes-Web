package com.slamshoes.service;

import java.util.List;

import com.slamshoes.dto.CarritoItemDTO;
import com.slamshoes.model.Carrito;
import com.slamshoes.model.CarritoDetalle;

// REFACTOR: Extract Interface
// RAZON: Antes CarritoController dependía de 5 repositorios y de OfertaService concretos, así que no se podía probar sin
// base de datos. Ahora depende de esta interfaz y las pruebas del controlador usan un ICarritoService simulado
/**
 * Casos de uso del carrito de compras guardado en la base de datos (RF-15)
 */
public interface ICarritoService {

    /**
     * Carrito del usuario; si todavía no tiene uno, lo crea.
     *
     * @param idUsuario cliente
     * @return carrito existente o recién creado
     */
    Carrito obtenerCarritoPorUsuario(Long idUsuario);

    /**
     * Carrito del usuario listo para mostrarse, con el precio final de cada artículo (oferta vigente incluida).
     * Se omiten las líneas cuya talla o producto ya no existen.
     *
     * @param idUsuario cliente
     * @return artículos del carrito; lista vacía si el usuario no tiene carrito
     */
    List<CarritoItemDTO> obtenerItems(Long idUsuario);

    /**
     * Líneas guardadas de un carrito.
     *
     * @param idCarrito carrito
     * @return detalles del carrito
     */
    List<CarritoDetalle> obtenerDetalles(Long idCarrito);

    /**
     * Reemplaza todas las líneas del carrito por las recibidas y actualiza su fecha.
     *
     * @param idCarrito carrito
     * @param nuevosDetalles líneas activas que deben quedar guardadas
     * @return líneas guardadas
     */
    List<CarritoDetalle> sincronizarCarrito(Long idCarrito, List<CarritoDetalle> nuevosDetalles);

    /**
     * Quita una talla del carrito.
     *
     * @param idCarrito carrito
     * @param idVariante talla a quitar
     */
    void eliminarItem(Long idCarrito, Long idVariante);
}
