package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.model.Producto;

/*REFACTOR: Extract Interface
RAZON: Separa el contrato de productos de su implementación para desacoplar ProductoController y permitir pruebas web con un IProductoService simulado.*/

public interface IProductoService {

    List<Producto> listarProductos();
    Optional<Producto> obtenerProductoPorId(Long id);
    Optional<List<VarianteModeloDTO>> listarVariantes(Long id);
    Producto guardarProducto(Producto producto);
    Optional<Producto> actualizarProducto(Long id, Producto detalles);
    boolean eliminarProducto(Long id);
}
