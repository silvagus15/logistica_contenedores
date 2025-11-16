package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RutaRepository extends JpaRepository<Ruta, UUID> {

    List<Ruta> findByIdSolicitud(UUID idSolicitud);
}
