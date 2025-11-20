package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UbicacionRepository extends JpaRepository<Ubicacion, UUID> {
}
