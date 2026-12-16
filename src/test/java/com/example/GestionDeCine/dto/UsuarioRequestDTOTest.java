package com.example.GestionDeCine.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/** Validaciones del mail al registrarse (Bean Validation, sin levantar Spring). */
class UsuarioRequestDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void crearValidador() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void cerrar() {
        factory.close();
    }

    private boolean mailValido(String mail) {
        UsuarioRequestDTO dto = new UsuarioRequestDTO("Ana Gomez", 30111222, LocalDate.of(1995, 5, 10), mail, "1234");
        return validator.validateProperty(dto, "mail").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = { "ana@gmail.com", "ana.gomez@uade.edu.ar", "ANA_99@hotmail.com" })
    void mailConFormatoCorrecto_esValido(String mail) {
        assertTrue(mailValido(mail));
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "ana", "ana@", "@gmail.com", "ana@gmail", "ana@gmail.c", "ana gomez@gmail.com",
            "ana@@gmail.com", "ana@gmail.123" })
    void mailConFormatoIncorrecto_esInvalido(String mail) {
        assertFalse(mailValido(mail));
    }
}
