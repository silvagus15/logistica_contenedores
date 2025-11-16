package ar.edu.logistica.mscontenedores.service;

import ar.edu.logistica.mscontenedores.entity.Contenedor;
import ar.edu.logistica.mscontenedores.repository.ContenedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContenedorService {

    private final ContenedorRepository contenedorRepository;

    public List<Contenedor> listarTodos() {
        return contenedorRepository.findAll();
    }

    public Optional<Contenedor> buscarPorId(String idContenedor) {
        return contenedorRepository.findById(idContenedor);
    }

    public List<Contenedor> listarPorCliente(UUID idCliente) {
        return contenedorRepository.findByIdCliente(idCliente);
    }

    public List<Contenedor> listarPorEstado(Integer idEstado) {
        return contenedorRepository.findByIdEstado(idEstado);
    }

    public Contenedor crear(Contenedor contenedor) {
        if (contenedorRepository.existsByIdContenedor(contenedor.getIdContenedor())) {
            throw new IllegalArgumentException("Ya existe un contenedor con ese ID");
        }
        return contenedorRepository.save(contenedor);
    }

    public Optional<Contenedor> actualizar(String id, Contenedor datos) {
        return contenedorRepository.findById(id).map(existente -> {
            existente.setIdCliente(datos.getIdCliente());
            existente.setPesoKg(datos.getPesoKg());
            existente.setAltoM(datos.getAltoM());
            existente.setAnchoM(datos.getAnchoM());
            existente.setLargoM(datos.getLargoM());
            existente.setVolumenM3(datos.getVolumenM3());
            existente.setIdEstado(datos.getIdEstado());

            return contenedorRepository.save(existente);
        });
    }

    public void eliminar(String id) {
        contenedorRepository.deleteById(id);
    }
}
