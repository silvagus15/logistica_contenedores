package ar.edu.logistica.mscamiones.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "camion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Camion {

    @Id
    @Column(name = "id_camion", nullable = false)
    private UUID idCamion;

    @NotBlank
    @Size(max = 20)
    @Column(name = "dominio", nullable = false, unique = true, length = 20)
    private String dominio;

    @NotBlank
    @Size(max = 150)
    @Column(name = "nombre_transportista", nullable = false, length = 150)
    private String nombreTransportista;

    @Size(max = 50)
    @Column(name = "telefono_transportista", length = 50)
    private String telefonoTransportista;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "capacidad_peso_kg", nullable = false, precision = 12, scale = 3)
    private BigDecimal capacidadPesoKg;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "capacidad_volumen_m3", nullable = false, precision = 12, scale = 3)
    private BigDecimal capacidadVolumenM3;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "consumo_litros_km", nullable = false, precision = 10, scale = 3)
    private BigDecimal consumoLitrosKm;

    @NotNull
    @DecimalMin("0.0")
    @Column(name = "costo_traslado_km", nullable = false, precision = 14, scale = 2)
    private BigDecimal costoTrasladoKm;

    @NotNull
    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;

    // Generar UUID automáticamente
    @PrePersist
    public void generarId() {
        if (this.idCamion == null) {
            this.idCamion = UUID.randomUUID();
        }
    }
}
