package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.AsignarCamionTramoDTO;
import ar.edu.logistica.mslogistica.dto.RegistrarEventoDTO;
import ar.edu.logistica.mslogistica.dto.TramoRespuestaDTO;
import ar.edu.logistica.mslogistica.service.TramoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/tramos")
@RequiredArgsConstructor
public class TramoController {

    private final TramoService tramoService;

    // Asignar camión a un tramo
    @PutMapping("/{idTramo}/asignar-camion")
    public TramoRespuestaDTO asignarCamion(
            @PathVariable UUID idTramo,
            @RequestBody AsignarCamionTramoDTO dto
    ) {
        return tramoService.asignarCamion(idTramo, dto);
    }

    // Determinar inicio de un tramo
    @PostMapping("/{idTramo}/inicio")
    public TramoRespuestaDTO marcarInicioTramo(
            @PathVariable UUID idTramo,
            @RequestBody RegistrarEventoDTO dto
    ) {
        return tramoService.marcarInicioTramo(idTramo, dto);
    }

    // Determinar fin de un tramo
    @PostMapping("/{idTramo}/fin")
    public TramoRespuestaDTO marcarFinTramo(
            @PathVariable UUID idTramo,
            @RequestBody RegistrarEventoDTO dto
    ) {
        return tramoService.marcarFinTramo(idTramo, dto);
    }
}
