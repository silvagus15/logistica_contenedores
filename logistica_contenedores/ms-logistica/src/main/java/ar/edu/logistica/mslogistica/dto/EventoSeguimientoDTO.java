package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class EventoSeguimientoDTO {

    private UUID idEvento;
    private Integer idEstado;
    private String estadoNombre;
    private LocalDateTime fechaHora;
    private UUID idUbicacion;
    private String observaciones;
}
