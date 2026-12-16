package com.example.GestionDeCine.service;

import java.io.UnsupportedEncodingException;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.example.GestionDeCine.dto.EntradaResponseDTO;
import com.example.GestionDeCine.dto.TicketCompraResponseDTO;
import com.example.GestionDeCine.event.CompraConfirmadaEvent;

import jakarta.mail.internet.InternetAddress;

/**
 * Manda el comprobante de compra por mail (texto plano, via SMTP).
 * - Destinatario: el mail del usuario que compro (Usuario.mail), distinto en cada compra.
 * - Remitente: la cuenta del cine configurada en spring.mail.username (MAIL_USERNAME),
 *   mostrada con el nombre del cine (cine.nombre / CINE_NOMBRE): "Nombre del cine <cuenta>".
 * - Se ejecuta DESPUES del COMMIT de la compra (AFTER_COMMIT): si la compra hace
 *   rollback, no sale ningun mail.
 * - Es @Async: la respuesta de la compra no espera al servidor de correo.
 * - Si el envio falla, la compra sigue siendo valida: el error solo se loguea.
 * - Si no hay cuenta de correo configurada (MAIL_USERNAME vacio), el mail se
 *   escribe en la consola en lugar de enviarse.
 */
@Service
public class MailService {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final String remitente;
    private final String nombreCine;

    public MailService(JavaMailSender mailSender, @Value("${spring.mail.username:}") String remitente,
            @Value("${cine.nombre:GestionDeCine}") String nombreCine) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.nombreCine = nombreCine;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void enviarComprobante(CompraConfirmadaEvent evento) {
        SimpleMailMessage mail = armarComprobante(evento);
        if (remitente == null || remitente.isBlank()) {
            log.info("MAIL_USERNAME vacio: el comprobante no se envia. Mail que se hubiera mandado a {}:\n{}",
                    evento.mailDestino(), mail.getText());
            return;
        }
        try {
            mailSender.send(mail);
            log.info("Comprobante de la compra {} enviado a {}", evento.compra().getId(), evento.mailDestino());
        } catch (MailException e) {
            log.error("No se pudo enviar el comprobante de la compra {} a {}", evento.compra().getId(),
                    evento.mailDestino(), e);
        }
    }

    SimpleMailMessage armarComprobante(CompraConfirmadaEvent evento) {
        TicketCompraResponseDTO c = evento.compra();
        StringBuilder texto = new StringBuilder();
        texto.append("Hola ").append(evento.nombreCliente()).append(",\n\n");
        texto.append("Tu compra fue confirmada. Este es tu comprobante.\n\n");
        texto.append("Compra N.: ").append(c.getId()).append('\n');
        texto.append("Fecha de compra: ").append(FECHA_HORA.format(c.getFechaCompra())).append('\n');
        texto.append("Pelicula: ").append(c.getPeliculaNombre()).append('\n');
        texto.append("Funcion: ").append(FECHA.format(c.getFechaFuncion())).append(" a las ")
                .append(HORA.format(c.getHoraFuncion())).append(" hs, ").append(c.getSalaNombre()).append('\n');
        texto.append("\nButacas:\n");
        for (EntradaResponseDTO e : c.getEntradas()) {
            texto.append("- Fila ").append(e.getFilaAsiento()).append(", butaca ").append(e.getNumeroAsiento())
                    .append(" ($ ").append(e.getPrecioUnitario()).append(")\n");
        }
        texto.append("\nTotal: $ ").append(c.getTotal()).append("\n\n");
        texto.append("Presenta este mail o el numero de compra en el ingreso a la sala.\n\n");
        texto.append(nombreCine).append('\n');

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(remitenteConNombre());
        mail.setTo(evento.mailDestino());
        mail.setSubject(nombreCine + " - Comprobante de tu compra N. " + c.getId() + " - " + c.getPeliculaNombre());
        mail.setText(texto.toString());
        return mail;
    }

    /** "Nombre del cine <cuenta>": el destinatario ve el nombre del cine en lugar de la direccion. */
    private String remitenteConNombre() {
        if (remitente == null || remitente.isBlank()) {
            return remitente;
        }
        try {
            // InternetAddress codifica el nombre si tiene acentos o enies.
            return new InternetAddress(remitente, nombreCine, "UTF-8").toString();
        } catch (UnsupportedEncodingException e) {
            return remitente;
        }
    }
}
