package ar.edu.logistica.msclientes.service;

import ar.edu.logistica.msclientes.entity.Cliente;
import ar.edu.logistica.msclientes.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(UUID id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorDocumento(String documento) {
        return clienteRepository.findByDocumento(documento);
    }

    public Cliente crear(Cliente cliente) {
        if (clienteRepository.existsByDocumento(cliente.getDocumento())) {
            throw new IllegalArgumentException("Ya existe un cliente con ese documento");
        }

        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> actualizar(UUID id, Cliente datos) {
        return clienteRepository.findById(id).map(existente -> {
            existente.setNombre(datos.getNombre());
            existente.setDocumento(datos.getDocumento());
            existente.setTelefono(datos.getTelefono());
            existente.setEmail(datos.getEmail());
            return clienteRepository.save(existente);
        });
    }

    public void eliminar(UUID id) {
        clienteRepository.deleteById(id);
    }
}
