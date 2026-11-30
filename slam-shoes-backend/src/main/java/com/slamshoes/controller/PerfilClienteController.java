package com.slamshoes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.PerfilClienteDTO;
import com.slamshoes.model.PerfilCliente;
import com.slamshoes.service.IPerfilClienteService;

// REFACTOR: Move Method (y Hide Delegate)
// RAZÓN: Antes este controlador tenía dos repositorios @Autowired, el Set METODOS_PAGO, la validación del método de pago y
// la construcción y guardado del perfil. Todo eso se movió a PerfilClienteService; aquí solo queda traducir HTTP y delegar
// en IPerfilClienteService. Las rutas y los códigos siguen igual (200, 400 método inválido, 404 usuario inexistente).
@RestController
@RequestMapping("/api/perfiles")
@CrossOrigin(origins = "*")
public class PerfilClienteController {

    private final IPerfilClienteService perfilService;

    /**
     * @param perfilService casos de uso del perfil de cliente
     */
    public PerfilClienteController(IPerfilClienteService perfilService) {
        this.perfilService = perfilService;
    }

    // Perfil del cliente; si aún no lo ha llenado devuelve uno vacío
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<PerfilCliente> obtener(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(perfilService.obtener(idUsuario));
    }

    // Crea o actualiza el perfil (dirección, método de pago como texto y talla preferida)
    @PutMapping("/usuario/{idUsuario}")
    public ResponseEntity<PerfilCliente> guardar(@PathVariable Long idUsuario, @RequestBody PerfilClienteDTO datos) {
        return ResponseEntity.ok(perfilService.guardar(idUsuario, datos));
    }
}