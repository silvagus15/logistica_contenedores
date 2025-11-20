package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Ruta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RutaRepository extends JpaRepository<Ruta, UUID> {

    List<Ruta> findByIdSolicitud(UUID idSolicitud);
    
    @Query("SELECT r FROM Ruta r WHERE r.idSolicitud = :idSolicitud ORDER BY r.idRuta DESC LIMIT 1")
    Optional<Ruta> findFirstByIdSolicitud(UUID idSolicitud);
}
