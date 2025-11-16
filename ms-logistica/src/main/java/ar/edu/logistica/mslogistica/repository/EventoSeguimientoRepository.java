package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.EventoSeguimiento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventoSeguimientoRepository extends JpaRepository<EventoSeguimiento, UUID> {

    List<EventoSeguimiento> findByIdSolicitudOrderByFechaHoraAsc(UUID idSolicitud);

    List<EventoSeguimiento> findByIdSolicitudAndIdEstadoOrderByFechaHoraAsc(UUID idSolicitud, Integer idEstado);
}
