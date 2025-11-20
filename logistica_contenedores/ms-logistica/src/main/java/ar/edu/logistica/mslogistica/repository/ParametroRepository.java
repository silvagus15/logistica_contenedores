package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Parametro;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroRepository extends JpaRepository<Parametro, Integer> {

    Parametro findByClave(String clave);
}
