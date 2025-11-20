package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class RutaRespuestaDTO {

    private UUID idRuta;
    private UUID idSolicitud;

    private Integer cantidadTramos;
    private Integer cantidadDepositos;

    private List<TramoRespuestaDTO> tramos;
}
