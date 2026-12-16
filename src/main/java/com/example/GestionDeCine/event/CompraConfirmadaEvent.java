package com.example.GestionDeCine.event;

import com.example.GestionDeCine.dto.TicketCompraResponseDTO;

/**
 * Se publica cuando una compra queda registrada. MailService lo escucha y le manda
 * el comprobante al mail del usuario.
 */
public record CompraConfirmadaEvent(String mailDestino, String nombreCliente, TicketCompraResponseDTO compra) {
}
