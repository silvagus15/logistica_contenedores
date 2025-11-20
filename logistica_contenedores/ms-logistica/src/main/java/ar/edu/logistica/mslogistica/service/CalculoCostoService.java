package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.DistanciaDTO;
import ar.edu.logistica.mslogistica.entity.Ruta;
import ar.edu.logistica.mslogistica.entity.Solicitud;
import ar.edu.logistica.mslogistica.entity.Tramo;
import ar.edu.logistica.mslogistica.entity.Ubicacion;
import ar.edu.logistica.mslogistica.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para cálculo automático de costos y tiempos estimados en rutas y tramos.
 * Utiliza Google Maps Distance Matrix API para distancias reales.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CalculoCostoService {

    private final GeoService geoService;
    private final UbicacionRepository ubicacionRepository;
    private final TramoRepository tramoRepository;
    private final RutaRepository rutaRepository;
    private final SolicitudRepository solicitudRepository;

    @Value("${negocio.tarifa-base-km:150.0}")
    private BigDecimal tarifaBaseKm;

    @Value("${negocio.factor-peso:1.2}")
    private BigDecimal factorPeso;

    @Value("${negocio.factor-volumen:1.5}")
    private BigDecimal factorVolumen;

    /**
     * Calcula distancia, duración y costo estimado para un tramo basándose en ubicaciones origen-destino.
     * 
     * @param tramo Tramo a calcular (debe tener idOrigen e idDestino)
     * @return Tramo actualizado con valores estimados
     */
    @Transactional
    public Tramo calcularYActualizarTramo(Tramo tramo) {
        log.info("Calculando costos para tramo: {}", tramo.getIdTramo());

        // Obtener ubicaciones
        Ubicacion origen = ubicacionRepository.findById(tramo.getIdOrigen())
                .orElseThrow(() -> new IllegalArgumentException("Ubicación origen no encontrada: " + tramo.getIdOrigen()));
        
        Ubicacion destino = ubicacionRepository.findById(tramo.getIdDestino())
                .orElseThrow(() -> new IllegalArgumentException("Ubicación destino no encontrada: " + tramo.getIdDestino()));

        // Calcular distancia usando Google Maps
        DistanciaDTO distancia = geoService.calcularDistancia(
                origen.getLatitud(), origen.getLongitud(),
                destino.getLatitud(), destino.getLongitud()
        );

        if (!distancia.isExitoso()) {
            log.warn("No se pudo calcular distancia para tramo {}: {}", tramo.getIdTramo(), distancia.getMensajeError());
            return tramo;
        }

        // Actualizar distancia estimada
        tramo.setDistanciaEstimadaKm(distancia.getDistanciaKm());

        // Calcular costo estimado base (tarifa * distancia)
        BigDecimal costoBase = tarifaBaseKm.multiply(distancia.getDistanciaKm()).setScale(2, RoundingMode.HALF_UP);
        
        // Aplicar factores según tipo de tramo (CARGA tiene sobrecosto por manipulación)
        BigDecimal costoEstimado = costoBase;
        if ("CARGA".equalsIgnoreCase(tramo.getTipo())) {
            costoEstimado = costoEstimado.multiply(factorPeso).setScale(2, RoundingMode.HALF_UP);
        } else if ("DESCARGA".equalsIgnoreCase(tramo.getTipo())) {
            costoEstimado = costoEstimado.multiply(factorPeso).setScale(2, RoundingMode.HALF_UP);
        }

        tramo.setCostoEstimadoPesos(costoEstimado);

        // Calcular tiempos estimados (asumiendo inicio ahora + duración calculada)
        if (tramo.getFechaHoraInicioEstimada() == null) {
            tramo.setFechaHoraInicioEstimada(LocalDateTime.now());
        }
        
        if (distancia.getDuracionMinutos() != null) {
            tramo.setFechaHoraFinEstimada(
                    tramo.getFechaHoraInicioEstimada().plusMinutes(distancia.getDuracionMinutos())
            );
        }

        tramoRepository.save(tramo);
        log.info("Tramo {} actualizado: {}km, ${}", tramo.getIdTramo(), distancia.getDistanciaKm(), costoEstimado);

        return tramo;
    }

    /**
     * Calcula costo total de una ruta sumando todos sus tramos
     */
    @Transactional
    public Ruta calcularCostoRuta(UUID idRuta) {
        Ruta ruta = rutaRepository.findById(idRuta)
                .orElseThrow(() -> new IllegalArgumentException("Ruta no encontrada: " + idRuta));

        List<Tramo> tramos = tramoRepository.findByIdRutaOrderByOrdenAsc(idRuta);

        BigDecimal costoTotal = BigDecimal.ZERO;
        BigDecimal distanciaTotal = BigDecimal.ZERO;
        LocalDateTime inicioEstimado = null;
        LocalDateTime finEstimado = null;

        for (Tramo tramo : tramos) {
            // Calcular cada tramo si no tiene valores
            if (tramo.getDistanciaEstimadaKm() == null || tramo.getCostoEstimadoPesos() == null) {
                tramo = calcularYActualizarTramo(tramo);
            }

            if (tramo.getCostoEstimadoPesos() != null) {
                costoTotal = costoTotal.add(tramo.getCostoEstimadoPesos());
            }

            if (tramo.getDistanciaEstimadaKm() != null) {
                distanciaTotal = distanciaTotal.add(tramo.getDistanciaEstimadaKm());
            }

            // Determinar inicio/fin de la ruta completa
            if (inicioEstimado == null || (tramo.getFechaHoraInicioEstimada() != null && 
                    tramo.getFechaHoraInicioEstimada().isBefore(inicioEstimado))) {
                inicioEstimado = tramo.getFechaHoraInicioEstimada();
            }

            if (finEstimado == null || (tramo.getFechaHoraFinEstimada() != null && 
                    tramo.getFechaHoraFinEstimada().isAfter(finEstimado))) {
                finEstimado = tramo.getFechaHoraFinEstimada();
            }
        }

        log.info("Ruta {} calculada: {}km, ${}", idRuta, distanciaTotal, costoTotal);
        return ruta;
    }

    /**
     * Actualiza costo y tiempo real de un tramo al finalizar
     */
    @Transactional
    public Tramo calcularCostoReal(UUID idTramo) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new IllegalArgumentException("Tramo no encontrado: " + idTramo));

        if (tramo.getFechaHoraInicioReal() == null || tramo.getFechaHoraFinReal() == null) {
            log.warn("Tramo {} no tiene fechas reales registradas", idTramo);
            return tramo;
        }

        // Calcular duración real
        Duration duracionReal = Duration.between(tramo.getFechaHoraInicioReal(), tramo.getFechaHoraFinReal());
        long minutosReales = duracionReal.toMinutes();

        // Costo real = costo estimado (podría tener lógica más compleja)
        // En producción podrías considerar: consumo combustible real, peajes, etc.
        BigDecimal costoReal = tramo.getCostoEstimadoPesos();
        
        // Penalización por demora (ejemplo: 5% por cada hora extra)
        if (tramo.getFechaHoraFinEstimada() != null) {
            Duration demora = Duration.between(tramo.getFechaHoraFinEstimada(), tramo.getFechaHoraFinReal());
            long horasDemora = demora.toHours();
            
            if (horasDemora > 0) {
                BigDecimal penalizacion = costoReal
                        .multiply(BigDecimal.valueOf(0.05 * horasDemora))
                        .setScale(2, RoundingMode.HALF_UP);
                costoReal = costoReal.add(penalizacion);
                log.info("Tramo {} demorado {} horas, penalización: ${}", idTramo, horasDemora, penalizacion);
            }
        }

        tramo.setCostoRealPesos(costoReal);
        tramoRepository.save(tramo);

        log.info("Costo real tramo {}: ${} ({} minutos)", idTramo, costoReal, minutosReales);
        return tramo;
    }

    /**
     * Actualiza costos de solicitud basándose en su ruta
     */
    @Transactional
    public Solicitud actualizarCostosSolicitud(UUID idSolicitud) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada: " + idSolicitud));

        // Buscar ruta asociada a la solicitud
        Ruta ruta = rutaRepository.findFirstByIdSolicitud(idSolicitud).orElse(null);
        
        if (ruta == null) {
            log.warn("Solicitud {} no tiene ruta asignada", idSolicitud);
            return solicitud;
        }

        List<Tramo> tramos = tramoRepository.findByIdRutaOrderByOrdenAsc(ruta.getIdRuta());

        // Costos estimados
        BigDecimal costoEstimadoTotal = tramos.stream()
                .filter(t -> t.getCostoEstimadoPesos() != null)
                .map(Tramo::getCostoEstimadoPesos)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Costos reales (solo si todos los tramos tienen costo real)
        boolean todosConCostoReal = tramos.stream()
                .allMatch(t -> t.getCostoRealPesos() != null);

        BigDecimal costoRealTotal = null;
        if (todosConCostoReal) {
            costoRealTotal = tramos.stream()
                    .map(Tramo::getCostoRealPesos)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // Tiempos estimados
        LocalDateTime inicioEstimado = tramos.stream()
                .filter(t -> t.getFechaHoraInicioEstimada() != null)
                .map(Tramo::getFechaHoraInicioEstimada)
                .min(LocalDateTime::compareTo)
                .orElse(null);

        LocalDateTime finEstimado = tramos.stream()
                .filter(t -> t.getFechaHoraFinEstimada() != null)
                .map(Tramo::getFechaHoraFinEstimada)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        // Tiempos reales
        LocalDateTime inicioReal = tramos.stream()
                .filter(t -> t.getFechaHoraInicioReal() != null)
                .map(Tramo::getFechaHoraInicioReal)
                .min(LocalDateTime::compareTo)
                .orElse(null);

        LocalDateTime finReal = tramos.stream()
                .filter(t -> t.getFechaHoraFinReal() != null)
                .map(Tramo::getFechaHoraFinReal)
                .max(LocalDateTime::compareTo)
                .orElse(null);

        // Actualizar solicitud
        solicitud.setCostoEstimadoPesos(costoEstimadoTotal);
        solicitud.setCostoRealPesos(costoRealTotal);
        solicitud.setFechaInicioEstimada(inicioEstimado);
        solicitud.setFechaFinEstimada(finEstimado);
        solicitud.setFechaInicioReal(inicioReal);
        solicitud.setFechaFinReal(finReal);

        // Calcular tiempos en horas
        if (inicioEstimado != null && finEstimado != null) {
            Duration duracionEstimada = Duration.between(inicioEstimado, finEstimado);
            solicitud.setTiempoEstimadoH(BigDecimal.valueOf(duracionEstimada.toHours())
                    .setScale(2, RoundingMode.HALF_UP));
        }

        if (inicioReal != null && finReal != null) {
            Duration duracionReal = Duration.between(inicioReal, finReal);
            solicitud.setTiempoRealH(BigDecimal.valueOf(duracionReal.toHours())
                    .setScale(2, RoundingMode.HALF_UP));
        }

        solicitudRepository.save(solicitud);

        log.info("Solicitud {} actualizada: costo estimado ${}, costo real ${}", 
                idSolicitud, costoEstimadoTotal, costoRealTotal);

        return solicitud;
    }
}
