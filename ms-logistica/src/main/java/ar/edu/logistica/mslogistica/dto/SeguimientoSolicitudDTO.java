package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class SeguimientoSolicitudDTO {

    private UUID idSolicitud;
    private String numero;
    private String idContenedor;

    private Integer idEstadoActual;
    private String estadoActualNombre;

    private List<EventoSeguimientoDTO> eventos;
}
