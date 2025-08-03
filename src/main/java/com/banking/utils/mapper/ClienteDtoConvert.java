package com.banking.utils.mapper;

import com.banking.dto.cliente.ClienteRequestDto;
import com.banking.dto.cliente.ClienteResponseDto;
import com.banking.models.Cliente;

public class ClienteDtoConvert {
    public static ClienteResponseDto convertToResponseDto(Cliente cliente) {
        ClienteResponseDto dto = new ClienteResponseDto();
        dto.setClienteId(cliente.getClienteId());
        dto.setId(cliente.getClienteId());
        dto.setNombre(cliente.getNombre());
        dto.setGenero(cliente.getGenero());
        dto.setEdad(cliente.getEdad());
        dto.setIdentificacion(cliente.getIdentificacion());
        dto.setDireccion(cliente.getDireccion());
        dto.setTelefono(cliente.getTelefono());
        dto.setContrasenia(cliente.getContrasenia());
        dto.setEstado(cliente.getEstado());
        return dto;
    }

    public static Cliente convertToEntity(ClienteRequestDto dto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setContrasenia(dto.getContrasenia());
        cliente.setEstado(dto.getEstado());
        return cliente;
    }
}