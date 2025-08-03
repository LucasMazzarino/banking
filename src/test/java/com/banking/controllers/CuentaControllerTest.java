package com.banking.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.banking.dto.cuenta.CuentaRequestDto;
import com.banking.models.Cliente;
import com.banking.models.Cuenta;
import com.banking.services.CuentaServices;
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
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CuentaControllerTest {

    @Mock
    private CuentaServices cuentaServices;

    @InjectMocks
    private CuentaController cuentaController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(cuentaController).build();
        objectMapper = new ObjectMapper();
    }
    
    @Test
    void testCrearCuentaExitoso() throws Exception {
        CuentaRequestDto requestDto = new CuentaRequestDto();
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));
        requestDto.setTipoCuenta("Ahorro");
        requestDto.setSaldoInicial(2000.0);
        requestDto.setEstado("True");
        requestDto.setClienteId(1L);

        Cliente cliente = new Cliente();
        cliente.setClienteId(1L);
        cliente.setNombre("Juan Pérez");

        Cuenta cuenta = new Cuenta();
        cuenta.setId(1L);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta.setTipoCuenta("Ahorro");
        cuenta.setSaldoInicial(2000.0);
        cuenta.setEstado("True");
        cuenta.setCliente(cliente);

        when(cuentaServices.addCuenta(any(Cuenta.class), anyLong())).thenReturn(cuenta);

        mockMvc.perform(post("/cuenta")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.tipoCuenta").value("Ahorro"))
                .andExpect(jsonPath("$.saldoInicial").value(2000.0))
                .andExpect(jsonPath("$.estado").value("True"));

        verify(cuentaServices, times(1)).addCuenta(any(Cuenta.class), eq(1L));
    }
    
    @Test
    void testObtenerCuentaExitoso() throws Exception {
        Long cuentaId = 1L;
        Cliente cliente = new Cliente();
        cliente.setClienteId(1L);
        cliente.setNombre("Juan Pérez");

        Cuenta cuenta = new Cuenta();
        cuenta.setId(cuentaId);
        cuenta.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta.setTipoCuenta("Ahorro");
        cuenta.setSaldoInicial(2000.0);
        cuenta.setEstado("True");
        cuenta.setCliente(cliente);

        when(cuentaServices.getCuenta(cuentaId)).thenReturn(Optional.of(cuenta));

        mockMvc.perform(get("/cuenta/{id}", cuentaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(cuentaId))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.tipoCuenta").value("Ahorro"))
                .andExpect(jsonPath("$.saldoInicial").value(2000.0))
                .andExpect(jsonPath("$.estado").value("True"));

        verify(cuentaServices, times(1)).getCuenta(cuentaId);
    }

    @Test
    void testObtenerCuentaNoEncontrada() throws Exception {
        Long cuentaId = 999L;
        when(cuentaServices.getCuenta(cuentaId)).thenReturn(Optional.empty());
        mockMvc.perform(get("/cuenta/{id}", cuentaId))
                .andExpect(status().isNotFound());

        verify(cuentaServices, times(1)).getCuenta(cuentaId);
    }

    
    @Test
    void testObtenerTodasLasCuentasExitoso() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setClienteId(1L);
        cliente.setNombre("Juan Pérez");

        Cuenta cuenta1 = new Cuenta();
        cuenta1.setId(1L);
        cuenta1.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta1.setTipoCuenta("Ahorro");
        cuenta1.setSaldoInicial(2000.0);
        cuenta1.setCliente(cliente);

        Cuenta cuenta2 = new Cuenta();
        cuenta2.setId(2L);
        cuenta2.setNumeroCuenta(BigInteger.valueOf(478759));
        cuenta2.setTipoCuenta("Corriente");
        cuenta2.setSaldoInicial(1500.0);
        cuenta2.setCliente(cliente);

        List<Cuenta> cuentas = Arrays.asList(cuenta1, cuenta2);

        when(cuentaServices.getCuentas()).thenReturn(cuentas);
        mockMvc.perform(get("/cuenta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[0].tipoCuenta").value("Ahorro"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].numeroCuenta").value("478759"))
                .andExpect(jsonPath("$[1].tipoCuenta").value("Corriente"));

        verify(cuentaServices, times(1)).getCuentas();
    }

    @Test
    void testObtenerTodasLasCuentasListaVacia() throws Exception {
        when(cuentaServices.getCuentas()).thenReturn(Arrays.asList());
        mockMvc.perform(get("/cuenta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(cuentaServices, times(1)).getCuentas();
    }

    
    @Test
    void testObtenerCuentasPorClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        Cliente cliente = new Cliente();
        cliente.setClienteId(clienteId);
        cliente.setNombre("Juan Pérez");

        Cuenta cuenta1 = new Cuenta();
        cuenta1.setId(1L);
        cuenta1.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta1.setTipoCuenta("Ahorro");
        cuenta1.setCliente(cliente);

        Cuenta cuenta2 = new Cuenta();
        cuenta2.setId(2L);
        cuenta2.setNumeroCuenta(BigInteger.valueOf(478759));
        cuenta2.setTipoCuenta("Corriente");
        cuenta2.setCliente(cliente);

        List<Cuenta> cuentas = Arrays.asList(cuenta1, cuenta2);

        when(cuentaServices.getCuentasByCliente(clienteId)).thenReturn(cuentas);
        mockMvc.perform(get("/cuenta/cliente/{clienteId}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[0].tipoCuenta").value("Ahorro"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].numeroCuenta").value("478759"))
                .andExpect(jsonPath("$[1].tipoCuenta").value("Corriente"));

        verify(cuentaServices, times(1)).getCuentasByCliente(clienteId);
    }

    @Test
    void testObtenerCuentasPorClienteListaVacia() throws Exception {
        Long clienteId = 1L;
        when(cuentaServices.getCuentasByCliente(clienteId)).thenReturn(Arrays.asList());

        mockMvc.perform(get("/cuenta/cliente/{clienteId}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(cuentaServices, times(1)).getCuentasByCliente(clienteId);
    }

    @Test
    void testActualizarCuentaNoEncontrada() throws Exception {
        Long cuentaId = 999L;
        CuentaRequestDto requestDto = new CuentaRequestDto();
        requestDto.setNumeroCuenta(BigInteger.valueOf(478758));
        requestDto.setTipoCuenta("Corriente");
        requestDto.setClienteId(1L);

        when(cuentaServices.updateCuenta(eq(cuentaId), any(Cuenta.class)))
                .thenThrow(new RuntimeException("Cuenta no encontrada"));


        mockMvc.perform(put("/cuenta/{id}", cuentaId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound());

        verify(cuentaServices, times(1)).updateCuenta(eq(cuentaId), any(Cuenta.class));
    }

    
    @Test
    void testEliminarCuentaExitoso() throws Exception {

        Long cuentaId = 1L;
        doNothing().when(cuentaServices).deleteCuenta(cuentaId);

        mockMvc.perform(delete("/cuenta/{id}", cuentaId))
                .andExpect(status().isNoContent());

        verify(cuentaServices, times(1)).deleteCuenta(cuentaId);
    }

    @Test
    void testEliminarCuentaConError() throws Exception {

        Long cuentaId = 999L;
        doThrow(new RuntimeException("Cuenta no encontrada"))
                .when(cuentaServices).deleteCuenta(cuentaId);

        mockMvc.perform(delete("/cuenta/{id}", cuentaId))
                .andExpect(status().isBadRequest());

        verify(cuentaServices, times(1)).deleteCuenta(cuentaId);
    }
}