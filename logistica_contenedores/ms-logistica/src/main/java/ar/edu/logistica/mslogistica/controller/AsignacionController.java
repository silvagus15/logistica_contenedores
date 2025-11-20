package ar.edu.logistica.mslogistica.controller;

import ar.edu.logistica.mslogistica.dto.AsignacionAutomaticaResultadoDTO;
import ar.edu.logistica.mslogistica.service.AsignacionCamionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * API REST para asignación inteligente de camiones a tramos.
 * Integra Google Maps Distance Matrix API para cálculo de distancias reales.
 */
@RestController
@RequestMapping("/api/asignacion")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Asignación de Camiones", description = "Asignación automática e inteligente de camiones a tramos usando Google Maps")
// @SecurityRequirement(name = "bearer-jwt") // Comentado temporalmente para testing
public class AsignacionController {

    private final AsignacionCamionService asignacionCamionService;

    @Operation(
        summary = "Asignar camión automáticamente a un tramo",
        description = "Evalúa todos los camiones disponibles, calcula distancias reales usando Google Maps, " +
                     "y asigna el óptimo según criterio especificado (CERCANIA, COSTO, CAPACIDAD)"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Camión asignado exitosamente",
            content = @Content(schema = @Schema(implementation = AsignacionAutomaticaResultadoDTO.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Tramo no encontrado"
        ),
        @ApiResponse(
            responseCode = "400",
            description = "No hay camiones disponibles o error en el cálculo"
        )
    })
    // @PreAuthorize("hasRole('OPERADOR')") // Comentado temporalmente para testing
    @PostMapping("/tramo/{idTramo}/auto-asignar")
    public ResponseEntity<AsignacionAutomaticaResultadoDTO> asignarAutomaticamente(
            @Parameter(description = "ID del tramo a asignar", required = true)
            @PathVariable UUID idTramo,
            
            @Parameter(
                description = "Criterio de asignación: CERCANIA (más cercano), COSTO (más económico), CAPACIDAD (mayor capacidad)",
                example = "CERCANIA"
            )
            @RequestParam(defaultValue = "CERCANIA") String criterio
    ) {
        log.info("Request asignación automática: tramo={}, criterio={}", idTramo, criterio);
        
        AsignacionAutomaticaResultadoDTO resultado = asignacionCamionService.asignarAutomaticamente(idTramo, criterio);
        
        if (!resultado.isExitoso()) {
            return ResponseEntity.badRequest().body(resultado);
        }
        
        return ResponseEntity.ok(resultado);
    }

    @Operation(
        summary = "Asignar camión por cercanía (alias simplificado)",
        description = "Shortcut que asigna el camión más cercano al origen del tramo"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Camión asignado por cercanía"),
        @ApiResponse(responseCode = "404", description = "Tramo no encontrado")
    })
    // @PreAuthorize("hasRole('OPERADOR')")
    @PostMapping("/tramo/{idTramo}/asignar-cercano")
    public ResponseEntity<AsignacionAutomaticaResultadoDTO> asignarCercano(@PathVariable UUID idTramo) {
        return asignarAutomaticamente(idTramo, "CERCANIA");
    }

    @Operation(
        summary = "Asignar camión más económico",
        description = "Asigna el camión que resulta en menor costo de traslado al origen del tramo"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Camión asignado por costo"),
        @ApiResponse(responseCode = "404", description = "Tramo no encontrado")
    })
    // @PreAuthorize("hasRole('OPERADOR')")
    @PostMapping("/tramo/{idTramo}/asignar-economico")
    public ResponseEntity<AsignacionAutomaticaResultadoDTO> asignarEconomico(@PathVariable UUID idTramo) {
        return asignarAutomaticamente(idTramo, "COSTO");
    }
}
