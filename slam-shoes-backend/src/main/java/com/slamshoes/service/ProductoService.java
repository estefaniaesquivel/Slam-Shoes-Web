package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.model.Marca;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.MarcaRepository;
import com.slamshoes.repository.ProductoRepository;

/*REFACTOR: Extract Class, Move Method y Replace Error Code with Exception
RAZON: Se trasladaron aquí las operaciones CRUD y el mapeo de variantes; la búsqueda de producto por ID lanza RecursoNoEncontradoException para centralizar el 404.*/

@Service
public class ProductoService implements IProductoService {

    private final ProductoRepository productoRepository;
    private final MarcaRepository marcaRepository;

    public ProductoService(ProductoRepository productoRepository, MarcaRepository marcaRepository) {
        this.productoRepository = productoRepository;
        this.marcaRepository = marcaRepository;
    }

    @Override
    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    @Override
    public Producto obtenerProductoPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto con id " + id));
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
        asignarMarcaRelacion(producto);
        return productoRepository.save(producto);
    }

    @Override
    public Optional<Producto> actualizarProducto(Long id, Producto detalles) {
        return productoRepository.findById(id).map(producto -> {
            producto.setNombre(detalles.getNombre());
            producto.setDescripcion(detalles.getDescripcion());
            producto.setPrecio(detalles.getPrecio());
            producto.setImagenUrl(detalles.getImagenUrl());
            producto.setIdCategoria(detalles.getIdCategoria());
            producto.setIdJugador(detalles.getIdJugador());
            producto.setIdColeccion(detalles.getIdColeccion());
            producto.setIdMarca(detalles.getIdMarca());
            asignarMarcaRelacion(producto);
            producto.setActivo(detalles.getActivo());
            producto.setModelo(detalles.getModelo());
            producto.setEsTendencia(detalles.getEsTendencia());
            return productoRepository.save(producto);
        });
    }

    private void asignarMarcaRelacion(Producto producto) {
        Marca marca = producto.getIdMarca() == null
                ? null
                : marcaRepository.findById(producto.getIdMarca()).orElse(null);
        producto.setMarcaRelacion(marca);
    }

    @Override
    public boolean eliminarProducto(Long id) {
        return productoRepository.findById(id).map(producto -> {
            productoRepository.delete(producto);
            return true;
        }).orElse(false);
    }
}
