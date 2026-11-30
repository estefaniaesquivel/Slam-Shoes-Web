package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.model.Producto;

public interface IProductoService {

    List<Producto> listarProductos();
    Optional<Producto> obtenerProductoPorId(Long id);
    Optional<List<VarianteModeloDTO>> listarVariantes(Long id);
    Producto guardarProducto(Producto producto);
    Optional<Producto> actualizarProducto(Long id, Producto detalles);
    boolean eliminarProducto(Long id);
}
