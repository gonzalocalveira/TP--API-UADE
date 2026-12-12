package com.example.GestionDeCine.service.interfaces;

import java.util.List;

import com.example.GestionDeCine.dto.MembresiaRequestDTO;
import com.example.GestionDeCine.dto.MembresiaResponseDTO;

/** Contrato de la logica de negocio de membresias (programa de socios). */
public interface IMembresiaService {

    List<MembresiaResponseDTO> obtenerMembresias();

    MembresiaResponseDTO obtenerMembresiaPorId(Integer id);

    /** Da de alta la membresia y marca al usuario como socio. Falla con 409 si no es CLIENTE o si ya tiene una. */
    MembresiaResponseDTO crearMembresia(MembresiaRequestDTO dto);

    /** Cambia tipo y puntos. Falla con 409 si se intenta pasar la membresia a otro usuario. */
    MembresiaResponseDTO modificarMembresia(Integer id, MembresiaRequestDTO dto);

    /** Elimina la membresia y el usuario deja de ser socio. */
    void eliminarMembresia(Integer id);
}
