package com.example.GestionDeCine.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.GestionDeCine.dto.PeliculaRequestDTO;
import com.example.GestionDeCine.exception.BusinessException;
import com.example.GestionDeCine.model.Pelicula;
import com.example.GestionDeCine.repository.FuncionRepository;
import com.example.GestionDeCine.repository.PeliculaRepository;

/** Tests unitarios de las reglas de peliculas. */
@ExtendWith(MockitoExtension.class)
class PeliculaServiceTest {

    @Mock private PeliculaRepository peliculaRepository;
    @Mock private FuncionRepository funcionRepository;

    @InjectMocks
    private PeliculaService peliculaService;

    @Test
    void modificar_duracionDeUnaPeliculaConFunciones_lanzaBusinessException() {
        Pelicula pelicula = new Pelicula();
        pelicula.setId(1);
        pelicula.setDuracion(169);
        when(peliculaRepository.findById(1)).thenReturn(Optional.of(pelicula));
        when(funcionRepository.existsByPeliculaId(1)).thenReturn(true);

        PeliculaRequestDTO dto = new PeliculaRequestDTO("Interstellar", "Christopher Nolan", 180,
                LocalDate.of(2014, 11, 6), "Ingles", "Ciencia ficcion", "+13", "Sinopsis");

        assertThrows(BusinessException.class, () -> peliculaService.modificarPelicula(1, dto));
    }

    @Test
    void eliminar_peliculaConFunciones_lanzaBusinessException() {
        when(peliculaRepository.findById(1)).thenReturn(Optional.of(new Pelicula()));
        when(funcionRepository.existsByPeliculaId(1)).thenReturn(true);

        assertThrows(BusinessException.class, () -> peliculaService.eliminarPelicula(1));
    }
}
