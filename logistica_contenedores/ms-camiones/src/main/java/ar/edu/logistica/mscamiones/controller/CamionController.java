package ar.edu.logistica.mscamiones.controller;

import ar.edu.logistica.mscamiones.dto.CamionActualizarDTO;
import ar.edu.logistica.mscamiones.dto.CamionCrearDTO;
import ar.edu.logistica.mscamiones.dto.CamionDTO;
import ar.edu.logistica.mscamiones.service.CamionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/camiones")
@RequiredArgsConstructor
@Tag(name = "Camiones", description = "API para la gestión de camiones")
public class CamionController {

    private final CamionService camionService;

    @Operation(summary = "Listar todos los camiones", 
               description = "Obtiene la lista completa de camiones registrados")
    @ApiResponse(responseCode = "200", description = "Lista de camiones obtenida exitosamente")
    @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA')")
    @GetMapping
    public ResponseEntity<List<CamionDTO>> listarTodos() {
        return ResponseEntity.ok(camionService.listarTodos());
    }

    @Operation(summary = "Obtener camión por ID", 
               description = "Busca un camión específico por su identificador único")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Camión encontrado"),
        @ApiResponse(responseCode = "404", description = "Camión no encontrado")
    })
    @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<CamionDTO> obtenerPorId(@PathVariable UUID id) {
        return camionService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obtener camión por dominio", 
               description = "Busca un camión por su matrícula/dominio")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Camión encontrado"),
        @ApiResponse(responseCode = "404", description = "Camión no encontrado")
    })
    @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA')")
    @GetMapping("/dominio/{dominio}")
    public ResponseEntity<CamionDTO> obtenerPorDominio(@PathVariable String dominio) {
        return camionService.buscarPorDominio(dominio)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar camiones por estado", 
               description = "Obtiene todos los camiones filtrados por su estado")
    @ApiResponse(responseCode = "200", description = "Lista de camiones obtenida exitosamente")
    @PreAuthorize("hasAnyRole('OPERADOR', 'TRANSPORTISTA')")
    @GetMapping("/estado/{idEstado}")
    public ResponseEntity<List<CamionDTO>> listarPorEstado(@PathVariable Integer idEstado) {
        return ResponseEntity.ok(camionService.listarPorEstado(idEstado));
    }

    @Operation(summary = "Crear un nuevo camión", 
               description = "Registra un nuevo camión en el sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Camión creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o dominio duplicado")
    })
    @PreAuthorize("hasRole('OPERADOR')")
    @PostMapping
    public ResponseEntity<CamionDTO> crear(@Valid @RequestBody CamionCrearDTO camionDTO) {
        CamionDTO creado = camionService.crear(camionDTO);
        return ResponseEntity
                .created(URI.create("/camiones/" + creado.getIdCamion()))
                .body(creado);
    }

    @Operation(summary = "Actualizar un camión existente", 
               description = "Modifica los datos de un camión existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Camión actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Camión no encontrado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PreAuthorize("hasRole('OPERADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<CamionDTO> actualizar(@PathVariable UUID id,
                                                @Valid @RequestBody CamionActualizarDTO datos) {
        return camionService.actualizar(id, datos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar un camión", 
               description = "Elimina un camión del sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Camión eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Camión no encontrado")
    })
    @PreAuthorize("hasRole('OPERADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        camionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
