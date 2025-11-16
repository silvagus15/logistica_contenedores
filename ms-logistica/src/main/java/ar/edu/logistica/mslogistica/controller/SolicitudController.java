package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.*;
import ar.edu.logistica.mslogistica.service.SolicitudService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;

    // Registrar nueva solicitud (Cliente)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudRespuestaDTO crearSolicitud(@RequestBody SolicitudCrearDTO dto) {
        return solicitudService.crearSolicitud(dto);
    }

    // Obtener detalle de una solicitud
    @GetMapping("/{id}")
    public SolicitudRespuestaDTO obtenerPorId(@PathVariable UUID id) {
        return solicitudService.obtenerPorId(id);
    }

    // Listar todas las solicitudes
    @GetMapping
    public List<SolicitudRespuestaDTO> listarTodas() {
        return solicitudService.listarTodas();
    }

    // Seguimiento por contenedor
    @GetMapping("/seguimiento/contenedor/{idContenedor}")
    public SeguimientoSolicitudDTO obtenerSeguimientoPorContenedor(@PathVariable String idContenedor) {
        return solicitudService.obtenerSeguimientoPorContenedor(idContenedor);
    }

    // Seguimiento por solicitud
    @GetMapping("/{id}/seguimiento")
    public SeguimientoSolicitudDTO obtenerSeguimientoPorSolicitud(@PathVariable UUID id) {
        return solicitudService.obtenerSeguimientoPorSolicitud(id);
    }

    // Contenedores pendientes (filtros por estado)
    @GetMapping("/pendientes")
    public List<SolicitudPendienteDTO> obtenerPendientes(
            @RequestParam(required = false) String estado
    ) {
        return solicitudService.obtenerContenedoresPendientes(estado);
    }
}
