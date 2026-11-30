package com.slamshoes.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.slamshoes.dto.LoginDTO;
import com.slamshoes.dto.RegistroDTO;
import com.slamshoes.dto.UsuarioPublicoDTO;
import com.slamshoes.service.IUsuarioService;

// REFACTOR: Move Method (y Hide Delegate)
// RAZÓN: Antes este controlador conocía el Broker: armaba un Map de parámetros, llamaba a gateway.enviar("usuarios",
// "autenticar"/"registrar", ...) y traducía la Respuesta con RespuestaHttp. Ahora recibe el DTO, llama a IUsuarioService y
// devuelve el resultado; los errores los traduce GlobalExceptionHandler (400, 401, 409). Las rutas y los códigos son los
// mismos de antes.
/**
 * Controlador de usuarios: solo maneja HTTP; la autenticación (BCrypt) y el registro (rol siempre CLIENTE, hash nunca
 * expuesto) viven en {@link IUsuarioService}.
 */
@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173") // Permite la conexión con tu frontend de Vue
public class UsuarioController {

    private final IUsuarioService usuarioService;

    /**
     * @param usuarioService casos de uso de cuentas
     */
    public UsuarioController(IUsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // REFACTOR: Introduce Parameter Object (LoginDTO ya existía sin usarse)
    // RAZÓN: Antes el cuerpo del login era un Map<String, String> con las llaves "correo" y "contrasena" escritas a mano;
    // ahora se lee con LoginDTO, que ya tenía esos dos campos y nadie usaba.
    // Login (200 con el usuario público, 401 si las credenciales no coinciden, 400 si falta algún dato)
    @PostMapping("/login")
    public ResponseEntity<UsuarioPublicoDTO> login(@RequestBody LoginDTO credenciales) {
        return ResponseEntity.ok(usuarioService.autenticar(credenciales.getCorreo(), credenciales.getContrasena()));
    }

    // Registro público de clientes nuevos (201, 400 o 409 si el correo ya existe)
    @PostMapping("/registro")
    public ResponseEntity<UsuarioPublicoDTO> registro(@RequestBody RegistroDTO datos) {
        return ResponseEntity.status(201).body(usuarioService.registrar(datos));
    }
}