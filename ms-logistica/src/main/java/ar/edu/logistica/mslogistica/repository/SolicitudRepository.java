package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitudRepository extends JpaRepository<Solicitud, UUID> {

    Optional<Solicitud> findByNumero(String numero);

    List<Solicitud> findByIdContenedor(String idContenedor);
    
    List<Solicitud> findByIdEstadoIn(List<Integer> estados);
}
