package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.*;
import ar.edu.logistica.mslogistica.service.SolicitudService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
// Security annotations commented to allow unauthenticated Postman testing
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService solicitudService;

    // Registrar nueva solicitud (Cliente)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    // @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE')")
    public SolicitudRespuestaDTO crearSolicitud(@RequestBody SolicitudCrearDTO dto) {
        return solicitudService.crearSolicitud(dto);
    }

    // Obtener detalle de una solicitud
    @GetMapping("/{id}")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public SolicitudRespuestaDTO obtenerPorId(@PathVariable("id") UUID id) {
        return solicitudService.obtenerPorId(id);
    }

    // Listar todas las solicitudes
    @GetMapping
    // @PreAuthorize("hasRole('OPERADOR')")
    public List<SolicitudRespuestaDTO> listarTodas() {
        return solicitudService.listarTodas();
    }

    // Seguimiento por contenedor
    @GetMapping("/seguimiento/contenedor/{idContenedor}")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public SeguimientoSolicitudDTO obtenerSeguimientoPorContenedor(@PathVariable String idContenedor) {
        return solicitudService.obtenerSeguimientoPorContenedor(idContenedor);
    }

    // Seguimiento por solicitud
    @GetMapping("/{id}/seguimiento")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public SeguimientoSolicitudDTO obtenerSeguimientoPorSolicitud(@PathVariable("id") UUID id) {
        return solicitudService.obtenerSeguimientoPorSolicitud(id);
    }

    // Contenedores pendientes (filtros por estado)
    @GetMapping("/pendientes")
    // @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA')")
    public List<SolicitudPendienteDTO> obtenerPendientes(
            @RequestParam(required = false) String estado
    ) {
        return solicitudService.obtenerContenedoresPendientes(estado);
    }

    // Actualizar una solicitud existente
    @PutMapping("/{id}")
    // @PreAuthorize("hasRole('OPERADOR')")
    public ResponseEntity<SolicitudRespuestaDTO> actualizar(@PathVariable("id") UUID id,
                                                            @RequestBody SolicitudActualizarDTO dto) {
        try {
            return solicitudService.actualizar(id, dto)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Eliminar una solicitud
    @DeleteMapping("/{id}")
    // @PreAuthorize("hasRole('OPERADOR')")
    public ResponseEntity<Void> eliminar(@PathVariable("id") UUID id) {
        try {
            solicitudService.eliminar(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Cambiar estado (crea EventoSeguimiento)
    @PatchMapping("/{id}/estado")
    // @PreAuthorize("hasRole('OPERADOR')")
    public ResponseEntity<SolicitudRespuestaDTO> cambiarEstado(@PathVariable("id") UUID id,
                                                              @RequestBody SolicitudCambioEstadoDTO dto) {
        try {
            SolicitudRespuestaDTO resp = solicitudService.cambiarEstado(id, dto.getIdEstado(), dto.getIdUbicacion(), dto.getObservaciones());
            return ResponseEntity.ok(resp);
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
