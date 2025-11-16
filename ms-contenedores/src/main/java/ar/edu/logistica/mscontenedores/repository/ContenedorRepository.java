package ar.edu.logistica.mscontenedores.repository;

import ar.edu.logistica.mscontenedores.entity.Contenedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ContenedorRepository extends JpaRepository<Contenedor, String> {

    boolean existsByIdContenedor(String idContenedor);

    List<Contenedor> findByIdCliente(UUID idCliente);

    List<Contenedor> findByIdEstado(Integer idEstado);
}
