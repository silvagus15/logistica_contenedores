package ar.edu.logistica.mscontenedores.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "contenedor")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contenedor {

    @Id
    @Column(name = "id_contenedor", length = 50)
    @NotBlank(message = "El identificador del contenedor es obligatorio")
    private String idContenedor;  

    @NotNull(message = "El cliente es obligatorio")
    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @Positive(message = "El peso debe ser mayor a 0")
    @Column(name = "peso_kg", nullable = false)
    private Double pesoKg;

    @Positive(message = "El alto debe ser mayor a 0")
    @Column(name = "alto_m", nullable = false)
    private Double altoM;

    @Positive(message = "El ancho debe ser mayor a 0")
    @Column(name = "ancho_m", nullable = false)
    private Double anchoM;

    @Positive(message = "El largo debe ser mayor a 0")
    @Column(name = "largo_m", nullable = false)
    private Double largoM;

    @Positive(message = "El volumen debe ser mayor a 0")
    @Column(name = "volumen_m3", nullable = false)
    private Double volumenM3;

    @NotNull(message = "El estado es obligatorio")
    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;
}
