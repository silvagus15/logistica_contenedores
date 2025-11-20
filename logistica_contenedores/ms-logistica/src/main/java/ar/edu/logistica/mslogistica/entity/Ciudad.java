package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "Ciudad")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ciudad {

    @Id
    @Column(name = "id_ciudad", nullable = false)
    private UUID idCiudad;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "provincia", nullable = false, length = 120)
    private String provincia;

    @Column(name = "pais", nullable = false, length = 120)
    private String pais;
}
