package com.banking.dto.cuenta;

import lombok.Getter;
import lombok.Setter;

import java.math.BigInteger;

@Getter
@Setter
public class CuentaResponseDto {
    private Long id;
    private BigInteger numeroCuenta;
    private String tipoCuenta;
    private Double saldoInicial;
    private String estado;
    private Long clienteId;
    private String nombreCliente;
}
