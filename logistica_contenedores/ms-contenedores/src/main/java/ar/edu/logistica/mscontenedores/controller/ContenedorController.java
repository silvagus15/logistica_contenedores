package ar.edu.logistica.mscontenedores.controller;

import ar.edu.logistica.mscontenedores.dto.ContenedorActualizarDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorCrearDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorDTO;
import ar.edu.logistica.mscontenedores.service.ContenedorService;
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
@RequestMapping("/contenedores")
@RequiredArgsConstructor
@Tag(name = "Contenedores", description = "API para la gestión de contenedores")
public class ContenedorController {

    private final ContenedorService contenedorService;

    @Operation(summary = "Listar todos los contenedores", 
               description = "Obtiene la lista completa de contenedores registrados")
    @ApiResponse(responseCode = "200", description = "Lista de contenedores obtenida exitosamente")
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping
    public ResponseEntity<List<ContenedorDTO>> listar() {
        return ResponseEntity.ok(contenedorService.listarTodos());
    }

    @Operation(summary = "Obtener contenedor por ID", 
               description = "Busca un contenedor específico por su identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contenedor encontrado"),
        @ApiResponse(responseCode = "404", description = "Contenedor no encontrado")
    })
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping("/{id}")
    public ResponseEntity<ContenedorDTO> obtenerPorId(@PathVariable String id) {
        return contenedorService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar contenedores por cliente", 
               description = "Obtiene todos los contenedores de un cliente específico")
    @ApiResponse(responseCode = "200", description = "Lista de contenedores obtenida exitosamente")
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE')")
    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<List<ContenedorDTO>> listarPorCliente(@PathVariable UUID idCliente) {
        return ResponseEntity.ok(contenedorService.listarPorCliente(idCliente));
    }

    @Operation(summary = "Listar contenedores por estado", 
               description = "Obtiene todos los contenedores filtrados por su estado")
    @ApiResponse(responseCode = "200", description = "Lista de contenedores obtenida exitosamente")
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE', 'TRANSPORTISTA')")
    @GetMapping("/estado/{idEstado}")
    public ResponseEntity<List<ContenedorDTO>> listarPorEstado(@PathVariable Integer idEstado) {
        return ResponseEntity.ok(contenedorService.listarPorEstado(idEstado));
    }

    @Operation(summary = "Crear un nuevo contenedor", 
               description = "Registra un nuevo contenedor en el sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Contenedor creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o ID duplicado")
    })
    @PreAuthorize("hasAnyRole('OPERADOR', 'CLIENTE')")
    @PostMapping
    public ResponseEntity<ContenedorDTO> crear(@Valid @RequestBody ContenedorCrearDTO contenedorDTO) {
        ContenedorDTO creado = contenedorService.crear(contenedorDTO);
        return ResponseEntity.created(URI.create("/contenedores/" + creado.getIdContenedor()))
                .body(creado);
    }

    @Operation(summary = "Actualizar un contenedor existente", 
               description = "Modifica los datos de un contenedor existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Contenedor actualizado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Contenedor no encontrado"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PreAuthorize("hasRole('OPERADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<ContenedorDTO> actualizar(@PathVariable String id, 
                                                    @Valid @RequestBody ContenedorActualizarDTO contenedor) {
        return contenedorService.actualizar(id, contenedor)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar un contenedor", 
               description = "Elimina un contenedor del sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Contenedor eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Contenedor no encontrado")
    })
    @PreAuthorize("hasRole('OPERADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        contenedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
