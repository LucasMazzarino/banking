package com.banking.services;

import com.banking.exceptions.SaldoInsuficienteException;
import com.banking.models.Cuenta;
import com.banking.models.Movimiento;
import com.banking.repositories.CuentaRepository;
import com.banking.repositories.MovimientoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class MovimientoServices {


    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Autowired
    public MovimientoServices(MovimientoRepository movimientoRepository, CuentaRepository cuentaRepository) {
        this.movimientoRepository = movimientoRepository;
        this.cuentaRepository = cuentaRepository;
    }

    @Transactional
    public Movimiento addMovimiento(Movimiento movimiento, BigInteger numeroCuenta) {
        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        if (!"True".equalsIgnoreCase(cuenta.getEstado())) {
            throw new RuntimeException("La cuenta no está activa");
        }
        movimiento.setFecha(new Date());
        Double saldoActual = cuenta.getSaldoInicial();
        Double nuevoSaldo = saldoActual + movimiento.getValor().doubleValue();
        if (nuevoSaldo < 0) {
            throw new SaldoInsuficienteException("Saldo no disponible");
        }
        cuenta.setSaldoInicial(nuevoSaldo);
        movimiento.setSaldo(BigInteger.valueOf(nuevoSaldo.longValue()));
        movimiento.setCuenta(cuenta);

        cuentaRepository.save(cuenta);

        return movimientoRepository.save(movimiento);
    }

    public Movimiento addMovimiento(Movimiento movimiento) {
        return movimientoRepository.save(movimiento);
    }

    public Optional<Movimiento> getMovimiento(Long id) {
        return movimientoRepository.findById(id);
    }

    public List<Movimiento> getMovimientos() {
        return movimientoRepository.findAll();
    }

    public Movimiento updateMovimiento(Long id, Movimiento movimiento) {
        return movimientoRepository.findById(id).map(movimientoExistente -> {
            movimientoExistente.setFecha(movimiento.getFecha());
            movimientoExistente.setTipoMovimiento(movimiento.getTipoMovimiento());
            movimientoExistente.setValor(movimiento.getValor());
            movimientoExistente.setSaldo(movimiento.getSaldo());
            return movimientoRepository.save(movimientoExistente);
        }).orElseThrow(() -> new RuntimeException("Movimiento con id " + id + " no se pudo actualizar"));
    }

    public void deleteMovimiento(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Movimiento con el id " + id + " no se encontró"));
        movimiento.setActivo(false);
        movimiento.setDeletedAt(new Date());
        movimientoRepository.save(movimiento);
    }

    public List<Movimiento> getMovimientosByCuenta(Long cuentaId) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));
        return movimientoRepository.findByCuenta(cuenta);
    }

    public Double getSaldoCuenta(Long cuentaId) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));
        return cuenta.getSaldoInicial();
    }

    public boolean tieneSaldoSuficiente(Long cuentaId, Double monto) {
        Cuenta cuenta = cuentaRepository.findById(cuentaId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));
        return cuenta.getSaldoInicial() + monto >= 0;
    }
}