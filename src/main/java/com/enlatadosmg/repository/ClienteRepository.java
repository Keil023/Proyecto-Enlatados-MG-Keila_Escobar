package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.repository.estructura.ArbolAVL;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class ClienteRepository {

    private final ArbolAVL<Cliente, String> arbol = new ArbolAVL<>(Cliente::getCui);

    public synchronized Cliente save(Cliente cliente) {
        arbol.insertar(cliente);
        return cliente;
    }

    public synchronized boolean deleteById(String cui) {
        return arbol.eliminar(cui);
    }

    public Cliente findById(String cui) {
        return arbol.buscar(cui);
    }

    public boolean existsById(String cui) {
        return arbol.buscar(cui) != null;
    }

    // recorre en orden el AVL, devuelve clientes ordenados por CUI
    public List<Cliente> findAll() {
        List<Cliente> resultado = new ArrayList<>();
        arbol.recorrerInOrden(resultado::add);
        return resultado;
    }

    public int count() {
        return arbol.getTamanio();
    }

    public ArbolAVL<Cliente, String> getEstructura() {
        return arbol;
    }
}
