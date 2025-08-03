package com.banking.dto.movimiento;

import lombok.Getter;
import lombok.Setter;

import java.math.BigInteger;

@Getter
@Setter
public class MovimientoRequestDto {
    private String tipoMovimiento;
    private BigInteger valor;
    private BigInteger numeroCuenta;
}