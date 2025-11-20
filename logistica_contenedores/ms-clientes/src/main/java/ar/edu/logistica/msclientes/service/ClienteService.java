package ar.edu.logistica.msclientes.service;

import ar.edu.logistica.msclientes.dto.ClienteActualizarDTO;
import ar.edu.logistica.msclientes.dto.ClienteCrearDTO;
import ar.edu.logistica.msclientes.dto.ClienteDTO;
import ar.edu.logistica.msclientes.entity.Cliente;
import ar.edu.logistica.msclientes.mapper.ClienteMapper;
import ar.edu.logistica.msclientes.repository.ClienteRepository;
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
public class ClienteService {

    private static final Logger logger = LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    @Transactional(readOnly = true)
    public List<ClienteDTO> listarTodos() {
        logger.info("Listando todos los clientes");
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ClienteDTO> buscarPorId(UUID id) {
        logger.info("Buscando cliente por ID: {}", id);
        return clienteRepository.findById(id)
                .map(clienteMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public Optional<ClienteDTO> buscarPorDocumento(String documento) {
        logger.info("Buscando cliente por documento: {}", documento);
        return clienteRepository.findByDocumento(documento)
                .map(clienteMapper::toDTO);
    }

    @Transactional
    public ClienteDTO crear(ClienteCrearDTO dto) {
        logger.info("Creando nuevo cliente con documento: {}", dto.getDocumento());
        
        if (clienteRepository.existsByDocumento(dto.getDocumento())) {
            logger.error("Intento de crear cliente con documento duplicado: {}", dto.getDocumento());
            throw new IllegalArgumentException("Ya existe un cliente con ese documento");
        }

        Cliente cliente = clienteMapper.toEntity(dto);
        Cliente guardado = clienteRepository.save(cliente);
        
        logger.info("Cliente creado exitosamente con ID: {}", guardado.getIdCliente());
        return clienteMapper.toDTO(guardado);
    }

    @Transactional
    public Optional<ClienteDTO> actualizar(UUID id, ClienteActualizarDTO dto) {
        logger.info("Actualizando cliente con ID: {}", id);
        
        return clienteRepository.findById(id).map(existente -> {
            clienteMapper.updateEntity(existente, dto);
            Cliente actualizado = clienteRepository.save(existente);
            
            logger.info("Cliente actualizado exitosamente: {}", id);
            return clienteMapper.toDTO(actualizado);
        });
    }

    @Transactional
    public void eliminar(UUID id) {
        logger.info("Eliminando cliente con ID: {}", id);
        clienteRepository.deleteById(id);
        logger.info("Cliente eliminado exitosamente: {}", id);
    }
}
