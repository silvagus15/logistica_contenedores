package ar.edu.logistica.mscamiones.service;

import ar.edu.logistica.mscamiones.dto.CamionActualizarDTO;
import ar.edu.logistica.mscamiones.dto.CamionCrearDTO;
import ar.edu.logistica.mscamiones.dto.CamionDTO;
import ar.edu.logistica.mscamiones.entity.Camion;
import ar.edu.logistica.mscamiones.mapper.CamionMapper;
import ar.edu.logistica.mscamiones.repository.CamionRepository;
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
public class CamionService {

    private static final Logger logger = LoggerFactory.getLogger(CamionService.class);

    private final CamionRepository camionRepository;
    private final CamionMapper camionMapper;

    @Transactional(readOnly = true)
    public List<CamionDTO> listarTodos() {
        logger.info("Listando todos los camiones");
        return camionRepository.findAll()
                .stream()
                .map(camionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<CamionDTO> buscarPorId(UUID idCamion) {
        logger.info("Buscando camión por ID: {}", idCamion);
        return camionRepository.findById(idCamion)
                .map(camionMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Optional<CamionDTO> buscarPorDominio(String dominio) {
        logger.info("Buscando camión por dominio: {}", dominio);
        return camionRepository.findByDominio(dominio)
                .map(camionMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<CamionDTO> listarPorEstado(Integer idEstado) {
        logger.info("Listando camiones con estado: {}", idEstado);
        return camionRepository.findByIdEstado(idEstado)
                .stream()
                .map(camionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CamionDTO crear(CamionCrearDTO dto) {
        logger.info("Creando nuevo camión con dominio: {}", dto.getDominio());
        
        if (camionRepository.existsByDominio(dto.getDominio())) {
            logger.error("Intento de crear camión con dominio duplicado: {}", dto.getDominio());
            throw new IllegalArgumentException(
                    "Ya existe un camión con el dominio " + dto.getDominio()
            );
        }

        Camion camion = camionMapper.toEntity(dto);
        Camion guardado = camionRepository.save(camion);
        
        logger.info("Camión creado exitosamente con ID: {}", guardado.getIdCamion());
        return camionMapper.toDTO(guardado);
    }

    @Transactional
    public Optional<CamionDTO> actualizar(UUID idCamion, CamionActualizarDTO dto) {
        logger.info("Actualizando camión con ID: {}", idCamion);
        
        return camionRepository.findById(idCamion).map(existente -> {

            if (!existente.getDominio().equals(dto.getDominio())
                    && camionRepository.existsByDominio(dto.getDominio())) {
                logger.error("Intento de actualizar con dominio duplicado: {}", dto.getDominio());
                throw new IllegalArgumentException(
                        "Ya existe un camión con el dominio " + dto.getDominio()
                );
            }

            camionMapper.updateEntity(existente, dto);
            Camion actualizado = camionRepository.save(existente);
            
            logger.info("Camión actualizado exitosamente: {}", idCamion);
            return camionMapper.toDTO(actualizado);
        });
    }

    @Transactional
    public void eliminar(UUID idCamion) {
        logger.info("Eliminando camión con ID: {}", idCamion);
        camionRepository.deleteById(idCamion);
        logger.info("Camión eliminado exitosamente: {}", idCamion);
    }
}
