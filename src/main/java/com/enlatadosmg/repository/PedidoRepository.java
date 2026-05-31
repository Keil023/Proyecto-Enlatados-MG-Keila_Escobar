package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.repository.estructura.ListaEnlazada;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class PedidoRepository {

    private final ListaEnlazada<Pedido> lista = new ListaEnlazada<>();
    // los numeros de pedido arrancan en 100
    private int siguienteNumero = 100;

    public synchronized Pedido save(Pedido pedido) {
        if (pedido.getNumero() == 0) {
            pedido.setNumero(siguienteNumero++);
        }
        lista.agregar(pedido);
        return pedido;
    }

    public Pedido findById(int numero) {
        return lista.buscar(p -> p.getNumero() == numero);
    }

    public boolean existsById(int numero) {
        return findById(numero) != null;
    }

    public List<Pedido> findAll() {
        List<Pedido> resultado = new ArrayList<>();
        lista.recorrer(resultado::add);
        return resultado;
    }

    public int count() {
        return lista.getTamanio();
    }

    public ListaEnlazada<Pedido> getEstructura() {
        return lista;
    }
}
