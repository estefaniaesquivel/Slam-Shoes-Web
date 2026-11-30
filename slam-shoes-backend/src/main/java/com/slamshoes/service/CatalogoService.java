package com.slamshoes.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.slamshoes.model.Banner;
import com.slamshoes.model.Categoria;
import com.slamshoes.model.Coleccion;
import com.slamshoes.model.Jugador;
import com.slamshoes.model.Marca;
import com.slamshoes.model.Novedad;
import com.slamshoes.model.Producto;
import com.slamshoes.model.ProductoImagen;
import com.slamshoes.model.ProductoTalla;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.repository.BannerRepository;
import com.slamshoes.repository.CategoriaRepository;
import com.slamshoes.repository.ColeccionRepository;
import com.slamshoes.repository.JugadorRepository;
import com.slamshoes.repository.MarcaRepository;
import com.slamshoes.repository.NovedadRepository;
import com.slamshoes.repository.ProductoImagenRepository;
import com.slamshoes.repository.ProductoRepository;
import com.slamshoes.repository.ProductoTallaRepository;

/*REFACTOR: Extract Class, Move Method y Replace Error Code with Exception
RAZON: Se centralizaron consultas del catálogo y los métodos de búsqueda por ID ahora lanzan RecursoNoEncontradoException en vez de devolver códigos HTTP opcionales al controlador.*/

@Service
public class CatalogoService implements ICatalogoService {

    private final BannerRepository bannerRepository;
    private final CategoriaRepository categoriaRepository;
    private final ColeccionRepository coleccionRepository;
    private final JugadorRepository jugadorRepository;
    private final MarcaRepository marcaRepository;
    private final NovedadRepository novedadRepository;
    private final ProductoRepository productoRepository;
    private final ProductoImagenRepository productoImagenRepository;
    private final ProductoTallaRepository productoTallaRepository;

    public CatalogoService(
            BannerRepository bannerRepository,
            CategoriaRepository categoriaRepository,
            ColeccionRepository coleccionRepository,
            JugadorRepository jugadorRepository,
            MarcaRepository marcaRepository,
            NovedadRepository novedadRepository,
            ProductoRepository productoRepository,
            ProductoImagenRepository productoImagenRepository,
            ProductoTallaRepository productoTallaRepository) {
        this.bannerRepository = bannerRepository;
        this.categoriaRepository = categoriaRepository;
        this.coleccionRepository = coleccionRepository;
        this.jugadorRepository = jugadorRepository;
        this.marcaRepository = marcaRepository;
        this.novedadRepository = novedadRepository;
        this.productoRepository = productoRepository;
        this.productoImagenRepository = productoImagenRepository;
        this.productoTallaRepository = productoTallaRepository;
    }

    @Override
    public List<Banner> listarBannersActivos() {
        return bannerRepository.findByActivoTrueOrderByOrdenAsc();
    }

    @Override
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public Categoria obtenerCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la categoría con id " + id));
    }

    @Override
    public Optional<List<Producto>> listarProductosCategoria(Long id) {
        if (!categoriaRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(productosActivos(productoRepository.findByIdCategoria(id)));
    }

    @Override
    public List<Coleccion> listarColeccionesActivas() {
        return coleccionRepository.findByActivaTrueOrderByNombreAsc();
    }

    @Override
    public Coleccion obtenerColeccion(Long id) {
        return coleccionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la colección con id " + id));
    }

    @Override
    public Optional<List<Producto>> listarProductosColeccion(Long id) {
        if (!coleccionRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(productosActivos(productoRepository.findByIdColeccion(id)));
    }

    @Override
    public List<Jugador> listarJugadores() {
        return jugadorRepository.findAllByOrderByNombreAsc();
    }

    @Override
    public Jugador obtenerJugador(Long id) {
        return jugadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el jugador con id " + id));
    }

    @Override
    public Optional<List<Producto>> listarProductosJugador(Long id) {
        if (!jugadorRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(productosActivos(productoRepository.findByIdJugador(id)));
    }

    @Override
    public List<Marca> listarMarcasActivas() {
        return marcaRepository.findByActivaTrueOrderByNombreAsc();
    }

    @Override
    public Marca obtenerMarca(Long id) {
        return marcaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe la marca con id " + id));
    }

    @Override
    public Optional<List<Producto>> listarProductosMarca(Long id) {
        if (!marcaRepository.existsById(id)) {
            return Optional.empty();
        }
        return Optional.of(productosActivos(productoRepository.findByIdMarca(id)));
    }

    @Override
    public List<Producto> listarProductosNovedad() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Long> ids = novedadRepository
                .findByFechaInicioLessThanEqualAndFechaFinGreaterThanEqualOrderByFechaInicioDesc(ahora, ahora)
                .stream()
                .map(Novedad::getIdProducto)
                .distinct()
                .toList();
        Map<Long, Producto> productosPorId = productoRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Producto::getIdProducto, Function.identity()));
        return ids.stream()
                .map(productosPorId::get)
                .filter(producto -> producto != null && !Boolean.FALSE.equals(producto.getActivo()))
                .toList();
    }

    @Override
    public List<ProductoImagen> listarImagenesProducto(Long idProducto) {
        return productoImagenRepository.findByIdProducto(idProducto);
    }

    @Override
    public List<ProductoTalla> listarTallasConStock() {
        return productoTallaRepository.findAll().stream()
                .filter(talla -> talla.getStock() != null && talla.getStock() > 0)
                .toList();
    }

    @Override
    public List<ProductoTalla> listarTallasProducto(Long idProducto) {
        return productoTallaRepository.findByIdProducto(idProducto);
    }

    private List<Producto> productosActivos(List<Producto> productos) {
        return productos.stream()
                .filter(producto -> !Boolean.FALSE.equals(producto.getActivo()))
                .toList();
    }
}
