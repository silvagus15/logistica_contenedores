package ar.edu.logistica.msclientes.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "cliente")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 150)
    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @NotBlank(message = "El documento es obligatorio")
    @Size(max = 50)
    @Column(name = "documento", nullable = false, unique = true, length = 50)
    private String documento;

    @Size(max = 50)
    @Column(name = "telefono", length = 50)
    private String telefono;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Debe ser un correo electrónico válido")
    @Size(max = 150)
    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @PrePersist
    public void generarId() {
        if (this.idCliente == null) {
            this.idCliente = UUID.randomUUID();
        }
    }
}
