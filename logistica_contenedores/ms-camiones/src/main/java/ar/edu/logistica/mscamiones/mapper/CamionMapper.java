package ar.edu.logistica.mscamiones.mapper;

import ar.edu.logistica.mscamiones.dto.CamionActualizarDTO;
import ar.edu.logistica.mscamiones.dto.CamionCrearDTO;
import ar.edu.logistica.mscamiones.dto.CamionDTO;
import ar.edu.logistica.mscamiones.entity.Camion;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre entidades Camion y sus DTOs.
 * Mantiene la separación entre la capa de persistencia y la capa web.
 */
@Component
public class CamionMapper {

    /**
     * Convierte una entidad Camion a un DTO de respuesta.
     */
    public CamionDTO toDTO(Camion camion) {
        if (camion == null) {
            return null;
        }
        return CamionDTO.builder()
                .idCamion(camion.getIdCamion())
                .dominio(camion.getDominio())
                .nombreTransportista(camion.getNombreTransportista())
                .telefonoTransportista(camion.getTelefonoTransportista())
                .capacidadPesoKg(camion.getCapacidadPesoKg())
                .capacidadVolumenM3(camion.getCapacidadVolumenM3())
                .consumoLitrosKm(camion.getConsumoLitrosKm())
                .costoTrasladoKm(camion.getCostoTrasladoKm())
                .idEstado(camion.getIdEstado())
                .build();
    }

    /**
     * Convierte un DTO de creación a una entidad Camion.
     */
    public Camion toEntity(CamionCrearDTO dto) {
        if (dto == null) {
            return null;
        }
        return Camion.builder()
                .dominio(dto.getDominio())
                .nombreTransportista(dto.getNombreTransportista())
                .telefonoTransportista(dto.getTelefonoTransportista())
                .capacidadPesoKg(dto.getCapacidadPesoKg())
                .capacidadVolumenM3(dto.getCapacidadVolumenM3())
                .consumoLitrosKm(dto.getConsumoLitrosKm())
                .costoTrasladoKm(dto.getCostoTrasladoKm())
                .idEstado(dto.getIdEstado())
                .build();
    }

    /**
     * Actualiza una entidad Camion existente con los datos de un DTO de actualización.
     */
    public void updateEntity(Camion camion, CamionActualizarDTO dto) {
        if (camion == null || dto == null) {
            return;
        }
        camion.setDominio(dto.getDominio());
        camion.setNombreTransportista(dto.getNombreTransportista());
        camion.setTelefonoTransportista(dto.getTelefonoTransportista());
        camion.setCapacidadPesoKg(dto.getCapacidadPesoKg());
        camion.setCapacidadVolumenM3(dto.getCapacidadVolumenM3());
        camion.setConsumoLitrosKm(dto.getConsumoLitrosKm());
        camion.setCostoTrasladoKm(dto.getCostoTrasladoKm());
        camion.setIdEstado(dto.getIdEstado());
    }
}
