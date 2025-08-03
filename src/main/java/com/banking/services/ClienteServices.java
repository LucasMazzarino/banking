package com.banking.services;

import com.banking.models.Cliente;
import com.banking.repositories.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ClienteServices {

    private final ClienteRepository clienteRepository;

    @Autowired
    public ClienteServices(ClienteRepository clienteRepository){
        this.clienteRepository = clienteRepository;
    }

    public Cliente addCliente(Cliente cliente){
        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> getCliente(Long id){
        return clienteRepository.findById(id);
    }

    public List<Cliente> getClientes() {
        return clienteRepository.findAll();
    }

    public Cliente updateCliente(Long id, Cliente cliente){
        return clienteRepository.findById(id).map(clienteExistente -> {
            clienteExistente.setNombre(cliente.getNombre());
            clienteExistente.setGenero(cliente.getGenero());
            clienteExistente.setEdad(cliente.getEdad());
            clienteExistente.setIdentificacion(cliente.getIdentificacion());
            clienteExistente.setDireccion(cliente.getDireccion());
            clienteExistente.setTelefono(cliente.getTelefono());
            clienteExistente.setContrasenia(cliente.getContrasenia());
            clienteExistente.setEstado(cliente.getEstado());
            return clienteRepository.save(clienteExistente);
        }).orElseThrow(() -> new RuntimeException("Cliente con id " + id + " no se pudo actualizar"));
    }

    public void deleteCliente(Long id){
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente con el id " + id + " no se encontró"));
        clienteRepository.deleteById(id);
    }

    public Cliente patchCliente(Long id, Map<String, Object> updates) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente con id " + id + " no encontrado"));

        if (updates.containsKey("nombre")) cliente.setNombre((String) updates.get("nombre"));
        if (updates.containsKey("genero")) cliente.setGenero((String) updates.get("genero"));
        if (updates.containsKey("edad")) cliente.setEdad((Integer) updates.get("edad"));
        if (updates.containsKey("identificacion")) cliente.setIdentificacion((String) updates.get("identificacion"));
        if (updates.containsKey("direccion")) cliente.setDireccion((String) updates.get("direccion"));
        if (updates.containsKey("telefono")) cliente.setTelefono((String) updates.get("telefono"));
        if (updates.containsKey("contrasenia")) cliente.setContrasenia((String) updates.get("contrasenia"));
        if (updates.containsKey("estado")) cliente.setEstado((Boolean) updates.get("estado"));

        return clienteRepository.save(cliente);
    }
}