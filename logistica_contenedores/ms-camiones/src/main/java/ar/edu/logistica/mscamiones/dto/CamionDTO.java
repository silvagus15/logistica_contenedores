package ar.edu.logistica.mscamiones.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO para respuestas de consulta de Camión.
 * Representa los datos completos de un camión que se envían al cliente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CamionDTO {

    private UUID idCamion;
    private String dominio;
    private String nombreTransportista;
    private String telefonoTransportista;
    private BigDecimal capacidadPesoKg;
    private BigDecimal capacidadVolumenM3;
    private BigDecimal consumoLitrosKm;
    private BigDecimal costoTrasladoKm;
    private Integer idEstado;
}
