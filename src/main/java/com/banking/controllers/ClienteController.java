package com.banking.controllers;

import com.banking.dto.cliente.ClienteRequestDto;
import com.banking.dto.cliente.ClienteResponseDto;
import com.banking.dto.cuenta.CuentaResponseDto;
import com.banking.models.Cliente;
import com.banking.services.ClienteServices;
import com.banking.services.CuentaServices;
import com.banking.utils.mapper.ClienteDtoConvert;
import com.banking.utils.mapper.CuentaDtoConvert;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cliente")
public class ClienteController {

    private final ClienteServices service;
    private final CuentaServices cuentaService;

    public ClienteController(ClienteServices service, CuentaServices cuentaService) {
        this.service = service;
        this.cuentaService = cuentaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponseDto addCliente(@RequestBody ClienteRequestDto clienteRequestDto) {
        Cliente cliente = ClienteDtoConvert.convertToEntity(clienteRequestDto);
        return ClienteDtoConvert.convertToResponseDto(service.addCliente(cliente));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> getCliente(@PathVariable Long id) {
        return service.getCliente(id)
                .map(cliente -> ResponseEntity.ok(ClienteDtoConvert.convertToResponseDto(cliente)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponseDto>> getClientes() {
        List<Cliente> clientes = service.getClientes();
        List<ClienteResponseDto> response = clientes.stream()
                .map(ClienteDtoConvert::convertToResponseDto)
                .toList();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/cuentas")
    public ResponseEntity<List<CuentaResponseDto>> getCuentasByCliente(@PathVariable Long id) {
        List<CuentaResponseDto> cuentas = cuentaService.getCuentasByCliente(id).stream()
                .map(CuentaDtoConvert::convertToResponseDto)
                .toList();
        return ResponseEntity.ok(cuentas);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> updateCliente(@PathVariable Long id, @RequestBody ClienteRequestDto clienteRequestDto) {
        try {
            Cliente cliente = ClienteDtoConvert.convertToEntity(clienteRequestDto);
            Cliente updated = service.updateCliente(id, cliente);
            return ResponseEntity.ok(ClienteDtoConvert.convertToResponseDto(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCliente(@PathVariable Long id) {
        try {
            service.deleteCliente(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> patchCliente(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            Cliente updated = service.patchCliente(id, updates);
            return ResponseEntity.ok(ClienteDtoConvert.convertToResponseDto(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

