package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "Parametro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Parametro {

    @Id
    @Column(name = "id_parametro", nullable = false)
    private Integer idParametro;

    @Column(name = "clave", nullable = false, length = 100)
    private String clave;

    @Column(name = "valor", nullable = false, length = 100)
    private String valor;

    @Column(name = "descripcion", length = 255)
    private String descripcion;
}