package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "Ruta")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ruta {

    @Id
    @Column(name = "id_ruta", nullable = false)
    private UUID idRuta;

    @Column(name = "id_solicitud", nullable = false)
    private UUID idSolicitud;

    @Column(name = "cantidad_tramos", nullable = false)
    private Integer cantidadTramos;

    @Column(name = "cantidad_depositos", nullable = false)
    private Integer cantidadDepositos;
}
