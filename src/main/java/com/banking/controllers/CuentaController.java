package com.banking.controllers;

import com.banking.dto.cuenta.CuentaRequestDto;
import com.banking.dto.cuenta.CuentaResponseDto;
import com.banking.models.Cuenta;
import com.banking.services.CuentaServices;
import com.banking.utils.mapper.CuentaDtoConvert;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cuenta")
public class CuentaController {

    private final CuentaServices service;

    public CuentaController(CuentaServices service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CuentaResponseDto addCuenta(@RequestBody CuentaRequestDto cuentaRequestDTO) {
        Cuenta cuenta = CuentaDtoConvert.convertToEntity(cuentaRequestDTO);
        return CuentaDtoConvert.convertToResponseDto(service.addCuenta(cuenta, cuentaRequestDTO.getClienteId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDto> getCuenta(@PathVariable Long id) {
        return service.getCuenta(id)
                .map(cuenta -> ResponseEntity.ok(CuentaDtoConvert.convertToResponseDto(cuenta)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDto>> getCuentas(){
        List<Cuenta> cuentas = service.getCuentas();
        List<CuentaResponseDto> response = cuentas.stream()
                .map(CuentaDtoConvert::convertToResponseDto)
                .toList();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<CuentaResponseDto>> getCuentasByCliente(@PathVariable Long clienteId){
        List<Cuenta> cuentas = service.getCuentasByCliente(clienteId);
        List<CuentaResponseDto> response = cuentas.stream()
                .map(CuentaDtoConvert::convertToResponseDto)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDto> updateCuenta(@PathVariable Long id, @RequestBody CuentaRequestDto cuentaRequestDTO) {
        try {
            Cuenta cuenta = CuentaDtoConvert.convertToEntity(cuentaRequestDTO);
            service.updateCuenta(id, cuenta);
            return ResponseEntity.ok(CuentaDtoConvert.convertToResponseDto(cuenta));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCuenta(@PathVariable Long id) {
        try {
            service.deleteCuenta(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
