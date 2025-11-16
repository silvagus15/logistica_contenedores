package ar.edu.logistica.mscamiones.controller;

import ar.edu.logistica.mscamiones.entity.Camion;
import ar.edu.logistica.mscamiones.service.CamionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/camiones")
@RequiredArgsConstructor
public class CamionController {

    private final CamionService camionService;

    // GET /camiones
    @GetMapping
    public List<Camion> listarTodos() {
        return camionService.listarTodos();
    }

    // GET /camiones/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Camion> obtenerPorId(@PathVariable UUID id) {
        return camionService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /camiones/dominio/{dominio}
    @GetMapping("/dominio/{dominio}")
    public ResponseEntity<Camion> obtenerPorDominio(@PathVariable String dominio) {
        return camionService.buscarPorDominio(dominio)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /camiones/estado/{idEstado}
    @GetMapping("/estado/{idEstado}")
    public List<Camion> listarPorEstado(@PathVariable Integer idEstado) {
        return camionService.listarPorEstado(idEstado);
    }

    // POST /camiones
    @PostMapping
    public ResponseEntity<Camion> crear(@Valid @RequestBody Camion camion) {
        Camion creado = camionService.crear(camion);
        return ResponseEntity
                .created(URI.create("/camiones/" + creado.getIdCamion()))
                .body(creado);
    }

    // PUT /camiones/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Camion> actualizar(@PathVariable UUID id,
                                             @Valid @RequestBody Camion datos) {
        return camionService.actualizar(id, datos)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /camiones/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        camionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
