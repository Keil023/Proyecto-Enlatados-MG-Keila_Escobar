package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    public Cliente registrarCliente(String cui, String nombre, String apellido,
                                    String telefono, String direccion) {
        return clienteService.registrar(cui, nombre, apellido, telefono, direccion);
    }

    public boolean eliminarCliente(String cui) {
        return clienteService.eliminar(cui);
    }

    public List<Cliente> listarClientes() {
        return clienteService.listarTodos();
    }
}
