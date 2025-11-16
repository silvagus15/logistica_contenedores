package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Tramo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TramoRepository extends JpaRepository<Tramo, UUID> {

    List<Tramo> findByIdRutaOrderByOrdenAsc(UUID idRuta);

    List<Tramo> findByIdCamion(UUID idCamion);
}
