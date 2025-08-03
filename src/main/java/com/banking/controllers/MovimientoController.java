package com.banking.controllers;

import com.banking.dto.movimiento.MovimientoRequestDto;
import com.banking.dto.movimiento.MovimientoResponseDto;
import com.banking.models.Movimiento;
import com.banking.services.MovimientoServices;
import com.banking.utils.mapper.MovimientoDtoConvert;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/movimiento")
public class MovimientoController {

    private final MovimientoServices service;

    public MovimientoController(MovimientoServices service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<?> addMovimiento(@RequestBody MovimientoRequestDto movimientoRequestDto) {
        try {
            Movimiento movimiento = MovimientoDtoConvert.convertToEntity(movimientoRequestDto);
            Movimiento movimientoGuardado = service.addMovimiento(movimiento, movimientoRequestDto.getNumeroCuenta());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(MovimientoDtoConvert.convertToResponseDto(movimientoGuardado));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> getMovimiento(@PathVariable Long id) {
        return service.getMovimiento(id)
                .map(movimiento -> ResponseEntity.ok(MovimientoDtoConvert.convertToResponseDto(movimiento)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponseDto>> getMovimientos() {
        List<Movimiento> movimientos = service.getMovimientos();
        List<MovimientoResponseDto> response = movimientos.stream()
                .map(MovimientoDtoConvert::convertToResponseDto)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> updateMovimiento(@PathVariable Long id, @RequestBody MovimientoRequestDto movimientoRequestDto) {
        try {
            Movimiento movimiento = MovimientoDtoConvert.convertToEntity(movimientoRequestDto);
            Movimiento updated = service.updateMovimiento(id, movimiento);
            return ResponseEntity.ok(MovimientoDtoConvert.convertToResponseDto(updated));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovimiento(@PathVariable Long id) {
        try {
            service.deleteMovimiento(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/cuenta/{cuentaId}")
    public ResponseEntity<List<MovimientoResponseDto>> getMovimientosByCuenta(@PathVariable Long cuentaId) {
        try {
            List<Movimiento> movimientos = service.getMovimientosByCuenta(cuentaId);
            List<MovimientoResponseDto> response = movimientos.stream()
                    .map(MovimientoDtoConvert::convertToResponseDto)
                    .toList();
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }


    @GetMapping("/cuenta/{cuentaId}/saldo")
    public ResponseEntity<Map<String, Object>> getSaldoCuenta(@PathVariable Long cuentaId) {
        try {
            Double saldo = service.getSaldoCuenta(cuentaId);
            return ResponseEntity.ok(Map.of("cuentaId", cuentaId, "saldo", saldo));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }


    @PostMapping("/validar-saldo")
    public ResponseEntity<Map<String, Object>> validarSaldo(@RequestBody Map<String, Object> request) {
        try {
            Long cuentaId = Long.valueOf(request.get("cuentaId").toString());
            Double monto = Double.valueOf(request.get("monto").toString());
            
            boolean tieneSaldo = service.tieneSaldoSuficiente(cuentaId, monto);
            Double saldoActual = service.getSaldoCuenta(cuentaId);
            
            return ResponseEntity.ok(Map.of(
                "cuentaId", cuentaId,
                "monto", monto,
                "saldoActual", saldoActual,
                "tieneSaldoSuficiente", tieneSaldo
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", e.getMessage()));
        }
    }
}