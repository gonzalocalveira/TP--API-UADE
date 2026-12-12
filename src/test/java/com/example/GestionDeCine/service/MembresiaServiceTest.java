package com.example.GestionDeCine.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.GestionDeCine.dto.MembresiaRequestDTO;
import com.example.GestionDeCine.exception.BusinessException;
import com.example.GestionDeCine.model.Membresia;
import com.example.GestionDeCine.model.Rol;
import com.example.GestionDeCine.model.TipoMembresia;
import com.example.GestionDeCine.model.Usuario;
import com.example.GestionDeCine.repository.MembresiaRepository;
import com.example.GestionDeCine.repository.UsuarioRepository;

/** Tests unitarios de las reglas de membresias. */
@ExtendWith(MockitoExtension.class)
class MembresiaServiceTest {

    @Mock private MembresiaRepository membresiaRepository;
    @Mock private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MembresiaService membresiaService;

    @Test
    void crear_paraUnCliente_loMarcaComoSocio() {
        Usuario cliente = usuario(2, Rol.CLIENTE);
        when(usuarioRepository.findById(2)).thenReturn(Optional.of(cliente));
        when(membresiaRepository.existsByUsuarioId(2)).thenReturn(false);
        when(membresiaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        membresiaService.crearMembresia(new MembresiaRequestDTO(2, 0, TipoMembresia.CLASSIC));

        assertTrue(cliente.isSocio());
    }

    @Test
    void crear_paraUnAdministrador_lanzaBusinessException() {
        when(usuarioRepository.findById(3)).thenReturn(Optional.of(usuario(3, Rol.ADMINISTRADOR)));

        assertThrows(BusinessException.class,
                () -> membresiaService.crearMembresia(new MembresiaRequestDTO(3, 0, TipoMembresia.CLASSIC)));
        verify(membresiaRepository, never()).save(any());
    }

    @Test
    void modificar_cambiandoElUsuario_lanzaBusinessException() {
        Membresia membresia = new Membresia();
        membresia.setUsuario(usuario(1, Rol.CLIENTE));
        when(membresiaRepository.findById(1)).thenReturn(Optional.of(membresia));

        assertThrows(BusinessException.class,
                () -> membresiaService.modificarMembresia(1, new MembresiaRequestDTO(2, 0, TipoMembresia.GOLD)));
    }

    private static Usuario usuario(Integer id, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setRol(rol);
        return u;
    }
}
