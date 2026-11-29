package com.slamshoes.service;

import java.util.List;

import com.slamshoes.model.Favorito;
import com.slamshoes.model.Producto;

// REFACTOR: Extract Interface
// RAZON: Antes FavoritoController dependía directamente de FavoritoRepository y ProductoRepository. Ahora depende de esta
// interfaz y las pruebas del controlador usan un IFavoritoService simulado sin base de datos
/**
 * Casos de uso de los productos favoritos del cliente (RF-14).
 */
public interface IFavoritoService {

    /**
     * Favoritos del usuario (solo los registros).
     *
     * @param idUsuario cliente
     * @return favoritos del cliente
     */
    List<Favorito> listarFavoritosPorUsuario(Long idUsuario);

    /**
     * Productos favoritos del usuario, en el orden en que los marcó; se omiten los productos que ya no existen.
     *
     * @param idUsuario cliente
     * @return productos favoritos
     */
    List<Producto> listarProductosFavoritos(Long idUsuario);

    /**
     * Agrega un favorito. Si el usuario ya lo tenía, devuelve el existente en lugar de duplicarlo.
     *
     * @param favorito usuario y producto
     * @return favorito guardado o ya existente
     */
    Favorito agregarFavorito(Favorito favorito);

    /**
     * Quita un producto de los favoritos del usuario.
     *
     * @param idUsuario cliente
     * @param idProducto producto
     */
    void eliminarFavorito(Long idUsuario, Long idProducto);
}
