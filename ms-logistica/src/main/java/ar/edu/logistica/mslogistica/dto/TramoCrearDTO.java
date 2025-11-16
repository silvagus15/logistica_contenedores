package ar.edu.logistica.mslogistica.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TramoCrearDTO {

    private Integer orden;

    private UUID idOrigen;
    private UUID idDestino;
    private UUID idDeposito; // puede ser null

    private String tipo; // ej: "ORIGEN_DEPOSITO", "DEPOSITO_DESTINO"

    private BigDecimal distanciaEstimadaKm;
    private BigDecimal costoEstimadoPesos;

    private LocalDateTime fechaHoraInicioEstimada;
    private LocalDateTime fechaHoraFinEstimada;
}
