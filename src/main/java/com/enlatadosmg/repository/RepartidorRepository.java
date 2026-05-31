package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.repository.estructura.Cola;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class RepartidorRepository {

    private final Cola<Repartidor> cola = new Cola<>();

    public synchronized Repartidor save(Repartidor repartidor) {
        cola.encolar(repartidor);
        return repartidor;
    }

    public synchronized boolean deleteById(String cui) {
        return cola.sacarEspecifico(r -> r.getCui().equals(cui)) != null;
    }

    // saca al repartidor de la cola para asignarlo al pedido
    public synchronized Repartidor sacarParaAsignar(String cui) {
        return cola.sacarEspecifico(r -> r.getCui().equals(cui));
    }

    // al terminar el pedido, el repartidor vuelve al final de la cola
    public synchronized void liberar(Repartidor repartidor) {
        cola.encolar(repartidor);
    }

    public Repartidor findById(String cui) {
        return cola.buscar(r -> r.getCui().equals(cui));
    }

    public boolean existsById(String cui) {
        return findById(cui) != null;
    }

    public List<Repartidor> findAll() {
        List<Repartidor> resultado = new ArrayList<>();
        cola.recorrer(resultado::add);
        return resultado;
    }

    public int count() {
        return cola.getTamanio();
    }

    public Cola<Repartidor> getEstructura() {
        return cola;
    }
}
