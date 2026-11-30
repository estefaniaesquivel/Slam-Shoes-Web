package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.ProductoRepository;

/*REFACTOR: Extract Class y Move Method
RAZON: Se trasladaron aquí las operaciones CRUD de productos y el mapeo de variantes a VarianteModeloDTO que antes pertenecían a ProductoController.*/

@Service
public class ProductoService implements IProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> obtenerProductoPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Override
    public Optional<List<VarianteModeloDTO>> listarVariantes(Long id) {
        return productoRepository.findById(id).map(actual -> {
            String modelo = actual.getModelo() == null ? "" : actual.getModelo().trim();
            List<Producto> productos = modelo.isEmpty()
                    ? List.of(actual)
                    : productoRepository.findByModeloIgnoreCase(modelo);
            return productos.stream()
                    .filter(producto -> producto.getIdProducto().equals(id)
                            || !Boolean.FALSE.equals(producto.getActivo()))
                    .sorted((a, b) -> Long.compare(a.getIdProducto(), b.getIdProducto()))
                    .map(producto -> new VarianteModeloDTO(
                            producto.getIdProducto(), producto.getNombre(), producto.getImagenUrl()))
                    .toList();
        });
    }

    @Override
    public Producto guardarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public Optional<Producto> actualizarProducto(Long id, Producto detalles) {
        return productoRepository.findById(id).map(producto -> {
            producto.setNombre(detalles.getNombre());
            producto.setMarca(detalles.getMarca());
            producto.setDescripcion(detalles.getDescripcion());
            producto.setPrecio(detalles.getPrecio());
            producto.setImagenUrl(detalles.getImagenUrl());
            producto.setIdCategoria(detalles.getIdCategoria());
            producto.setIdJugador(detalles.getIdJugador());
            producto.setIdColeccion(detalles.getIdColeccion());
            producto.setIdMarca(detalles.getIdMarca());
            producto.setActivo(detalles.getActivo());
            producto.setModelo(detalles.getModelo());
            producto.setEsTendencia(detalles.getEsTendencia());
            return productoRepository.save(producto);
        });
    }

    @Override
    public boolean eliminarProducto(Long id) {
        return productoRepository.findById(id).map(producto -> {
            productoRepository.delete(producto);
            return true;
        }).orElse(false);
    }
}
