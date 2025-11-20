package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.RutaCrearDTO;
import ar.edu.logistica.mslogistica.dto.RutaRespuestaDTO;
import ar.edu.logistica.mslogistica.service.RutaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/rutas")
@RequiredArgsConstructor
public class RutaController {

    private final RutaService rutaService;

    // Asignar una ruta con todos sus tramos a la solicitud
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OPERADOR')")
    public RutaRespuestaDTO crearRuta(@RequestBody RutaCrearDTO dto) {
        return rutaService.crearRutaConTramos(dto);
    }

    // Consultar ruta asignada a una solicitud
    @GetMapping("/por-solicitud/{idSolicitud}")
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    public RutaRespuestaDTO obtenerPorSolicitud(@PathVariable UUID idSolicitud) {
        return rutaService.obtenerPorSolicitud(idSolicitud);
    }
}
