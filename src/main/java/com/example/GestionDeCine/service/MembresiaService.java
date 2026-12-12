package com.example.GestionDeCine.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.GestionDeCine.dto.MembresiaRequestDTO;
import com.example.GestionDeCine.dto.MembresiaResponseDTO;
import com.example.GestionDeCine.exception.BusinessException;
import com.example.GestionDeCine.exception.ResourceNotFoundException;
import com.example.GestionDeCine.mapper.MembresiaMapper;
import com.example.GestionDeCine.model.Membresia;
import com.example.GestionDeCine.model.Rol;
import com.example.GestionDeCine.model.Usuario;
import com.example.GestionDeCine.repository.MembresiaRepository;
import com.example.GestionDeCine.repository.UsuarioRepository;
import com.example.GestionDeCine.service.interfaces.IMembresiaService;

/**
 * Logica de negocio del programa de socios. Antes esta logica estaba en
 * MembresiaController; se movio aca para que el controller solo maneje HTTP.
 */
@Service
public class MembresiaService implements IMembresiaService {

    private final MembresiaRepository membresiaRepository;
    private final UsuarioRepository usuarioRepository;

    public MembresiaService(MembresiaRepository membresiaRepository, UsuarioRepository usuarioRepository) {
        this.membresiaRepository = membresiaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembresiaResponseDTO> obtenerMembresias() {
        return membresiaRepository.findAll().stream().map(MembresiaMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MembresiaResponseDTO obtenerMembresiaPorId(Integer id) {
        return MembresiaMapper.toResponse(buscarMembresia(id));
    }

    /**
     * Modifica dos tablas (membresia y usuarios.is_socio): por eso es una sola transaccion.
     * Solo un CLIENTE puede ser socio (igual que solo un cliente puede comprar y ver su membresia).
     */
    @Override
    @Transactional
    public MembresiaResponseDTO crearMembresia(MembresiaRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el usuario con id " + dto.getUsuarioId()));
        if (usuario.getRol() != Rol.CLIENTE) {
            throw new BusinessException("Solo un usuario con rol CLIENTE puede tener membresia");
        }
        if (membresiaRepository.existsByUsuarioId(usuario.getId())) {
            throw new BusinessException("El usuario " + usuario.getId() + " ya tiene una membresia");
        }

        Membresia membresia = new Membresia();
        membresia.setUsuario(usuario);
        membresia.setPuntos(dto.getPuntos());
        membresia.setTipoMembresia(dto.getTipoMembresia());
        usuario.setSocio(true);
        return MembresiaMapper.toResponse(membresiaRepository.save(membresia));
    }

    /** Cambia el tipo y los puntos. La membresia no se pasa a otro usuario. */
    @Override
    @Transactional
    public MembresiaResponseDTO modificarMembresia(Integer id, MembresiaRequestDTO dto) {
        Membresia membresia = buscarMembresia(id);
        if (!Objects.equals(membresia.getUsuario().getId(), dto.getUsuarioId())) {
            throw new BusinessException("No se puede cambiar el usuario de una membresia");
        }
        membresia.setPuntos(dto.getPuntos());
        membresia.setTipoMembresia(dto.getTipoMembresia());
        return MembresiaMapper.toResponse(membresiaRepository.save(membresia));
    }

    @Override
    @Transactional
    public void eliminarMembresia(Integer id) {
        Membresia membresia = buscarMembresia(id);
        membresia.getUsuario().setSocio(false);
        membresiaRepository.delete(membresia);
    }

    private Membresia buscarMembresia(Integer id) {
        return membresiaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la membresia con id " + id));
    }
}
