package ar.edu.logistica.mslogistica.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "Tramo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tramo {

    @Id
    @Column(name = "id_tramo", nullable = false)
    private UUID idTramo;

    @Column(name = "id_ruta", nullable = false)
    private UUID idRuta;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "id_origen", nullable = false)
    private UUID idOrigen;

    @Column(name = "id_destino", nullable = false)
    private UUID idDestino;

    @Column(name = "id_deposito")
    private UUID idDeposito;

    @Column(name = "id_camion")
    private UUID idCamion;

    @Column(name = "id_estado", nullable = false)
    private Integer idEstado;

    @Column(name = "tipo", length = 30)
    private String tipo;

    @Column(name = "distancia_estimada_km", precision = 10, scale = 3)
    private BigDecimal distanciaEstimadaKm;

    @Column(name = "costo_estimado_pesos", precision = 14, scale = 2)
    private BigDecimal costoEstimadoPesos;

    @Column(name = "costo_real_pesos", precision = 14, scale = 2)
    private BigDecimal costoRealPesos;

    @Column(name = "fecha_hora_inicio_estimada")
    private LocalDateTime fechaHoraInicioEstimada;

    @Column(name = "fecha_hora_fin_estimada")
    private LocalDateTime fechaHoraFinEstimada;

    @Column(name = "fecha_hora_inicio_real")
    private LocalDateTime fechaHoraInicioReal;

    @Column(name = "fecha_hora_fin_real")
    private LocalDateTime fechaHoraFinReal;
}
