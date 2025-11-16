package ar.edu.logistica.mscamiones.repository;

import ar.edu.logistica.mscamiones.entity.Camion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CamionRepository extends JpaRepository<Camion, UUID> {

    Optional<Camion> findByDominio(String dominio);

    boolean existsByDominio(String dominio);

    List<Camion> findByIdEstado(Integer idEstado);
}
