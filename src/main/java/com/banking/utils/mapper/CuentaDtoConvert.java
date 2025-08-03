package com.banking.utils.mapper;

import com.banking.dto.cuenta.CuentaRequestDto;
import com.banking.dto.cuenta.CuentaResponseDto;
import com.banking.models.Cuenta;

public class CuentaDtoConvert {
    public static CuentaResponseDto convertToResponseDto(Cuenta cuenta){
        CuentaResponseDto cuentaResponseDTO = new CuentaResponseDto();
        cuentaResponseDTO.setId(cuenta.getId());
        cuentaResponseDTO.setNumeroCuenta(cuenta.getNumeroCuenta());
        cuentaResponseDTO.setTipoCuenta(cuenta.getTipoCuenta());
        cuentaResponseDTO.setEstado(cuenta.getEstado());
        cuentaResponseDTO.setSaldoInicial(cuenta.getSaldoInicial());
        
        if (cuenta.getCliente() != null) {
            cuentaResponseDTO.setClienteId(cuenta.getCliente().getClienteId());
            cuentaResponseDTO.setNombreCliente(cuenta.getCliente().getNombre());
        }
        
        return cuentaResponseDTO;
    }

    public static Cuenta convertToEntity(CuentaRequestDto dto) {
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setEstado(dto.getEstado());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        return cuenta;
    }
}
