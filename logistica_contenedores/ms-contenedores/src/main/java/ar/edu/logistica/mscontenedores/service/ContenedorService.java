package ar.edu.logistica.mscontenedores.service;

import ar.edu.logistica.mscontenedores.dto.ContenedorActualizarDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorCrearDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorDTO;
import ar.edu.logistica.mscontenedores.entity.Contenedor;
import ar.edu.logistica.mscontenedores.mapper.ContenedorMapper;
import ar.edu.logistica.mscontenedores.repository.ContenedorRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContenedorService {

    private static final Logger logger = LoggerFactory.getLogger(ContenedorService.class);

    private final ContenedorRepository contenedorRepository;
    private final ContenedorMapper contenedorMapper;

    @Transactional(readOnly = true)
    public List<ContenedorDTO> listarTodos() {
        logger.info("Listando todos los contenedores");
        return contenedorRepository.findAll()
                .stream()
                .map(contenedorMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ContenedorDTO> buscarPorId(String idContenedor) {
        logger.info("Buscando contenedor por ID: {}", idContenedor);
        return contenedorRepository.findById(idContenedor)
                .map(contenedorMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<ContenedorDTO> listarPorCliente(UUID idCliente) {
        logger.info("Listando contenedores del cliente: {}", idCliente);
        return contenedorRepository.findByIdCliente(idCliente)
                .stream()
                .map(contenedorMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ContenedorDTO> listarPorEstado(Integer idEstado) {
        logger.info("Listando contenedores con estado: {}", idEstado);
        return contenedorRepository.findByIdEstado(idEstado)
                .stream()
                .map(contenedorMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ContenedorDTO crear(ContenedorCrearDTO dto) {
        logger.info("Creando nuevo contenedor con ID: {}", dto.getIdContenedor());
        
        if (contenedorRepository.existsByIdContenedor(dto.getIdContenedor())) {
            logger.error("Intento de crear contenedor con ID duplicado: {}", dto.getIdContenedor());
            throw new IllegalArgumentException("Ya existe un contenedor con ese ID");
        }
        
        Contenedor contenedor = contenedorMapper.toEntity(dto);
        Contenedor guardado = contenedorRepository.save(contenedor);
        
        logger.info("Contenedor creado exitosamente: {}", guardado.getIdContenedor());
        return contenedorMapper.toDTO(guardado);
    }

    @Transactional
    public Optional<ContenedorDTO> actualizar(String id, ContenedorActualizarDTO dto) {
        logger.info("Actualizando contenedor con ID: {}", id);
        
        return contenedorRepository.findById(id).map(existente -> {
            contenedorMapper.updateEntity(existente, dto);
            Contenedor actualizado = contenedorRepository.save(existente);
            
            logger.info("Contenedor actualizado exitosamente: {}", id);
            return contenedorMapper.toDTO(actualizado);
        });
    }

    @Transactional
    public void eliminar(String id) {
        logger.info("Eliminando contenedor con ID: {}", id);
        contenedorRepository.deleteById(id);
        logger.info("Contenedor eliminado exitosamente: {}", id);
    }
}
