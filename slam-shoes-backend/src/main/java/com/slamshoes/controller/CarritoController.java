package com.slamshoes.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.CarritoItemDTO;
import com.slamshoes.model.Carrito;
import com.slamshoes.model.CarritoDetalle;
import com.slamshoes.service.ICarritoService;

@RestController
@RequestMapping("/api/carrito")
@CrossOrigin(origins = "*")
public class CarritoController {

    // REFACTOR: Move Method
    // RAZON: Antes este controlador tenía 5 dependencias (CarritoRepository, CarritoDetalleRepository,
    // ProductoTallaRepository, ProductoRepository y OfertaService) y calculaba aquí los artículos, las ofertas y la
    // sincronización. Ahora esa lógica está en CarritoService y el controlador solo conoce ICarritoService, inyectado
    // por constructor; las rutas y el JSON de respuesta son los mismos
    private final ICarritoService carritoService;

    public CarritoController(ICarritoService carritoService) {
        this.carritoService = carritoService;
    }

    @GetMapping("/usuario/{idUsuario}")
    public Carrito obtenerCarritoPorUsuario(@PathVariable Long idUsuario) {
        return carritoService.obtenerCarritoPorUsuario(idUsuario);
    }

    // Carrito del usuario con los datos listos para mostrarse (se restaura al iniciar sesión)
    @GetMapping("/usuario/{idUsuario}/items")
    public List<CarritoItemDTO> obtenerItems(@PathVariable Long idUsuario) {
        return carritoService.obtenerItems(idUsuario);
    }

    @GetMapping("/{idCarrito}/detalles")
    public List<CarritoDetalle> obtenerDetalles(@PathVariable Long idCarrito) {
        return carritoService.obtenerDetalles(idCarrito);
    }

    @PostMapping("/{idCarrito}/sincronizar")
    public List<CarritoDetalle> sincronizarCarrito(@PathVariable Long idCarrito, @RequestBody List<CarritoDetalle> nuevosDetalles) {
        return carritoService.sincronizarCarrito(idCarrito, nuevosDetalles);
    }

    @DeleteMapping("/eliminar")
    public ResponseEntity<Void> eliminarItem(@RequestParam Long idCarrito, @RequestParam Long idVariante) {
        carritoService.eliminarItem(idCarrito, idVariante);
        return ResponseEntity.noContent().build();
    }
}
