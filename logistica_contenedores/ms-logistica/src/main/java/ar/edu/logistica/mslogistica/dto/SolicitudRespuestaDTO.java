package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class SolicitudRespuestaDTO {

    private UUID idSolicitud;
    private String numero;

    private UUID idCliente;
    private String idContenedor;

    private UUID idOrigen;
    private UUID idDestino;

    private Integer idEstado;
    private String estadoNombre;

    private BigDecimal costoEstimadoPesos;
    private BigDecimal tiempoEstimadoH;
    private BigDecimal costoRealPesos;
    private BigDecimal tiempoRealH;

    private LocalDateTime fechaInicioEstimada;
    private LocalDateTime fechaFinEstimada;
    private LocalDateTime fechaInicioReal;
    private LocalDateTime fechaFinReal;

    private LocalDateTime fechaCreacion;
}
