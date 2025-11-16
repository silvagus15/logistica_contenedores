package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TramoRespuestaDTO {

    private UUID idTramo;
    private UUID idRuta;

    private Integer orden;
    private UUID idOrigen;
    private UUID idDestino;
    private UUID idDeposito;
    private UUID idCamion;

    private Integer idEstado;
    private String estadoNombre;

    private String tipo;
    private BigDecimal distanciaEstimadaKm;
    private BigDecimal costoEstimadoPesos;
    private BigDecimal costoRealPesos;

    private LocalDateTime fechaHoraInicioEstimada;
    private LocalDateTime fechaHoraFinEstimada;
    private LocalDateTime fechaHoraInicioReal;
    private LocalDateTime fechaHoraFinReal;
}
