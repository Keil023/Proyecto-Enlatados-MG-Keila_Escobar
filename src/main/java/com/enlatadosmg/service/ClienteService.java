package com.enlatadosmg.service;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    public Cliente registrar(String cui, String nombre, String apellido,
                             String telefono, String direccion) {
        if (clienteRepository.existsById(cui)) {
            throw new IllegalArgumentException("El cliente ya existe: " + cui);
        }
        Cliente cliente = new Cliente(cui, nombre, apellido, telefono, direccion);
        return clienteRepository.save(cliente);
    }

    public Cliente obtener(String cui) {
        return clienteRepository.findById(cui);
    }

    public boolean eliminar(String cui) {
        return clienteRepository.deleteById(cui);
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }
}
