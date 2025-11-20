package ar.edu.logistica.mslogistica.repository;

import ar.edu.logistica.mslogistica.entity.Deposito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DepositoRepository extends JpaRepository<Deposito, UUID> {
}
