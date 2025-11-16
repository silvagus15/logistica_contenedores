package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class SolicitudCrearDTO {

    private UUID idCliente;
    private String idContenedor;

    private UUID idOrigen;
    private UUID idDestino;
}
