package com.banking.dto.cliente;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequestDto {
    private String nombre;
    private String genero;
    private Integer edad;
    private String identificacion;
    private String direccion;
    private String telefono;

    // Campos propios de Cliente
    private String contrasenia;
    private Boolean estado;
}
