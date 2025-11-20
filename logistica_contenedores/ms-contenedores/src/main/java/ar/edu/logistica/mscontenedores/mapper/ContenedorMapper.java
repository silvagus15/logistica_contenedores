package ar.edu.logistica.mscontenedores.mapper;

import ar.edu.logistica.mscontenedores.dto.ContenedorActualizarDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorCrearDTO;
import ar.edu.logistica.mscontenedores.dto.ContenedorDTO;
import ar.edu.logistica.mscontenedores.entity.Contenedor;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre entidades Contenedor y sus DTOs.
 * Mantiene la separación entre la capa de persistencia y la capa web.
 */
@Component
public class ContenedorMapper {

    /**
     * Convierte una entidad Contenedor a un DTO de respuesta.
     */
    public ContenedorDTO toDTO(Contenedor contenedor) {
        if (contenedor == null) {
            return null;
        }
        return ContenedorDTO.builder()
                .idContenedor(contenedor.getIdContenedor())
                .idCliente(contenedor.getIdCliente())
                .pesoKg(contenedor.getPesoKg())
                .altoM(contenedor.getAltoM())
                .anchoM(contenedor.getAnchoM())
                .largoM(contenedor.getLargoM())
                .volumenM3(contenedor.getVolumenM3())
                .idEstado(contenedor.getIdEstado())
                .build();
    }

    /**
     * Convierte un DTO de creación a una entidad Contenedor.
     */
    public Contenedor toEntity(ContenedorCrearDTO dto) {
        if (dto == null) {
            return null;
        }
        return Contenedor.builder()
                .idContenedor(dto.getIdContenedor())
                .idCliente(dto.getIdCliente())
                .pesoKg(dto.getPesoKg())
                .altoM(dto.getAltoM())
                .anchoM(dto.getAnchoM())
                .largoM(dto.getLargoM())
                .volumenM3(dto.getVolumenM3())
                .idEstado(dto.getIdEstado())
                .build();
    }

    /**
     * Actualiza una entidad Contenedor existente con los datos de un DTO de actualización.
     */
    public void updateEntity(Contenedor contenedor, ContenedorActualizarDTO dto) {
        if (contenedor == null || dto == null) {
            return;
        }
        contenedor.setIdCliente(dto.getIdCliente());
        contenedor.setPesoKg(dto.getPesoKg());
        contenedor.setAltoM(dto.getAltoM());
        contenedor.setAnchoM(dto.getAnchoM());
        contenedor.setLargoM(dto.getLargoM());
        contenedor.setVolumenM3(dto.getVolumenM3());
        contenedor.setIdEstado(dto.getIdEstado());
    }
}
