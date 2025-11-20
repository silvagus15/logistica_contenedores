package ar.edu.logistica.msclientes.mapper;

import ar.edu.logistica.msclientes.dto.ClienteActualizarDTO;
import ar.edu.logistica.msclientes.dto.ClienteCrearDTO;
import ar.edu.logistica.msclientes.dto.ClienteDTO;
import ar.edu.logistica.msclientes.entity.Cliente;
import org.springframework.stereotype.Component;

/**
 * Mapper para convertir entre entidades Cliente y sus DTOs.
 * Mantiene la separación entre la capa de persistencia y la capa web.
 */
@Component
public class ClienteMapper {

    /**
     * Convierte una entidad Cliente a un DTO de respuesta.
     */
    public ClienteDTO toDTO(Cliente cliente) {
        if (cliente == null) {
            return null;
        }
        return ClienteDTO.builder()
                .idCliente(cliente.getIdCliente())
                .nombre(cliente.getNombre())
                .documento(cliente.getDocumento())
                .telefono(cliente.getTelefono())
                .email(cliente.getEmail())
                .build();
    }

    /**
     * Convierte un DTO de creación a una entidad Cliente.
     */
    public Cliente toEntity(ClienteCrearDTO dto) {
        if (dto == null) {
            return null;
        }
        return Cliente.builder()
                .nombre(dto.getNombre())
                .documento(dto.getDocumento())
                .telefono(dto.getTelefono())
                .email(dto.getEmail())
                .build();
    }

    /**
     * Actualiza una entidad Cliente existente con los datos de un DTO de actualización.
     */
    public void updateEntity(Cliente cliente, ClienteActualizarDTO dto) {
        if (cliente == null || dto == null) {
            return;
        }
        cliente.setNombre(dto.getNombre());
        cliente.setDocumento(dto.getDocumento());
        cliente.setTelefono(dto.getTelefono());
        cliente.setEmail(dto.getEmail());
    }
}
