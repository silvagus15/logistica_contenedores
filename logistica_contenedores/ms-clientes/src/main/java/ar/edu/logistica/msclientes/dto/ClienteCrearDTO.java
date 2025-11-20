package ar.edu.logistica.msclientes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para la creación de un nuevo Cliente.
 * Contiene solo los campos necesarios para crear un cliente (sin ID).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteCrearDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150, message = "El nombre no puede exceder 150 caracteres")
    private String nombre;

    @NotBlank(message = "El documento es obligatorio")
    @Size(max = 50, message = "El documento no puede exceder 50 caracteres")
    private String documento;

    @Size(max = 50, message = "El teléfono no puede exceder 50 caracteres")
    private String telefono;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Debe ser un correo electrónico válido")
    @Size(max = 150, message = "El email no puede exceder 150 caracteres")
    private String email;
}
