package ar.edu.logistica.msclientes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO para respuestas de consulta de Cliente.
 * Representa los datos completos de un cliente que se envían al cliente HTTP.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteDTO {

    private UUID idCliente;
    private String nombre;
    private String documento;
    private String telefono;
    private String email;
}
