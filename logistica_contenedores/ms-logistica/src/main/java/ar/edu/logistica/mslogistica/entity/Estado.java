package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "Estado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Estado {

    @Id
    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "ambito", nullable = false, length = 150)
    private String ambito;
}
