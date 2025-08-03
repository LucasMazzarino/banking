package com.banking.repositories;

import com.banking.models.Cuenta;
import com.banking.models.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    
    /**
     * Busca todos los movimientos de una cuenta específica
     */
    List<Movimiento> findByCuenta(Cuenta cuenta);
    
    /**
     * Busca todos los movimientos de una cuenta por su ID
     */
    List<Movimiento> findByCuentaId(Long cuentaId);
}
