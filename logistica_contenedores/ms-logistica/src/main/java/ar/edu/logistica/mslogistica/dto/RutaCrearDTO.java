package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class RutaCrearDTO {

    private UUID idSolicitud;
    private List<TramoCrearDTO> tramos;
}
