package com.banking.services;

import com.banking.models.Cuenta;
import com.banking.models.Cliente;
import com.banking.repositories.CuentaRepository;
import com.banking.repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CuentaServices {

    private final CuentaRepository cuentaRepository;
    private final ClienteRepository clienteRepository;

    @Autowired
    public CuentaServices(CuentaRepository cuentaRepository, ClienteRepository clienteRepository){
        this.cuentaRepository = cuentaRepository;
        this.clienteRepository = clienteRepository;
    }

    public Cuenta addCuenta(Cuenta cuenta, Long clienteId){
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Cliente con id " + clienteId + " no encontrado"));
        
        cuenta.setCliente(cliente);
        return cuentaRepository.save(cuenta);
    }

    public Optional<Cuenta> getCuenta(Long id){
        return cuentaRepository.findById(id);
    }

    public List<Cuenta> getCuentas(){
        return cuentaRepository.findAll();
    }
    
    public List<Cuenta> getCuentasByCliente(Long clienteId){
        return cuentaRepository.findByClienteClienteId(clienteId);
    }

    public Cuenta updateCuenta(Long id, Cuenta cuenta){
        return cuentaRepository.findById(id).map(cuentaExistente -> {
            cuentaExistente.setNumeroCuenta(cuenta.getNumeroCuenta());
            cuentaExistente.setTipoCuenta(cuenta.getTipoCuenta());
            cuentaExistente.setEstado(cuenta.getEstado());
            cuentaExistente.setSaldoInicial(cuenta.getSaldoInicial());
            return cuentaRepository.save(cuentaExistente);
        }).orElseThrow(() -> {
            return new RuntimeException("Cuenta con id " + id + " no se pudo actualizar");
        });
    }

    public void deleteCuenta(Long id){
        Cuenta cuenta = cuentaRepository.findById(id).orElseThrow(() -> new RuntimeException("Cuenta con el id " + id + " no se encontro"));
        cuentaRepository.deleteById(id);
    }
}
