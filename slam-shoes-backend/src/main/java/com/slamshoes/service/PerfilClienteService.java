package com.slamshoes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.slamshoes.dto.PerfilClienteDTO;
import com.slamshoes.exception.RecursoNoEncontradoException;
import com.slamshoes.model.PerfilCliente;
import com.slamshoes.model.enums.MetodoPago;
import com.slamshoes.repository.PerfilClienteRepository;
import com.slamshoes.repository.UsuarioRepository;

// REFACTOR: Move Method (y Hide Delegate)
// RAZÓN: Antes PerfilClienteController tenía los repositorios, el Set METODOS_PAGO, la validación del método de pago, el
// armado del perfil vacío y el guardado. Todo eso se movió aquí; el controlador solo traduce HTTP y delega en
// IPerfilClienteService, sin conocer repositorios ni reglas.
// REFACTOR: Replace Error Code with Exception
// RAZÓN: Antes el usuario inexistente era ResponseEntity.notFound() y el método inválido un badRequest armado a mano. Ahora
// se lanzan RecursoNoEncontradoException (404) y ValidacionException (400) y GlobalExceptionHandler las responde.
/**
 * Reglas del perfil de cliente. Implementa {@link IPerfilClienteService}.
 */
@Service
public class PerfilClienteService implements IPerfilClienteService {

    private final PerfilClienteRepository perfilRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * @param perfilRepository  acceso a perfiles_cliente
     * @param usuarioRepository acceso a usuarios (para comprobar que el cliente existe)
     */
    public PerfilClienteService(PerfilClienteRepository perfilRepository, UsuarioRepository usuarioRepository) {
        this.perfilRepository = perfilRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilCliente obtener(Long idUsuario) {
        exigirUsuario(idUsuario);
        return perfilRepository.findByIdUsuario(idUsuario).orElseGet(() -> PerfilCliente.vacioPara(idUsuario));
    }

    @Override
    @Transactional
    public PerfilCliente guardar(Long idUsuario, PerfilClienteDTO datos) {
        exigirUsuario(idUsuario);
        MetodoPago metodo = MetodoPago.desdeTexto(datos.getMetodoPago());

        PerfilCliente perfil = perfilRepository.findByIdUsuario(idUsuario)
                .orElseGet(() -> PerfilCliente.vacioPara(idUsuario));
        perfil.actualizarDatos(datos.getDireccion(), metodo, datos.getTallaPreferida());
        return perfilRepository.save(perfil);
    }

    // REFACTOR: Replace Nested Conditional with Guard Clauses
    // RAZÓN: Antes cada endpoint repetía "if (!existsById) return notFound()" antes del resto; ahora es una guarda única.
    private void exigirUsuario(Long idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new RecursoNoEncontradoException("El usuario " + idUsuario + " no existe");
        }
    }
}