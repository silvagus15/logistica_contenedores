package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "Deposito")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deposito {

    @Id
    @Column(name = "id_deposito", nullable = false)
    private UUID idDeposito;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "id_ubicacion", nullable = false)
    private UUID idUbicacion;

    @Column(name = "costo_estadia_diario_pesos", precision = 12, scale = 2)
    private BigDecimal costoEstadiaDiarioPesos;
}
