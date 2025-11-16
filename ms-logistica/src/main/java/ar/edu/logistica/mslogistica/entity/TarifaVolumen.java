package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Entity
@Table(name = "TarifaVolumen")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarifaVolumen {

    @Id
    @Column(name = "id_tarifa", nullable = false)
    private Integer idTarifa;

    @Column(name = "volumen_min", nullable = false, precision = 12, scale = 3)
    private BigDecimal volumenMin;

    @Column(name = "volumen_max", nullable = false, precision = 12, scale = 3)
    private BigDecimal volumenMax;

    @Column(name = "costo_base_km", nullable = false, precision = 14, scale = 2)
    private BigDecimal costoBaseKm;
}