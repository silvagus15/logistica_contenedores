package ar.edu.logistica.mslogistica.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CamionDisponibleDTO {
    private UUID idCamion;
    private String dominio;
    private String nombreTransportista;
    private BigDecimal capacidadPesoKg;
    private BigDecimal capacidadVolumenM3;
    private BigDecimal costoTrasladoKm;
    private BigDecimal distanciaAlOrigenKm;
    private Integer duracionEstimadaMinutos;
    private BigDecimal costoEstimadoTraslado;
    private String estadoCalculo; // OK_REAL, OK_MOCK, ERROR
}
