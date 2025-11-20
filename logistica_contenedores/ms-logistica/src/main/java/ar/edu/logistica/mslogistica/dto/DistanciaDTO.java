package ar.edu.logistica.mslogistica.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para la respuesta de Google Maps Distance Matrix API.
 * Contiene la distancia en kilómetros y la duración en horas entre dos ubicaciones.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Información de distancia y duración entre dos ubicaciones")
public class DistanciaDTO {

    @Schema(description = "Dirección de origen", example = "Av. Corrientes 1234, Buenos Aires, Argentina")
    @JsonProperty("origen")
    private String origen;
    
    @Schema(description = "Dirección de destino", example = "Av. 9 de Julio 5678, Buenos Aires, Argentina")
    @JsonProperty("destino")
    private String destino;

    @Schema(description = "Distancia en kilómetros entre origen y destino", example = "5.2")
    @JsonProperty("distanciaKm")
    private BigDecimal distanciaKm;

    @Schema(description = "Distancia en formato legible", example = "5.2 km")
    @JsonProperty("distanciaTexto")
    private String distanciaTexto;

    @Schema(description = "Duración estimada del viaje en horas", example = "0.25")
    @JsonProperty("duracionHoras")
    private BigDecimal duracionHoras;
    
    @Schema(description = "Duración en minutos", example = "15")
    @JsonProperty("duracionMinutos")
    private Integer duracionMinutos;
    
    @Schema(description = "Duración en formato legible", example = "15 mins")
    @JsonProperty("duracionTexto")
    private String duracionTexto;

    @Schema(description = "Indica si la consulta fue exitosa", example = "true")
    @JsonProperty("exitoso")
    private boolean exitoso;

    @Schema(description = "Mensaje de error en caso de fallo", example = "API key inválida")
    @JsonProperty("mensajeError")
    private String mensajeError;
    
    @Schema(description = "Estado de la respuesta de Google Maps", example = "OK", allowableValues = {"OK", "ZERO_RESULTS", "NOT_FOUND", "INVALID_REQUEST", "REQUEST_DENIED"})
    @JsonProperty("estado")
    private String estado;
}
