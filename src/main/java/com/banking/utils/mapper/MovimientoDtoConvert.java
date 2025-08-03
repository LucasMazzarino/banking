package com.banking.utils.mapper;

import com.banking.dto.movimiento.MovimientoRequestDto;
import com.banking.dto.movimiento.MovimientoResponseDto;
import com.banking.models.Movimiento;

public class MovimientoDtoConvert {
    public static MovimientoResponseDto convertToResponseDto(Movimiento movimiento) {
        MovimientoResponseDto dto = new MovimientoResponseDto();
        dto.setId(movimiento.getId());
        dto.setFecha(movimiento.getFecha());
        dto.setTipoMovimiento(movimiento.getTipoMovimiento());
        dto.setValor(movimiento.getValor());
        dto.setSaldo(movimiento.getSaldo());
        
        // Agregar información de la cuenta
        if (movimiento.getCuenta() != null) {
            dto.setCuentaId(movimiento.getCuenta().getId());
            dto.setNumeroCuenta(movimiento.getCuenta().getNumeroCuenta().toString());
        }
        
        return dto;
    }

    public static Movimiento convertToEntity(MovimientoRequestDto dto) {
        Movimiento movimiento = new Movimiento();
        movimiento.setTipoMovimiento(dto.getTipoMovimiento());
        movimiento.setValor(dto.getValor());
        return movimiento;
    }
}