package ar.edu.logistica.mscontenedores.controller;

import ar.edu.logistica.mscontenedores.entity.Contenedor;
import ar.edu.logistica.mscontenedores.service.ContenedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/contenedores")
@RequiredArgsConstructor
public class ContenedorController {

    private final ContenedorService contenedorService;

    @GetMapping
    public List<Contenedor> listar() {
        return contenedorService.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contenedor> obtenerPorId(@PathVariable String id) {
        return contenedorService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/cliente/{idCliente}")
    public List<Contenedor> listarPorCliente(@PathVariable UUID idCliente) {
        return contenedorService.listarPorCliente(idCliente);
    }

    @GetMapping("/estado/{idEstado}")
    public List<Contenedor> listarPorEstado(@PathVariable Integer idEstado) {
        return contenedorService.listarPorEstado(idEstado);
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody Contenedor contenedor) {
        try {
            Contenedor creado = contenedorService.crear(contenedor);
            return ResponseEntity.created(URI.create("/contenedores/" + creado.getIdContenedor()))
                    .body(creado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable String id, @Valid @RequestBody Contenedor contenedor) {
        return contenedorService.actualizar(id, contenedor)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        contenedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
