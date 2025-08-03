package com.banking.dto.movimiento;

import lombok.Getter;
import lombok.Setter;

import java.math.BigInteger;
import java.util.Date;

@Getter
@Setter
public class MovimientoResponseDto {
    private Long id;
    private Date fecha;
    private String tipoMovimiento;
    private BigInteger valor;
    private BigInteger saldo;
    private Long cuentaId;
    private String numeroCuenta;
}