package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import com.slamshoes.model.Banner;
import com.slamshoes.model.Categoria;
import com.slamshoes.model.Coleccion;
import com.slamshoes.model.Jugador;
import com.slamshoes.model.Marca;
import com.slamshoes.model.Producto;
import com.slamshoes.model.ProductoImagen;
import com.slamshoes.model.ProductoTalla;

/*REFACTOR: Extract Interface
RAZON: Define un contrato para las consultas del catálogo, permitiendo que los controladores dependan de una abstracción y que sus pruebas web puedan simular el servicio.*/

public interface ICatalogoService {

    List<Banner> listarBannersActivos();

    List<Categoria> listarCategorias();
    Optional<Categoria> obtenerCategoria(Long id);
    Optional<List<Producto>> listarProductosCategoria(Long id);

    List<Coleccion> listarColeccionesActivas();
    Optional<Coleccion> obtenerColeccion(Long id);
    Optional<List<Producto>> listarProductosColeccion(Long id);

    List<Jugador> listarJugadores();
    Optional<Jugador> obtenerJugador(Long id);
    Optional<List<Producto>> listarProductosJugador(Long id);

    List<Marca> listarMarcasActivas();
    Optional<Marca> obtenerMarca(Long id);
    Optional<List<Producto>> listarProductosMarca(Long id);

    List<Producto> listarProductosNovedad();
    List<ProductoImagen> listarImagenesProducto(Long idProducto);
    List<ProductoTalla> listarTallasConStock();
    List<ProductoTalla> listarTallasProducto(Long idProducto);
}
