package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.AsignacionAutomaticaResultadoDTO;
import ar.edu.logistica.mslogistica.dto.CamionDisponibleDTO;
import ar.edu.logistica.mslogistica.dto.DistanciaDTO;
import ar.edu.logistica.mslogistica.entity.Tramo;
import ar.edu.logistica.mslogistica.entity.Ubicacion;
import ar.edu.logistica.mslogistica.repository.TramoRepository;
import ar.edu.logistica.mslogistica.repository.UbicacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio que implementa lógica de asignación inteligente de camiones a tramos.
 * Utiliza Google Maps Distance Matrix API (vía GeoService) para calcular distancias reales
 * y asigna el camión más cercano que cumpla con los requisitos.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AsignacionCamionService {

    private final TramoRepository tramoRepository;
    private final UbicacionRepository ubicacionRepository;
    private final GeoService geoService;
    private final RestClient restClient;

    @Value("${microservices.ms-camiones.url:http://ms-camiones:8083}")
    private String msCamionesUrl;

    /**
     * Asigna automáticamente el camión más cercano disponible a un tramo.
     * 
     * @param idTramo UUID del tramo a asignar
     * @param criterio "CERCANIA" (defecto), "COSTO", "CAPACIDAD"
     * @return Resultado con el camión asignado y detalles del cálculo
     */
    @Transactional
    public AsignacionAutomaticaResultadoDTO asignarAutomaticamente(UUID idTramo, String criterio) {
        log.info("Iniciando asignación automática de camión para tramo: {}, criterio: {}", idTramo, criterio);

        // 1. Obtener tramo
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new NoSuchElementException("Tramo no encontrado: " + idTramo));

        if (tramo.getIdCamion() != null) {
            log.warn("El tramo {} ya tiene camión asignado: {}", idTramo, tramo.getIdCamion());
        }

        // 2. Obtener ubicación origen del tramo
        Ubicacion origen = ubicacionRepository.findById(tramo.getIdOrigen())
                .orElseThrow(() -> new NoSuchElementException("Ubicación origen no encontrada: " + tramo.getIdOrigen()));

        // 3. Obtener camiones disponibles desde ms-camiones
        List<Map<String, Object>> camionesDisponibles = obtenerCamionesDisponibles();
        
        if (camionesDisponibles.isEmpty()) {
            return AsignacionAutomaticaResultadoDTO.builder()
                    .idTramo(idTramo)
                    .exitoso(false)
                    .mensaje("No hay camiones disponibles")
                    .cantidadCamionesEvaluados(0)
                    .build();
        }

        // 4. Calcular distancia de cada camión al origen
        List<CamionDisponibleDTO> camionesEvaluados = evaluarCamiones(camionesDisponibles, origen);

        if (camionesEvaluados.isEmpty()) {
            return AsignacionAutomaticaResultadoDTO.builder()
                    .idTramo(idTramo)
                    .exitoso(false)
                    .mensaje("No se pudieron evaluar las distancias de los camiones")
                    .cantidadCamionesEvaluados(camionesDisponibles.size())
                    .build();
        }

        // 5. Seleccionar mejor camión según criterio
        CamionDisponibleDTO mejorCamion = seleccionarMejorCamion(camionesEvaluados, criterio);

        // 6. Asignar camión al tramo
        tramo.setIdCamion(mejorCamion.getIdCamion());
        
        // Actualizar distancia estimada si no existe
        if (tramo.getDistanciaEstimadaKm() == null && mejorCamion.getDistanciaAlOrigenKm() != null) {
            tramo.setDistanciaEstimadaKm(mejorCamion.getDistanciaAlOrigenKm());
        }
        
        // Actualizar costo estimado si no existe
        if (tramo.getCostoEstimadoPesos() == null && mejorCamion.getCostoEstimadoTraslado() != null) {
            tramo.setCostoEstimadoPesos(mejorCamion.getCostoEstimadoTraslado());
        }

        tramoRepository.save(tramo);

        log.info("Camión {} asignado exitosamente al tramo {}", mejorCamion.getDominio(), idTramo);

        return AsignacionAutomaticaResultadoDTO.builder()
                .idTramo(idTramo)
                .idCamionAsignado(mejorCamion.getIdCamion())
                .dominioAsignado(mejorCamion.getDominio())
                .nombreTransportista(mejorCamion.getNombreTransportista())
                .distanciaKm(mejorCamion.getDistanciaAlOrigenKm())
                .duracionMinutos(mejorCamion.getDuracionEstimadaMinutos())
                .costoEstimado(mejorCamion.getCostoEstimadoTraslado())
                .criterioAsignacion(criterio != null ? criterio : "CERCANIA")
                .cantidadCamionesEvaluados(camionesEvaluados.size())
                .camionesEvaluados(camionesEvaluados)
                .exitoso(true)
                .mensaje("Camión asignado exitosamente")
                .build();
    }

    /**
     * Obtiene camiones disponibles desde ms-camiones (estado = 1 = DISPONIBLE)
     */
    private List<Map<String, Object>> obtenerCamionesDisponibles() {
        try {
            // Llamar al endpoint GET /camiones/estado/1
            List<Map<String, Object>> camiones = restClient.get()
                    .uri(msCamionesUrl + "/camiones/estado/1")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            log.info("Obtenidos {} camiones disponibles desde ms-camiones", camiones != null ? camiones.size() : 0);
            return camiones != null ? camiones : Collections.emptyList();

        } catch (Exception e) {
            log.error("Error al obtener camiones desde ms-camiones: {}", e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /**
     * Evalúa cada camión calculando su distancia al origen usando GeoService
     */
    private List<CamionDisponibleDTO> evaluarCamiones(List<Map<String, Object>> camiones, Ubicacion origen) {
        List<CamionDisponibleDTO> evaluados = new ArrayList<>();

        for (Map<String, Object> camion : camiones) {
            try {
                UUID idCamion = UUID.fromString(camion.get("idCamion").toString());
                String dominio = camion.get("dominio").toString();
                
                // Por ahora asumimos ubicación del camión = Buenos Aires (hardcoded)
                // En producción, deberías tener una tabla "ubicacion_actual_camion"
                BigDecimal latCamion = new BigDecimal("-34.603722"); // Obelisco Buenos Aires
                BigDecimal lonCamion = new BigDecimal("-58.381592");

                // Calcular distancia usando GeoService (Google Maps o mock)
                DistanciaDTO distancia = geoService.calcularDistancia(
                        latCamion, lonCamion,
                        origen.getLatitud(), origen.getLongitud()
                );

                if (!distancia.isExitoso()) {
                    log.warn("No se pudo calcular distancia para camión {}: {}", dominio, distancia.getMensajeError());
                    continue;
                }

                BigDecimal costoTrasladoKm = new BigDecimal(camion.get("costoTrasladoKm").toString());
                BigDecimal costoEstimado = distancia.getDistanciaKm()
                        .multiply(costoTrasladoKm)
                        .setScale(2, RoundingMode.HALF_UP);

                CamionDisponibleDTO dto = CamionDisponibleDTO.builder()
                        .idCamion(idCamion)
                        .dominio(dominio)
                        .nombreTransportista(camion.get("nombreTransportista").toString())
                        .capacidadPesoKg(new BigDecimal(camion.get("capacidadPesoKg").toString()))
                        .capacidadVolumenM3(new BigDecimal(camion.get("capacidadVolumenM3").toString()))
                        .costoTrasladoKm(costoTrasladoKm)
                        .distanciaAlOrigenKm(distancia.getDistanciaKm())
                        .duracionEstimadaMinutos(distancia.getDuracionMinutos())
                        .costoEstimadoTraslado(costoEstimado)
                        .estadoCalculo(distancia.getEstado())
                        .build();

                evaluados.add(dto);

            } catch (Exception e) {
                log.error("Error al evaluar camión {}: {}", camion.get("dominio"), e.getMessage());
            }
        }

        return evaluados;
    }

    /**
     * Selecciona el mejor camión según el criterio especificado
     */
    private CamionDisponibleDTO seleccionarMejorCamion(List<CamionDisponibleDTO> camiones, String criterio) {
        if (camiones.isEmpty()) {
            throw new IllegalStateException("No hay camiones para seleccionar");
        }

        return switch (criterio != null ? criterio.toUpperCase() : "CERCANIA") {
            case "COSTO" -> camiones.stream()
                    .min(Comparator.comparing(CamionDisponibleDTO::getCostoEstimadoTraslado))
                    .orElseThrow();
                    
            case "CAPACIDAD" -> camiones.stream()
                    .max(Comparator.comparing(CamionDisponibleDTO::getCapacidadPesoKg))
                    .orElseThrow();
                    
            default -> // CERCANIA (default)
                    camiones.stream()
                            .min(Comparator.comparing(CamionDisponibleDTO::getDistanciaAlOrigenKm))
                            .orElseThrow();
        };
    }
}
