package com.banking.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.banking.dto.cliente.ClienteRequestDto;
import com.banking.models.Cliente;
import com.banking.models.Cuenta;
import com.banking.services.ClienteServices;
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
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {

    @Mock
    private ClienteServices clienteServices;

    @Mock
    private CuentaServices cuentaServices;

    @InjectMocks
    private ClienteController clienteController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(clienteController).build();
        objectMapper = new ObjectMapper();
    }

    // Tests para POST /cliente (Crear cliente)
    
    @Test
    void testCrearClienteExitoso() throws Exception {
        // Arrange
        ClienteRequestDto requestDto = new ClienteRequestDto();
        requestDto.setNombre("Juan Pérez");
        requestDto.setGenero("Masculino");
        requestDto.setEdad(30);
        requestDto.setIdentificacion("1234567890");
        requestDto.setDireccion("Calle Principal 123");
        requestDto.setTelefono("0987654321");
        requestDto.setContrasenia("password123");
        requestDto.setEstado(true);

        Cliente cliente = new Cliente();
        cliente.setClienteId(1L);
        cliente.setNombre("Juan Pérez");
        cliente.setGenero("Masculino");
        cliente.setEdad(30);
        cliente.setIdentificacion("1234567890");
        cliente.setDireccion("Calle Principal 123");
        cliente.setTelefono("0987654321");
        cliente.setContrasenia("password123");
        cliente.setEstado(true);

        when(clienteServices.addCliente(any(Cliente.class))).thenReturn(cliente);

        // Act & Assert
        mockMvc.perform(post("/cliente")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(1))
                .andExpect(jsonPath("$.nombre").value("Juan Pérez"))
                .andExpect(jsonPath("$.identificacion").value("1234567890"))
                .andExpect(jsonPath("$.estado").value(true));

        verify(clienteServices, times(1)).addCliente(any(Cliente.class));
    }

    // Tests para GET /cliente/{id} (Obtener cliente por ID)
    
    @Test
    void testObtenerClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        Cliente cliente = new Cliente();
        cliente.setClienteId(clienteId);
        cliente.setNombre("Juan Pérez");
        cliente.setIdentificacion("1234567890");
        cliente.setEstado(true);

        when(clienteServices.getCliente(clienteId)).thenReturn(Optional.of(cliente));

        // Act & Assert
        mockMvc.perform(get("/cliente/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.nombre").value("Juan Pérez"))
                .andExpect(jsonPath("$.identificacion").value("1234567890"))
                .andExpect(jsonPath("$.estado").value(true));

        verify(clienteServices, times(1)).getCliente(clienteId);
    }

    @Test
    void testObtenerClienteNoEncontrado() throws Exception {
        // Arrange
        Long clienteId = 999L;
        when(clienteServices.getCliente(clienteId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/cliente/{id}", clienteId))
                .andExpect(status().isNotFound());

        verify(clienteServices, times(1)).getCliente(clienteId);
    }

    // Tests para GET /cliente (Obtener todos los clientes)
    
    @Test
    void testObtenerTodosLosClientesExitoso() throws Exception {
        // Arrange
        Cliente cliente1 = new Cliente();
        cliente1.setClienteId(1L);
        cliente1.setNombre("Juan Pérez");
        cliente1.setIdentificacion("1234567890");

        Cliente cliente2 = new Cliente();
        cliente2.setClienteId(2L);
        cliente2.setNombre("María García");
        cliente2.setIdentificacion("0987654321");

        List<Cliente> clientes = Arrays.asList(cliente1, cliente2);

        when(clienteServices.getClientes()).thenReturn(clientes);

        // Act & Assert
        mockMvc.perform(get("/cliente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clienteId").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Juan Pérez"))
                .andExpect(jsonPath("$[1].clienteId").value(2))
                .andExpect(jsonPath("$[1].nombre").value("María García"));

        verify(clienteServices, times(1)).getClientes();
    }

    @Test
    void testObtenerTodosLosClientesListaVacia() throws Exception {
        // Arrange
        when(clienteServices.getClientes()).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/cliente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(clienteServices, times(1)).getClientes();
    }

    // Tests para GET /cliente/{id}/cuentas (Obtener cuentas por cliente)
    
    @Test
    void testObtenerCuentasPorClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        Cuenta cuenta1 = new Cuenta();
        cuenta1.setId(1L);
        cuenta1.setNumeroCuenta(BigInteger.valueOf(478758));
        cuenta1.setTipoCuenta("Ahorro");

        Cuenta cuenta2 = new Cuenta();
        cuenta2.setId(2L);
        cuenta2.setNumeroCuenta(BigInteger.valueOf(478759));
        cuenta2.setTipoCuenta("Corriente");

        List<Cuenta> cuentas = Arrays.asList(cuenta1, cuenta2);

        when(cuentaServices.getCuentasByCliente(clienteId)).thenReturn(cuentas);

        // Act & Assert
        mockMvc.perform(get("/cliente/{id}/cuentas", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].numeroCuenta").value("478759"));

        verify(cuentaServices, times(1)).getCuentasByCliente(clienteId);
    }

    @Test
    void testObtenerCuentasPorClienteListaVacia() throws Exception {
        // Arrange
        Long clienteId = 1L;
        when(cuentaServices.getCuentasByCliente(clienteId)).thenReturn(Arrays.asList());

        // Act & Assert
        mockMvc.perform(get("/cliente/{id}/cuentas", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(cuentaServices, times(1)).getCuentasByCliente(clienteId);
    }

    // Tests para PUT /cliente/{id} (Actualizar cliente)
    
    @Test
    void testActualizarClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        ClienteRequestDto requestDto = new ClienteRequestDto();
        requestDto.setNombre("Juan Pérez Actualizado");
        requestDto.setTelefono("0999999999");
        requestDto.setEstado(true);

        Cliente clienteActualizado = new Cliente();
        clienteActualizado.setClienteId(clienteId);
        clienteActualizado.setNombre("Juan Pérez Actualizado");
        clienteActualizado.setTelefono("0999999999");
        clienteActualizado.setEstado(true);

        when(clienteServices.updateCliente(eq(clienteId), any(Cliente.class)))
                .thenReturn(clienteActualizado);

        // Act & Assert
        mockMvc.perform(put("/cliente/{id}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.nombre").value("Juan Pérez Actualizado"))
                .andExpect(jsonPath("$.telefono").value("0999999999"));

        verify(clienteServices, times(1)).updateCliente(eq(clienteId), any(Cliente.class));
    }

    @Test
    void testActualizarClienteNoEncontrado() throws Exception {
        // Arrange
        Long clienteId = 999L;
        ClienteRequestDto requestDto = new ClienteRequestDto();
        requestDto.setNombre("Juan Pérez Actualizado");

        when(clienteServices.updateCliente(eq(clienteId), any(Cliente.class)))
                .thenThrow(new RuntimeException("Cliente no encontrado"));

        // Act & Assert
        mockMvc.perform(put("/cliente/{id}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isNotFound());

        verify(clienteServices, times(1)).updateCliente(eq(clienteId), any(Cliente.class));
    }

    // Tests para DELETE /cliente/{id} (Eliminar cliente)
    
    @Test
    void testEliminarClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        doNothing().when(clienteServices).deleteCliente(clienteId);

        // Act & Assert
        mockMvc.perform(delete("/cliente/{id}", clienteId))
                .andExpect(status().isNoContent());

        verify(clienteServices, times(1)).deleteCliente(clienteId);
    }

    @Test
    void testEliminarClienteConError() throws Exception {
        // Arrange
        Long clienteId = 999L;
        doThrow(new RuntimeException("Cliente no encontrado"))
                .when(clienteServices).deleteCliente(clienteId);

        // Act & Assert
        mockMvc.perform(delete("/cliente/{id}", clienteId))
                .andExpect(status().isBadRequest());

        verify(clienteServices, times(1)).deleteCliente(clienteId);
    }

    // Tests para PATCH /cliente/{id} (Actualizar parcialmente cliente)
    
    @Test
    void testPatchClienteExitoso() throws Exception {
        // Arrange
        Long clienteId = 1L;
        Map<String, Object> updates = Map.of("telefono", "0999999999", "estado", false);

        Cliente clienteActualizado = new Cliente();
        clienteActualizado.setClienteId(clienteId);
        clienteActualizado.setNombre("Juan Pérez");
        clienteActualizado.setTelefono("0999999999");
        clienteActualizado.setEstado(false);

        when(clienteServices.patchCliente(eq(clienteId), eq(updates)))
                .thenReturn(clienteActualizado);

        // Act & Assert
        mockMvc.perform(patch("/cliente/{id}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.telefono").value("0999999999"))
                .andExpect(jsonPath("$.estado").value(false));

        verify(clienteServices, times(1)).patchCliente(eq(clienteId), eq(updates));
    }

    @Test
    void testPatchClienteNoEncontrado() throws Exception {
        // Arrange
        Long clienteId = 999L;
        Map<String, Object> updates = Map.of("telefono", "0999999999");

        when(clienteServices.patchCliente(eq(clienteId), eq(updates)))
                .thenThrow(new RuntimeException("Cliente no encontrado"));

        // Act & Assert
        mockMvc.perform(patch("/cliente/{id}", clienteId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updates)))
                .andExpect(status().isNotFound());

        verify(clienteServices, times(1)).patchCliente(eq(clienteId), eq(updates));
    }
}