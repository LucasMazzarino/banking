package com.banking.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
public class Cliente extends Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long clienteId;
    private String contrasenia;
    private Boolean estado;
    
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cuenta> cuentas;

    public Cliente(String nombre, String genero, Integer edad, String identificacion, String direccion, String telefono, Long clienteId, String contrasenia, Boolean estado, List<Cuenta> cuentas) {
        super(nombre, genero, edad, identificacion, direccion, telefono);
        this.clienteId = clienteId;
        this.contrasenia = contrasenia;
        this.estado = estado;
        this.cuentas = cuentas;
    }

    public Cliente(Long clienteId, String contrasenia, Boolean estado, List<Cuenta> cuentas) {
        this.clienteId = clienteId;
        this.contrasenia = contrasenia;
        this.estado = estado;
        this.cuentas = cuentas;
    }

    public Cliente() {
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
    
    public List<Cuenta> getCuentas() {
        return cuentas;
    }

    public void setCuentas(List<Cuenta> cuentas) {
        this.cuentas = cuentas;
    }
}
