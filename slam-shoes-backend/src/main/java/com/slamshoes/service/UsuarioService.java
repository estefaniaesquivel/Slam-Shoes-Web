package com.slamshoes.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.slamshoes.dto.RegistroDTO;
import com.slamshoes.dto.UsuarioPublicoDTO;
import com.slamshoes.exception.CorreoYaRegistradoException;
import com.slamshoes.exception.CredencialesInvalidasException;
import com.slamshoes.exception.ValidacionException;
import com.slamshoes.model.Usuario;
import com.slamshoes.repository.UsuarioRepository;

// REFACTOR: Replace Nested Conditional with Guard Clauses (y Replace Error Code with Exception)
// RAZÓN: Antes la validación del registro y del login vivía en ServicioUsuariosJpa como cadenas de if que devolvían
// Respuesta.error(PARAMETROS_INVALIDOS / CONFLICTO / NO_AUTORIZADO). Ahora cada regla es una guarda al inicio que lanza su
// excepción (ValidacionException, CorreoYaRegistradoException, CredencialesInvalidasException) y el camino feliz queda
// al final, sin anidar ni repetir códigos de estado.
// REFACTOR: Replace Setter Injection with Constructor Injection (Encapsulate Field)
// RAZÓN: Antes UsuarioService tenía dos campos privados con @Autowired que no se podían crear sin Spring ni simular en una
// prueba sin reflexión. Ahora son private final y se reciben por constructor.
// REFACTOR: Move Method
// RAZÓN: Antes la regla "el rol de un registro público siempre es CLIENTE" y el hash de la contraseña se aplicaban desde
// fuera con setters (usuario.setRol("CLIENTE")). Ahora el servicio encripta y delega en Usuario.registrarCliente.
/**
 * Reglas de negocio de cuentas de usuario. Implementa {@link IUsuarioService}.
 */
@Service
public class UsuarioService implements IUsuarioService {

    private static final int LONGITUD_MINIMA_CONTRASENA = 6;

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * @param usuarioRepository acceso a la tabla usuarios
     * @param passwordEncoder   codificador BCrypt compartido (bean de SecurityConfig)
     */
    public UsuarioService(UsuarioRepository usuarioRepository, BCryptPasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UsuarioPublicoDTO autenticar(String correo, String contrasena) {
        String correoLimpio = texto(correo);
        if (correoLimpio.isEmpty() || contrasena == null || contrasena.isEmpty()) {
            throw new ValidacionException("Escribe tu correo y tu contraseña");
        }

        Usuario usuario = usuarioRepository.findByCorreo(correoLimpio);
        // Mismo error si falla el correo o la contraseña: no se revela cuál de los dos fue
        if (usuario == null || usuario.getContrasenaHash() == null
                || !passwordEncoder.matches(contrasena, usuario.getContrasenaHash())) {
            throw new CredencialesInvalidasException();
        }
        return UsuarioPublicoDTO.desde(usuario);
    }

    @Override
    @Transactional
    public UsuarioPublicoDTO registrar(RegistroDTO datos) {
        String nombre = texto(datos == null ? null : datos.getNombre());
        String correo = texto(datos == null ? null : datos.getCorreo());
        String contrasena = datos == null || datos.getContrasena() == null ? "" : datos.getContrasena();

        if (nombre.isEmpty() || correo.isEmpty() || contrasena.length() < LONGITUD_MINIMA_CONTRASENA) {
            throw new ValidacionException("Nombre, correo y contraseña (mínimo 6 caracteres) son obligatorios");
        }
        if (!correo.contains("@")) {
            throw new ValidacionException("El correo '" + correo + "' no es válido");
        }
        if (usuarioRepository.findByCorreo(correo) != null) {
            throw new CorreoYaRegistradoException();
        }

        Usuario nuevo = Usuario.registrarCliente(nombre, correo, passwordEncoder.encode(contrasena));
        return UsuarioPublicoDTO.desde(usuarioRepository.save(nuevo));
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}