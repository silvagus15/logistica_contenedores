package ar.edu.logistica.mscamiones.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para la creación de un nuevo Camión.
 * Contiene solo los campos necesarios para crear un camión (sin ID).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CamionCrearDTO {

    @NotBlank(message = "El dominio es obligatorio")
    @Size(max = 20, message = "El dominio no puede exceder 20 caracteres")
    private String dominio;

    @NotBlank(message = "El nombre del transportista es obligatorio")
    @Size(max = 150, message = "El nombre del transportista no puede exceder 150 caracteres")
    private String nombreTransportista;

    @Size(max = 50, message = "El teléfono no puede exceder 50 caracteres")
    private String telefonoTransportista;

    @NotNull(message = "La capacidad de peso es obligatoria")
    @DecimalMin(value = "0.0", message = "La capacidad de peso debe ser mayor o igual a 0")
    private BigDecimal capacidadPesoKg;

    @NotNull(message = "La capacidad de volumen es obligatoria")
    @DecimalMin(value = "0.0", message = "La capacidad de volumen debe ser mayor o igual a 0")
    private BigDecimal capacidadVolumenM3;

    @NotNull(message = "El consumo de combustible es obligatorio")
    @DecimalMin(value = "0.0", message = "El consumo debe ser mayor o igual a 0")
    private BigDecimal consumoLitrosKm;

    @NotNull(message = "El costo de traslado es obligatorio")
    @DecimalMin(value = "0.0", message = "El costo debe ser mayor o igual a 0")
    private BigDecimal costoTrasladoKm;

    @NotNull(message = "El estado es obligatorio")
    private Integer idEstado;
}
