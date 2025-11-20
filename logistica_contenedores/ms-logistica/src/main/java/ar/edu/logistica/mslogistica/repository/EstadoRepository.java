package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Estado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstadoRepository extends JpaRepository<Estado, Integer> {

    Estado findByAmbitoAndNombre(String ambito, String nombre);
}
