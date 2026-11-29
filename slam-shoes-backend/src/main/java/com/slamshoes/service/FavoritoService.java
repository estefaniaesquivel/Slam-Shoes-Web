package com.slamshoes.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.slamshoes.model.Favorito;
import com.slamshoes.model.Producto;
import com.slamshoes.repository.FavoritoRepository;
import com.slamshoes.repository.ProductoRepository;

// REFACTOR: Extract Class
// RAZON: Antes FavoritoController consultaba FavoritoRepository y ProductoRepository directamente y decidía ahí cómo
// evitar duplicados y cómo reconstruir los productos favoritos. Ahora esas reglas viven en este @Service y el
// controlador solo recibe y responde HTTP.
@Service
public class FavoritoService implements IFavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final ProductoRepository productoRepository;

    public FavoritoService(FavoritoRepository favoritoRepository, ProductoRepository productoRepository) {
        this.favoritoRepository = favoritoRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Favorito> listarFavoritosPorUsuario(Long idUsuario) {
        return favoritoRepository.findByIdUsuario(idUsuario);
    }

    // Productos favoritos del usuario (para restaurarlos al iniciar sesión)
    @Override
    @Transactional(readOnly = true)
    public List<Producto> listarProductosFavoritos(Long idUsuario) {
        return favoritoRepository.findByIdUsuario(idUsuario).stream()
                .map(f -> productoRepository.findById(f.getIdProducto()).orElse(null))
                .filter(p -> p != null)
                .toList();
    }

    @Override
    @Transactional
    public Favorito agregarFavorito(Favorito favorito) {
        // Evita duplicados (hay una restricción única usuario-producto)
        if (!existeFavorito(favorito)) {
            return favoritoRepository.save(favorito);
        }
        return buscarFavoritoExistente(favorito).orElse(favorito);
    }

    @Override
    @Transactional
    public void eliminarFavorito(Long idUsuario, Long idProducto) {
        favoritoRepository.deleteByIdUsuarioAndIdProducto(idUsuario, idProducto);
    }

    // REFACTOR: Extract Method
    // RAZON: Antes agregarFavorito del controlador tenía el "ya existe?" y la búsqueda del favorito existente
    // escritos en línea dentro del if, con un stream encadenado dentro del return. Ahora son dos preguntas con nombre
    // (existeFavorito y buscarFavoritoExistente) y agregarFavorito se lee como una regla: si no existe, se guarda.
    private boolean existeFavorito(Favorito favorito) {
        return favoritoRepository.existsByIdUsuarioAndIdProducto(favorito.getIdUsuario(), favorito.getIdProducto());
    }

    private Optional<Favorito> buscarFavoritoExistente(Favorito favorito) {
        return favoritoRepository.findByIdUsuario(favorito.getIdUsuario()).stream()
                .filter(f -> f.getIdProducto().equals(favorito.getIdProducto()))
                .findFirst();
    }
}
