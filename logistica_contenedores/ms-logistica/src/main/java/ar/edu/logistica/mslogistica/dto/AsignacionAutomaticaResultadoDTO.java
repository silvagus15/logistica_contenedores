package ar.edu.logistica.mslogistica.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionAutomaticaResultadoDTO {
    private UUID idTramo;
    private UUID idCamionAsignado;
    private String dominioAsignado;
    private String nombreTransportista;
    private BigDecimal distanciaKm;
    private Integer duracionMinutos;
    private BigDecimal costoEstimado;
    private String criterioAsignacion; // "CERCANIA", "COSTO", "CAPACIDAD"
    private Integer cantidadCamionesEvaluados;
    private List<CamionDisponibleDTO> camionesEvaluados;
    private boolean exitoso;
    private String mensaje;
}
