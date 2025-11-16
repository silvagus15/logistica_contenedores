package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CiudadRepository extends JpaRepository<Ciudad, UUID> {
}
