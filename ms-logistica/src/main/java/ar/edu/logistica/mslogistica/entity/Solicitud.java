package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "Solicitud")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solicitud {

    @Id
    @Column(name = "id_solicitud", nullable = false)
    private UUID idSolicitud;

    @Column(name = "numero", nullable = false, length = 50)
    private String numero;

    @Column(name = "id_cliente", nullable = false)
    private UUID idCliente;

    @Column(name = "id_contenedor", nullable = false, length = 50)
    private String idContenedor;

    @Column(name = "id_origen", nullable = false)
    private UUID idOrigen;

    @Column(name = "id_destino", nullable = false)
    private UUID idDestino;

    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;

    @Column(name = "costo_estimado_pesos", precision = 14, scale = 2)
    private BigDecimal costoEstimadoPesos;

    @Column(name = "tiempo_estimado_h", precision = 10, scale = 2)
    private BigDecimal tiempoEstimadoH;

    @Column(name = "costo_real_pesos", precision = 14, scale = 2)
    private BigDecimal costoRealPesos;

    @Column(name = "tiempo_real_h", precision = 10, scale = 2)
    private BigDecimal tiempoRealH;

    @Column(name = "fecha_inicio_estimada")
    private LocalDateTime fechaInicioEstimada;

    @Column(name = "fecha_fin_estimada")
    private LocalDateTime fechaFinEstimada;

    @Column(name = "fecha_inicio_real")
    private LocalDateTime fechaInicioReal;

    @Column(name = "fecha_fin_real")
    private LocalDateTime fechaFinReal;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;
}
