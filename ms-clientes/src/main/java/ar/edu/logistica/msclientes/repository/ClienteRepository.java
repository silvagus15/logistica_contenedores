package ar.edu.logistica.msclientes.repository;

import ar.edu.logistica.msclientes.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    boolean existsByDocumento(String documento);

    Optional<Cliente> findByDocumento(String documento);
}
