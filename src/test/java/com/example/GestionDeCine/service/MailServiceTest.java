package com.example.GestionDeCine.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.GestionDeCine.dto.EntradaResponseDTO;
import com.example.GestionDeCine.dto.TicketCompraResponseDTO;
import com.example.GestionDeCine.event.CompraConfirmadaEvent;
import com.example.GestionDeCine.model.EstadoCompra;
import com.example.GestionDeCine.model.EstadoEntrada;

/** Tests del mail con el comprobante (sin servidor SMTP real: JavaMailSender es un mock). */
class MailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    private final CompraConfirmadaEvent evento = new CompraConfirmadaEvent("ana@gmail.com", "Ana Gomez",
            new TicketCompraResponseDTO(7, LocalDateTime.of(2026, 12, 14, 15, 30), EstadoCompra.CONFIRMADA,
                    new BigDecimal("9000.00"), 1, 10, "Interstellar", "Sala 1", LocalDate.of(2026, 12, 20),
                    LocalTime.of(18, 0),
                    List.of(new EntradaResponseDTO(1, 100, "A", 1, new BigDecimal("4500.00"), EstadoEntrada.OCUPADA),
                            new EntradaResponseDTO(2, 101, "A", 2, new BigDecimal("4500.00"), EstadoEntrada.OCUPADA))));

    @Test
    void enviarComprobante_loMandaAlMailDelUsuarioConLosDatosDeLaCompra() {
        new MailService(mailSender, "cine@gmail.com", "Cine Prueba").enviarComprobante(evento);

        ArgumentCaptor<SimpleMailMessage> mail = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(mail.capture());
        assertEquals("ana@gmail.com", mail.getValue().getTo()[0]);
        assertEquals("Cine Prueba <cine@gmail.com>", mail.getValue().getFrom());
        assertTrue(mail.getValue().getSubject().startsWith("Cine Prueba"));
        assertTrue(mail.getValue().getSubject().contains("7"));
        String texto = mail.getValue().getText();
        assertTrue(texto.contains("Interstellar"));
        assertTrue(texto.contains("20/12/2026 a las 18:00"));
        assertTrue(texto.contains("Fila A, butaca 2"));
        assertTrue(texto.contains("Total: $ 9000.00"));
    }

    @Test
    void enviarComprobante_sinCuentaConfigurada_noIntentaEnviar() {
        new MailService(mailSender, "", "Cine Prueba").enviarComprobante(evento);

        verify(mailSender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void enviarComprobante_siFallaElServidorDeCorreo_noLanzaExcepcion() {
        doThrow(new MailSendException("SMTP caido")).when(mailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> new MailService(mailSender, "cine@gmail.com", "Cine Prueba").enviarComprobante(evento));
    }
}
