package com.banking.repositories;

import com.banking.models.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

@Repository
public interface CuentaRepository extends JpaRepository<Cuenta, Long> {
    List<Cuenta> findByClienteClienteId(Long clienteId);
    Optional<Cuenta> findByNumeroCuenta(BigInteger numeroCuenta);
}
