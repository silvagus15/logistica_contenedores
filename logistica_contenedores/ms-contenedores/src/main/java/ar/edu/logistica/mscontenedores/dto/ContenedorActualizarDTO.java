package ar.edu.logistica.mscontenedores.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO para la actualización de un Contenedor existente.
 * Contiene todos los campos modificables (sin ID del contenedor).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenedorActualizarDTO {

    @NotNull(message = "El cliente es obligatorio")
    private UUID idCliente;

    @NotNull(message = "El peso es obligatorio")
    @Positive(message = "El peso debe ser mayor a 0")
    private Double pesoKg;

    @NotNull(message = "El alto es obligatorio")
    @Positive(message = "El alto debe ser mayor a 0")
    private Double altoM;

    @NotNull(message = "El ancho es obligatorio")
    @Positive(message = "El ancho debe ser mayor a 0")
    private Double anchoM;

    @NotNull(message = "El largo es obligatorio")
    @Positive(message = "El largo debe ser mayor a 0")
    private Double largoM;

    @NotNull(message = "El volumen es obligatorio")
    @Positive(message = "El volumen debe ser mayor a 0")
    private Double volumenM3;

    @NotNull(message = "El estado es obligatorio")
    private Integer idEstado;
}
