package ar.edu.logistica.mslogistica.service;

import ar.edu.logistica.mslogistica.dto.*;
import ar.edu.logistica.mslogistica.entity.Ruta;
import ar.edu.logistica.mslogistica.entity.Tramo;
import ar.edu.logistica.mslogistica.repository.RutaRepository;
import ar.edu.logistica.mslogistica.repository.TramoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RutaService {

    private final RutaRepository rutaRepository;
    private final TramoRepository tramoRepository;
    private final CalculoCostoService calculoCostoService;

    public RutaRespuestaDTO crearRutaConTramos(RutaCrearDTO dto) {
        UUID idRuta = UUID.randomUUID();

        Ruta ruta = Ruta.builder()
                .idRuta(idRuta)
                .idSolicitud(dto.getIdSolicitud())
                .cantidadTramos(dto.getTramos() != null ? dto.getTramos().size() : 0)
                .cantidadDepositos(calcularDepositos(dto.getTramos()))
                .build();

        ruta = rutaRepository.save(ruta);

        List<Tramo> tramos = dto.getTramos().stream()
                .map(t -> mapToTramoEntity(idRuta, t))
                .collect(Collectors.toList());

        tramos = tramoRepository.saveAll(tramos);

        // Calcular costos automáticamente para cada tramo si no vienen especificados
        for (Tramo tramo : tramos) {
            if (tramo.getDistanciaEstimadaKm() == null || tramo.getCostoEstimadoPesos() == null) {
                calculoCostoService.calcularYActualizarTramo(tramo);
            }
        }

        // Actualizar costos en la solicitud asociada
        if (dto.getIdSolicitud() != null) {
            calculoCostoService.actualizarCostosSolicitud(dto.getIdSolicitud());
        }

        return mapToRutaRespuestaDTO(ruta, tramos);
    }

    public RutaRespuestaDTO obtenerPorSolicitud(UUID idSolicitud) {
        List<Ruta> rutas = rutaRepository.findByIdSolicitud(idSolicitud);
        if (rutas.isEmpty()) {
            return null; // o tirar excepción si preferís
        }
        Ruta ruta = rutas.get(0); // asumimos una sola ruta por solicitud
        List<Tramo> tramos = tramoRepository.findByIdRutaOrderByOrdenAsc(ruta.getIdRuta());

        return mapToRutaRespuestaDTO(ruta, tramos);
    }

    /* =============== helpers privados =============== */

    private int calcularDepositos(List<TramoCrearDTO> tramos) {
        if (tramos == null) return 0;

        return (int) tramos.stream()
                .filter(t -> t.getIdDeposito() != null)
                .map(TramoCrearDTO::getIdDeposito)
                .distinct()
                .count();
    }

    private Tramo mapToTramoEntity(UUID idRuta, TramoCrearDTO dto) {
        return Tramo.builder()
                .idTramo(UUID.randomUUID())
                .idRuta(idRuta)
                .orden(dto.getOrden())
                .idOrigen(dto.getIdOrigen())
                .idDestino(dto.getIdDestino())
                .idDeposito(dto.getIdDeposito())
                .tipo(dto.getTipo())
                .distanciaEstimadaKm(dto.getDistanciaEstimadaKm())
                .costoEstimadoPesos(dto.getCostoEstimadoPesos())
                .fechaHoraInicioEstimada(dto.getFechaHoraInicioEstimada())
                .fechaHoraFinEstimada(dto.getFechaHoraFinEstimada())
                .build();
    }

    private RutaRespuestaDTO mapToRutaRespuestaDTO(Ruta ruta, List<Tramo> tramos) {
        RutaRespuestaDTO dto = new RutaRespuestaDTO();
        dto.setIdRuta(ruta.getIdRuta());
        dto.setIdSolicitud(ruta.getIdSolicitud());
        dto.setCantidadTramos(ruta.getCantidadTramos());
        dto.setCantidadDepositos(ruta.getCantidadDepositos());

        List<TramoRespuestaDTO> tramosDTO = tramos.stream().map(t -> {
            TramoRespuestaDTO tr = new TramoRespuestaDTO();
            tr.setIdTramo(t.getIdTramo());
            tr.setIdRuta(t.getIdRuta());
            tr.setOrden(t.getOrden());
            tr.setIdOrigen(t.getIdOrigen());
            tr.setIdDestino(t.getIdDestino());
            tr.setIdDeposito(t.getIdDeposito());
            tr.setIdCamion(t.getIdCamion());
            tr.setIdEstado(t.getIdEstado());
            tr.setTipo(t.getTipo());
            tr.setDistanciaEstimadaKm(t.getDistanciaEstimadaKm());
            tr.setCostoEstimadoPesos(t.getCostoEstimadoPesos());
            tr.setCostoRealPesos(t.getCostoRealPesos());
            tr.setFechaHoraInicioEstimada(t.getFechaHoraInicioEstimada());
            tr.setFechaHoraFinEstimada(t.getFechaHoraFinEstimada());
            tr.setFechaHoraInicioReal(t.getFechaHoraInicioReal());
            tr.setFechaHoraFinReal(t.getFechaHoraFinReal());
            return tr;
        }).collect(Collectors.toList());

        dto.setTramos(tramosDTO);
        return dto;
    }
}
