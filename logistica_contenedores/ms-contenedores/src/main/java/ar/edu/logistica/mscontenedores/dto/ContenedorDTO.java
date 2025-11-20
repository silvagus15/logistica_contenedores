package ar.edu.logistica.mscontenedores.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO para respuestas de consulta de Contenedor.
 * Representa los datos completos de un contenedor que se envían al cliente.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContenedorDTO {

    private String idContenedor;
    private UUID idCliente;
    private Double pesoKg;
    private Double altoM;
    private Double anchoM;
    private Double largoM;
    private Double volumenM3;
    private Integer idEstado;
}
