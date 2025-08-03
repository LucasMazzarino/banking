package com.banking.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.banking.dto.movimiento.MovimientoRequestDto;
import com.banking.models.Cuenta;
import com.banking.models.Movimiento;
import com.banking.services.MovimientoServices;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MovimientoControllerTest {

    @Mock
    private MovimientoServices movimientoServices;

    @InjectMocks
    private MovimientoController movimientoController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(movimientoController).build();
        objectMapper = new ObjectMapper();
    }

    
    @Test
    void testCrearMovimientoExitoso() throws Exception {
        MovimientoRequestDto requestDto = new MovimientoRequestDto();
        requestDto.setTipoMovimiento("Retiro");
        requestDto.setValor(BigInteger.valueOf(575));
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));

        Cuenta cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta.setEstado("True");

        Movimiento movimiento = new Movimiento();
        movimiento.setId(1L);
        movimiento.setFecha(new Date());
        movimiento.setTipoMovimiento("Retiro");
        movimiento.setValor(BigInteger.valueOf(575));
        movimiento.setSaldo(BigInteger.valueOf(1425));
        movimiento.setCuenta(cuenta);

        when(movimientoServices.addMovimiento(any(Movimiento.class), any(BigInteger.class)))
                .thenReturn(movimiento);
        mockMvc.perform(post("/movimiento")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$.valor").value(575))
                .andExpect(jsonPath("$.saldo").value(1425));

        verify(movimientoServices, times(1)).addMovimiento(any(Movimiento.class), eq(BigInteger.valueOf(478758)));
    }

    @Test
    void testCrearMovimientoConError() throws Exception {
        MovimientoRequestDto requestDto = new MovimientoRequestDto();
        requestDto.setTipoMovimiento("Retiro");
        requestDto.setValor(BigInteger.valueOf(3000));
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));

        when(movimientoServices.addMovimiento(any(Movimiento.class), any(BigInteger.class)))
                .thenThrow(new RuntimeException("Saldo no disponible"));

        mockMvc.perform(post("/movimiento")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"));

        verify(movimientoServices, times(1)).addMovimiento(any(Movimiento.class), eq(BigInteger.valueOf(478758)));
    }

    
    @Test
    void testObtenerMovimientoExitoso() throws Exception {
        Long movimientoId = 1L;
        Cuenta cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));

        Movimiento movimiento = new Movimiento();
        movimiento.setId(movimientoId);
        movimiento.setFecha(new Date());
        movimiento.setTipoMovimiento("Retiro");
        movimiento.setValor(BigInteger.valueOf(575));
        movimiento.setSaldo(BigInteger.valueOf(1425));
        movimiento.setCuenta(cuenta);

        when(movimientoServices.getMovimiento(movimientoId))
                .thenReturn(Optional.of(movimiento));

        mockMvc.perform(get("/movimiento/{id}", movimientoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(movimientoId))
                .andExpect(jsonPath("$.tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$.valor").value(575))
                .andExpect(jsonPath("$.saldo").value(1425))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"));

        verify(movimientoServices, times(1)).getMovimiento(movimientoId);
    }

    @Test
    void testObtenerMovimientoNoEncontrado() throws Exception {
        Long movimientoId = 999L;
        when(movimientoServices.getMovimiento(movimientoId))
                .thenReturn(Optional.empty());
        mockMvc.perform(get("/movimiento/{id}", movimientoId))
                .andExpect(status().isNotFound());

        verify(movimientoServices, times(1)).getMovimiento(movimientoId);
    }
    
    @Test
    void testObtenerTodosLosMovimientosExitoso() throws Exception {
        Cuenta cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));

        Movimiento movimiento1 = new Movimiento();
        movimiento1.setId(1L);
        movimiento1.setTipoMovimiento("Retiro");
        movimiento1.setValor(BigInteger.valueOf(575));
        movimiento1.setSaldo(BigInteger.valueOf(1425));
        movimiento1.setCuenta(cuenta);

        Movimiento movimiento2 = new Movimiento();
        movimiento2.setId(2L);
        movimiento2.setTipoMovimiento("Depósito");
        movimiento2.setValor(BigInteger.valueOf(1000));
        movimiento2.setSaldo(BigInteger.valueOf(2425));
        movimiento2.setCuenta(cuenta);

        List<Movimiento> movimientos = Arrays.asList(movimiento1, movimiento2);

        when(movimientoServices.getMovimientos()).thenReturn(movimientos);

        mockMvc.perform(get("/movimiento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].tipoMovimiento").value("Depósito"));

        verify(movimientoServices, times(1)).getMovimientos();
    }

    @Test
    void testObtenerTodosLosMovimientosListaVacia() throws Exception {
        when(movimientoServices.getMovimientos()).thenReturn(Arrays.asList());
        mockMvc.perform(get("/movimiento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(movimientoServices, times(1)).getMovimientos();
    }

    @Test
    void testActualizarMovimientoExitoso() throws Exception {
        Long movimientoId = 1L;
        MovimientoRequestDto requestDto = new MovimientoRequestDto();
        requestDto.setTipoMovimiento("Depósito");
        requestDto.setValor(BigInteger.valueOf(1000));
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));

        Cuenta cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));

        Movimiento movimientoActualizado = new Movimiento();
        movimientoActualizado.setId(movimientoId);
        movimientoActualizado.setTipoMovimiento("Depósito");
        movimientoActualizado.setValor(BigInteger.valueOf(1000));
        movimientoActualizado.setSaldo(BigInteger.valueOf(2425));
        movimientoActualizado.setCuenta(cuenta);

        when(movimientoServices.updateMovimiento(eq(movimientoId), any(Movimiento.class)))
                .thenReturn(movimientoActualizado);
        mockMvc.perform(put("/movimiento/{id}", movimientoId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(movimientoId))
                .andExpect(jsonPath("$.tipoMovimiento").value("Depósito"))
                .andExpect(jsonPath("$.valor").value(1000));

        verify(movimientoServices, times(1)).updateMovimiento(eq(movimientoId), any(Movimiento.class));
    }

    @Test
    void testActualizarMovimientoNoEncontrado() throws Exception {
        Long movimientoId = 999L;
        MovimientoRequestDto requestDto = new MovimientoRequestDto();
        requestDto.setTipoMovimiento("Depósito");
        requestDto.setValor(BigInteger.valueOf(1000));
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));

        when(movimientoServices.updateMovimiento(eq(movimientoId), any(Movimiento.class)))
                .thenThrow(new RuntimeException("Movimiento con id " + movimientoId + " no se pudo actualizar"));
        mockMvc.perform(put("/movimiento/{id}", movimientoId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound());

        verify(movimientoServices, times(1)).updateMovimiento(eq(movimientoId), any(Movimiento.class));
    }

    
    @Test
    void testEliminarMovimientoExitoso() throws Exception {
        Long movimientoId = 1L;
        doNothing().when(movimientoServices).deleteMovimiento(movimientoId);

        mockMvc.perform(delete("/movimiento/{id}", movimientoId))
                .andExpect(status().isNoContent());
        verify(movimientoServices, times(1)).deleteMovimiento(movimientoId);
    }

    @Test
    void testEliminarMovimientoConError() throws Exception {
        Long movimientoId = 999L;
        doThrow(new RuntimeException("Movimiento con el id " + movimientoId + " no se encontró"))
                .when(movimientoServices).deleteMovimiento(movimientoId);
        mockMvc.perform(delete("/movimiento/{id}", movimientoId))
                .andExpect(status().isBadRequest());

        verify(movimientoServices, times(1)).deleteMovimiento(movimientoId);
    }


    
    @Test
    void testObtenerMovimientosPorCuentaExitoso() throws Exception {
        Long cuentaId = 1L;
        Cuenta cuenta = new Cuenta();
        cuenta.setId(cuentaId);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));

        Movimiento movimiento1 = new Movimiento();
        movimiento1.setId(1L);
        movimiento1.setTipoMovimiento("Retiro");
        movimiento1.setValor(BigInteger.valueOf(575));
        movimiento1.setCuenta(cuenta);

        Movimiento movimiento2 = new Movimiento();
        movimiento2.setId(2L);
        movimiento2.setTipoMovimiento("Depósito");
        movimiento2.setValor(BigInteger.valueOf(1000));
        movimiento2.setCuenta(cuenta);

        List<Movimiento> movimientos = Arrays.asList(movimiento1, movimiento2);

        when(movimientoServices.getMovimientosByCuenta(cuentaId)).thenReturn(movimientos);

        mockMvc.perform(get("/movimiento/cuenta/{cuentaId}", cuentaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].tipoMovimiento").value("Retiro"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].tipoMovimiento").value("Depósito"));

        verify(movimientoServices, times(1)).getMovimientosByCuenta(cuentaId);
    }

    @Test
    void testObtenerMovimientosPorCuentaConError() throws Exception {
        Long cuentaId = 999L;
        when(movimientoServices.getMovimientosByCuenta(cuentaId))
                .thenThrow(new RuntimeException("Cuenta no encontrada"));

        mockMvc.perform(get("/movimiento/cuenta/{cuentaId}", cuentaId))
                .andExpect(status().isBadRequest());

        verify(movimientoServices, times(1)).getMovimientosByCuenta(cuentaId);
    }

    
    @Test
    void testObtenerSaldoCuentaExitoso() throws Exception {

        Long cuentaId = 1L;
        Double saldo = 1425.0;
        when(movimientoServices.getSaldoCuenta(cuentaId)).thenReturn(saldo);

        mockMvc.perform(get("/movimiento/cuenta/{cuentaId}/saldo", cuentaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaId").value(cuentaId))
                .andExpect(jsonPath("$.saldo").value(saldo));

        verify(movimientoServices, times(1)).getSaldoCuenta(cuentaId);
    }

    @Test
    void testObtenerSaldoCuentaConError() throws Exception {
        Long cuentaId = 999L;
        when(movimientoServices.getSaldoCuenta(cuentaId))
                .thenThrow(new RuntimeException("Cuenta no encontrada"));

        mockMvc.perform(get("/movimiento/cuenta/{cuentaId}/saldo", cuentaId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Cuenta no encontrada"));

        verify(movimientoServices, times(1)).getSaldoCuenta(cuentaId);
    }

    
    @Test
    void testValidarSaldoExitoso() throws Exception {
        Long cuentaId = 1L;
        Double monto = 500.0;
        Double saldoActual = 1425.0;
        boolean tieneSaldo = true;

        when(movimientoServices.tieneSaldoSuficiente(cuentaId, monto)).thenReturn(tieneSaldo);
        when(movimientoServices.getSaldoCuenta(cuentaId)).thenReturn(saldoActual);

        mockMvc.perform(post("/movimiento/validar-saldo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cuentaId\": " + cuentaId + ", \"monto\": " + monto + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaId").value(cuentaId))
                .andExpect(jsonPath("$.monto").value(monto))
                .andExpect(jsonPath("$.saldoActual").value(saldoActual))
                .andExpect(jsonPath("$.tieneSaldoSuficiente").value(tieneSaldo));

        verify(movimientoServices, times(1)).tieneSaldoSuficiente(cuentaId, monto);
        verify(movimientoServices, times(1)).getSaldoCuenta(cuentaId);
    }

    @Test
    void testValidarSaldoConError() throws Exception {
        when(movimientoServices.tieneSaldoSuficiente(anyLong(), any(Double.class)))
                .thenThrow(new RuntimeException("Cuenta no encontrada"));

        mockMvc.perform(post("/movimiento/validar-saldo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"cuentaId\": 999, \"monto\": 500}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Cuenta no encontrada"));

        verify(movimientoServices, times(1)).tieneSaldoSuficiente(anyLong(), any(Double.class));
    }
} 