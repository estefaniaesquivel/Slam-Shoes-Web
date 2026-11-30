package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.VarianteModeloDTO;
import com.slamshoes.model.Producto;
import com.slamshoes.service.IProductoService;

/*REFACTOR: Extract Class, Move Method y Extract Interface
RAZON: Las operaciones CRUD y el mapeo de variantes se movieron a ProductoService, y el controlador depende de IProductoService para aislar pruebas web de la implementación.*/

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*") // Permite la comunicación con el frontend de Vue.js
public class ProductoController {

    private final IProductoService productoService;

    public ProductoController(IProductoService productoService) {
        this.productoService = productoService;
    }

    // 1. READ: Obtener todos los productos (para la tienda y el panel admin)
    @GetMapping
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    // 2. READ BY ID: Obtener un producto específico para cuando el admin pulse "Editar"
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerProductoPorId(@PathVariable Long id) {
        return productoService.obtenerProductoPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Variantes de diseño: los productos activos con el mismo "modelo" (incluye al propio producto).
    // Cada uno se muestra con su portada (imagen de orden 1 = productos.imagen_url).
    @GetMapping("/{id}/variantes")
    public ResponseEntity<List<VarianteModeloDTO>> variantes(@PathVariable Long id) {
        return productoService.listarVariantes(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 3. CREATE: Registrar un nuevo producto desde el formulario del administrador
    @PostMapping
    public Producto guardarProducto(@RequestBody Producto producto) {
        return productoService.guardarProducto(producto);
    }

    // 4. UPDATE: Modificar un producto existente
    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizarProducto(@PathVariable Long id, @RequestBody Producto productoDetalles) {
        return productoService.actualizarProducto(id, productoDetalles)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5. DELETE: Eliminar un producto del sistema
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> eliminarProducto(@PathVariable Long id) {
        if (!productoService.eliminarProducto(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}