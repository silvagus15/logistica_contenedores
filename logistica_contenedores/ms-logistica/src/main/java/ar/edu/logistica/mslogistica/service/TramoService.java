package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.AsignarCamionTramoDTO;
import ar.edu.logistica.mslogistica.dto.RegistrarEventoDTO;
import ar.edu.logistica.mslogistica.dto.TramoRespuestaDTO;
import ar.edu.logistica.mslogistica.entity.EventoSeguimiento;
import ar.edu.logistica.mslogistica.entity.Ruta;
import ar.edu.logistica.mslogistica.entity.Tramo;
import ar.edu.logistica.mslogistica.repository.EventoSeguimientoRepository;
import ar.edu.logistica.mslogistica.repository.RutaRepository;
import ar.edu.logistica.mslogistica.repository.TramoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TramoService {

    private final TramoRepository tramoRepository;
    private final RutaRepository rutaRepository;
    private final EventoSeguimientoRepository eventoSeguimientoRepository;
    private final CalculoCostoService calculoCostoService;

    public TramoRespuestaDTO asignarCamion(UUID idTramo, AsignarCamionTramoDTO dto) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new NoSuchElementException("Tramo no encontrado"));

        // Validar que el tramo no esté ya completado
        if (tramo.getFechaHoraFinReal() != null) {
            throw new IllegalStateException("No se puede asignar camión a un tramo ya completado");
        }

        // Validar que el tramo no esté en progreso
        if (tramo.getFechaHoraInicioReal() != null && tramo.getFechaHoraFinReal() == null) {
            throw new IllegalStateException("No se puede cambiar camión en un tramo en progreso");
        }

        tramo.setIdCamion(dto.getIdCamion());
        tramo = tramoRepository.save(tramo);

        return mapToRespuestaDTO(tramo);
    }

    public TramoRespuestaDTO marcarInicioTramo(UUID idTramo, RegistrarEventoDTO dto) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new NoSuchElementException("Tramo no encontrado"));

        // Validar que tenga camión asignado
        if (tramo.getIdCamion() == null) {
            throw new IllegalStateException("No se puede iniciar un tramo sin camión asignado");
        }

        // Validar que no esté ya iniciado
        if (tramo.getFechaHoraInicioReal() != null) {
            throw new IllegalStateException("El tramo ya fue iniciado");
        }

        tramo.setFechaHoraInicioReal(LocalDateTime.now());
        if (dto.getIdEstado() != null) {
            tramo.setIdEstado(dto.getIdEstado());
        }
        tramo = tramoRepository.save(tramo);

        registrarEventoParaSolicitud(tramo, dto, "Inicio de tramo");

        return mapToRespuestaDTO(tramo);
    }

    public TramoRespuestaDTO marcarFinTramo(UUID idTramo, RegistrarEventoDTO dto) {
        Tramo tramo = tramoRepository.findById(idTramo)
                .orElseThrow(() -> new NoSuchElementException("Tramo no encontrado"));

        // Validar que esté iniciado
        if (tramo.getFechaHoraInicioReal() == null) {
            throw new IllegalStateException("No se puede finalizar un tramo que no ha sido iniciado");
        }

        // Validar que no esté ya finalizado
        if (tramo.getFechaHoraFinReal() != null) {
            throw new IllegalStateException("El tramo ya fue finalizado");
        }

        tramo.setFechaHoraFinReal(LocalDateTime.now());
        if (dto.getIdEstado() != null) {
            tramo.setIdEstado(dto.getIdEstado());
        }
        tramo = tramoRepository.save(tramo);

        // Calcular costo real del tramo
        calculoCostoService.calcularCostoReal(idTramo);

        // Actualizar costos de la solicitud asociada
        Ruta ruta = rutaRepository.findById(tramo.getIdRuta()).orElse(null);
        if (ruta != null && ruta.getIdSolicitud() != null) {
            calculoCostoService.actualizarCostosSolicitud(ruta.getIdSolicitud());
        }

        registrarEventoParaSolicitud(tramo, dto, "Fin de tramo");

        return mapToRespuestaDTO(tramo);
    }

    /* =============== helpers privados =============== */

    private void registrarEventoParaSolicitud(Tramo tramo, RegistrarEventoDTO dto, String mensajeBase) {
        // Obtener la ruta y desde ahí la solicitud
        Ruta ruta = rutaRepository.findById(tramo.getIdRuta()).orElse(null);
        if (ruta == null) {
            return;
        }

        UUID idSolicitud = ruta.getIdSolicitud();

        EventoSeguimiento evento = EventoSeguimiento.builder()
                .idEvento(UUID.randomUUID())
                .idSolicitud(idSolicitud)
                .idEstado(dto.getIdEstado())
                .fechaHora(LocalDateTime.now())
                .idUbicacion(dto.getIdUbicacion())
                .observaciones(
                        mensajeBase + (dto.getObservaciones() != null ? ": " + dto.getObservaciones() : "")
                )
                .build();

        eventoSeguimientoRepository.save(evento);
    }

    private TramoRespuestaDTO mapToRespuestaDTO(Tramo t) {
        TramoRespuestaDTO dto = new TramoRespuestaDTO();
        dto.setIdTramo(t.getIdTramo());
        dto.setIdRuta(t.getIdRuta());
        dto.setOrden(t.getOrden());
        dto.setIdOrigen(t.getIdOrigen());
        dto.setIdDestino(t.getIdDestino());
        dto.setIdDeposito(t.getIdDeposito());
        dto.setIdCamion(t.getIdCamion());
        dto.setIdEstado(t.getIdEstado());
        dto.setTipo(t.getTipo());
        dto.setDistanciaEstimadaKm(t.getDistanciaEstimadaKm());
        dto.setCostoEstimadoPesos(t.getCostoEstimadoPesos());
        dto.setCostoRealPesos(t.getCostoRealPesos());
        dto.setFechaHoraInicioEstimada(t.getFechaHoraInicioEstimada());
        dto.setFechaHoraFinEstimada(t.getFechaHoraFinEstimada());
        dto.setFechaHoraInicioReal(t.getFechaHoraInicioReal());
        dto.setFechaHoraFinReal(t.getFechaHoraFinReal());
        return dto;
    }
}
