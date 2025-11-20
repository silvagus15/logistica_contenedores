package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.*;
import ar.edu.logistica.mslogistica.entity.EventoSeguimiento;
import ar.edu.logistica.mslogistica.entity.Estado;
import ar.edu.logistica.mslogistica.entity.Solicitud;
import ar.edu.logistica.mslogistica.repository.EventoSeguimientoRepository;
import ar.edu.logistica.mslogistica.repository.EstadoRepository;
import ar.edu.logistica.mslogistica.repository.SolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SolicitudService {

    private final SolicitudRepository solicitudRepository;
    private final EventoSeguimientoRepository eventoSeguimientoRepository;
    private final EstadoRepository estadoRepository;

    public SolicitudRespuestaDTO crearSolicitud(SolicitudCrearDTO dto) {
        // TODO: acá podrías llamar a ms-clientes / ms-contenedores para validar o crear si no existen

        // Estado inicial de la solicitud (ej: BORRADOR)
        Estado estadoInicial = estadoRepository.findByAmbitoAndNombre("SOLICITUD", "BORRADOR");
        if (estadoInicial == null) {
            throw new IllegalStateException("No se encontró estado inicial BORRADOR para SOLICITUD");
        }

        Solicitud solicitud = Solicitud.builder()
                .idSolicitud(UUID.randomUUID())
                .numero(generarNumeroSolicitud())
                .idCliente(dto.getIdCliente())
                .idContenedor(dto.getIdContenedor())
                .idOrigen(dto.getIdOrigen())
                .idDestino(dto.getIdDestino())
                .idEstado(estadoInicial.getIdEstado())
                .fechaCreacion(LocalDateTime.now())
                .build();

        solicitud = solicitudRepository.save(solicitud);

        // Registrar evento inicial de seguimiento
        EventoSeguimiento evento = EventoSeguimiento.builder()
                .idEvento(UUID.randomUUID())
                .idSolicitud(solicitud.getIdSolicitud())
                .idEstado(estadoInicial.getIdEstado())
                .fechaHora(LocalDateTime.now())
                .observaciones("Solicitud creada")
                .build();

        eventoSeguimientoRepository.save(evento);

        return mapToRespuestaDTO(solicitud, estadoInicial);
    }

    private String generarNumeroSolicitud() {
        // Algo simple para el TPI, después podés mejorarlo si querés
        return "SOL-" + System.currentTimeMillis();
    }

    public SolicitudRespuestaDTO obtenerPorId(UUID idSolicitud) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new NoSuchElementException("Solicitud no encontrada"));

        Estado estado = estadoRepository.findById(solicitud.getIdEstado()).orElse(null);

        return mapToRespuestaDTO(solicitud, estado);
    }

    public List<SolicitudRespuestaDTO> listarTodas() {
        return solicitudRepository.findAll()
                .stream()
                .map(sol -> {
                    Estado estado = estadoRepository.findById(sol.getIdEstado()).orElse(null);
                    return mapToRespuestaDTO(sol, estado);
                })
                .collect(Collectors.toList());
    }

    public SeguimientoSolicitudDTO obtenerSeguimientoPorSolicitud(UUID idSolicitud) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new NoSuchElementException("Solicitud no encontrada"));

        List<EventoSeguimiento> eventos = eventoSeguimientoRepository
                .findByIdSolicitudOrderByFechaHoraAsc(idSolicitud);

        return construirSeguimiento(solicitud, eventos);
    }

    public SeguimientoSolicitudDTO obtenerSeguimientoPorContenedor(String idContenedor) {
        List<Solicitud> solicitudes = solicitudRepository.findByIdContenedor(idContenedor);
        if (solicitudes.isEmpty()) {
            throw new NoSuchElementException("No se encontraron solicitudes para el contenedor " + idContenedor);
        }

        // Tomamos la última solicitud creada para ese contenedor
        Solicitud solicitud = solicitudes.stream()
                .max(Comparator.comparing(Solicitud::getFechaCreacion))
                .orElseThrow();

        List<EventoSeguimiento> eventos = eventoSeguimientoRepository
                .findByIdSolicitudOrderByFechaHoraAsc(solicitud.getIdSolicitud());

        return construirSeguimiento(solicitud, eventos);
    }

    public Optional<SolicitudRespuestaDTO> actualizar(UUID idSolicitud, SolicitudActualizarDTO dto) {
        return solicitudRepository.findById(idSolicitud).map(solicitud -> {
            // Solo actualizamos los campos no nulos del DTO
            if (dto.getIdContenedor() != null) solicitud.setIdContenedor(dto.getIdContenedor());
            if (dto.getIdOrigen() != null) solicitud.setIdOrigen(dto.getIdOrigen());
            if (dto.getIdDestino() != null) solicitud.setIdDestino(dto.getIdDestino());
            if (dto.getIdEstado() != null) solicitud.setIdEstado(dto.getIdEstado());
            if (dto.getCostoEstimadoPesos() != null) solicitud.setCostoEstimadoPesos(dto.getCostoEstimadoPesos());
            if (dto.getTiempoEstimadoH() != null) solicitud.setTiempoEstimadoH(dto.getTiempoEstimadoH());
            if (dto.getCostoRealPesos() != null) solicitud.setCostoRealPesos(dto.getCostoRealPesos());
            if (dto.getTiempoRealH() != null) solicitud.setTiempoRealH(dto.getTiempoRealH());
            if (dto.getFechaInicioEstimada() != null) solicitud.setFechaInicioEstimada(dto.getFechaInicioEstimada());
            if (dto.getFechaFinEstimada() != null) solicitud.setFechaFinEstimada(dto.getFechaFinEstimada());
            if (dto.getFechaInicioReal() != null) solicitud.setFechaInicioReal(dto.getFechaInicioReal());
            if (dto.getFechaFinReal() != null) solicitud.setFechaFinReal(dto.getFechaFinReal());

            Solicitud guardada = solicitudRepository.save(solicitud);
            Estado estado = estadoRepository.findById(guardada.getIdEstado()).orElse(null);
            return mapToRespuestaDTO(guardada, estado);
        });
    }

    public void eliminar(UUID idSolicitud) {
        if (!solicitudRepository.existsById(idSolicitud)) {
            throw new NoSuchElementException("Solicitud no encontrada");
        }

        // eliminar eventos asociados primero
        List<EventoSeguimiento> eventos = eventoSeguimientoRepository.findByIdSolicitudOrderByFechaHoraAsc(idSolicitud);
        if (!eventos.isEmpty()) {
            eventoSeguimientoRepository.deleteAll(eventos);
        }

        solicitudRepository.deleteById(idSolicitud);
    }

    /**
     * Cambia el estado de una solicitud y registra un EventoSeguimiento
     */
    public SolicitudRespuestaDTO cambiarEstado(UUID idSolicitud, Integer nuevoEstado, UUID idUbicacion, String observaciones) {
        Solicitud solicitud = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new NoSuchElementException("Solicitud no encontrada"));

        Estado estadoNuevo = estadoRepository.findById(nuevoEstado).orElseThrow(() -> new NoSuchElementException("Estado no encontrado"));

        solicitud.setIdEstado(nuevoEstado);
        Solicitud guardada = solicitudRepository.save(solicitud);

        EventoSeguimiento evento = EventoSeguimiento.builder()
                .idEvento(UUID.randomUUID())
                .idSolicitud(guardada.getIdSolicitud())
                .idEstado(estadoNuevo.getIdEstado())
                .fechaHora(LocalDateTime.now())
                .idUbicacion(idUbicacion)
                .observaciones(observaciones != null ? observaciones : "Cambio de estado a " + estadoNuevo.getNombre())
                .build();

        eventoSeguimientoRepository.save(evento);

        return mapToRespuestaDTO(guardada, estadoNuevo);
    }

    public List<SolicitudPendienteDTO> obtenerContenedoresPendientes(String filtroEstado) {
        List<Integer> estadosPendientes = new ArrayList<>();

        if (filtroEstado == null || filtroEstado.isBlank()) {
            Estado programada = estadoRepository.findByAmbitoAndNombre("SOLICITUD", "PROGRAMADA");
            Estado enTransito = estadoRepository.findByAmbitoAndNombre("SOLICITUD", "EN_TRANSITO");
            if (programada != null) estadosPendientes.add(programada.getIdEstado());
            if (enTransito != null) estadosPendientes.add(enTransito.getIdEstado());
        } else {
            Estado estadoFiltro = estadoRepository.findByAmbitoAndNombre("SOLICITUD", filtroEstado.toUpperCase());
            if (estadoFiltro != null) {
                estadosPendientes.add(estadoFiltro.getIdEstado());
            }
        }

        if (estadosPendientes.isEmpty()) {
            return List.of();
        }

        List<Solicitud> solicitudes = solicitudRepository.findByIdEstadoIn(estadosPendientes);

        return solicitudes.stream()
                .map(this::mapToPendienteDTO)
                .collect(Collectors.toList());
    }

    /* =================== helpers privados =================== */

    private SolicitudRespuestaDTO mapToRespuestaDTO(Solicitud solicitud, Estado estado) {
        SolicitudRespuestaDTO dto = new SolicitudRespuestaDTO();
        dto.setIdSolicitud(solicitud.getIdSolicitud());
        dto.setNumero(solicitud.getNumero());
        dto.setIdCliente(solicitud.getIdCliente());
        dto.setIdContenedor(solicitud.getIdContenedor());
        dto.setIdOrigen(solicitud.getIdOrigen());
        dto.setIdDestino(solicitud.getIdDestino());
        dto.setIdEstado(solicitud.getIdEstado());
        dto.setEstadoNombre(estado != null ? estado.getNombre() : null);
        dto.setCostoEstimadoPesos(solicitud.getCostoEstimadoPesos());
        dto.setTiempoEstimadoH(solicitud.getTiempoEstimadoH());
        dto.setCostoRealPesos(solicitud.getCostoRealPesos());
        dto.setTiempoRealH(solicitud.getTiempoRealH());
        dto.setFechaInicioEstimada(solicitud.getFechaInicioEstimada());
        dto.setFechaFinEstimada(solicitud.getFechaFinEstimada());
        dto.setFechaInicioReal(solicitud.getFechaInicioReal());
        dto.setFechaFinReal(solicitud.getFechaFinReal());
        dto.setFechaCreacion(solicitud.getFechaCreacion());
        return dto;
    }

    private SeguimientoSolicitudDTO construirSeguimiento(Solicitud solicitud, List<EventoSeguimiento> eventos) {
        SeguimientoSolicitudDTO dto = new SeguimientoSolicitudDTO();
        dto.setIdSolicitud(solicitud.getIdSolicitud());
        dto.setNumero(solicitud.getNumero());
        dto.setIdContenedor(solicitud.getIdContenedor());
        dto.setIdEstadoActual(solicitud.getIdEstado());

        Estado estadoActual = estadoRepository.findById(solicitud.getIdEstado()).orElse(null);
        dto.setEstadoActualNombre(estadoActual != null ? estadoActual.getNombre() : null);

        List<EventoSeguimientoDTO> eventosDTO = eventos.stream()
                .map(ev -> {
                    EventoSeguimientoDTO e = new EventoSeguimientoDTO();
                    e.setIdEvento(ev.getIdEvento());
                    e.setIdEstado(ev.getIdEstado());
                    Estado est = estadoRepository.findById(ev.getIdEstado()).orElse(null);
                    e.setEstadoNombre(est != null ? est.getNombre() : null);
                    e.setFechaHora(ev.getFechaHora());
                    e.setIdUbicacion(ev.getIdUbicacion());
                    e.setObservaciones(ev.getObservaciones());
                    return e;
                })
                .toList();

        dto.setEventos(eventosDTO);
        return dto;
    }

    private SolicitudPendienteDTO mapToPendienteDTO(Solicitud s) {
        SolicitudPendienteDTO dto = new SolicitudPendienteDTO();
        dto.setIdSolicitud(s.getIdSolicitud());
        dto.setNumero(s.getNumero());
        dto.setIdContenedor(s.getIdContenedor());
        dto.setIdEstado(s.getIdEstado());

        Estado estado = estadoRepository.findById(s.getIdEstado()).orElse(null);
        dto.setEstadoNombre(estado != null ? estado.getNombre() : null);

        // Más adelante podés calcular ubicación actual real
        dto.setDescripcionUbicacion("NO_IMPLEMENTADO");
        return dto;
    }
}
