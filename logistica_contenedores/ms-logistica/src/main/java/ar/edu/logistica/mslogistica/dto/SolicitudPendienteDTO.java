package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class SolicitudPendienteDTO {

    private UUID idSolicitud;
    private String numero;
    private String idContenedor;

    private Integer idEstado;
    private String estadoNombre;

    // Datos de “ubicación actual” inferidos por eventos / tramos
    private UUID idUbicacionActual;
    private String descripcionUbicacion; // depósito, “en tránsito”, “entregado”, etc.
}
