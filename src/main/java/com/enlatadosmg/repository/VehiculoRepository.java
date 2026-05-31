package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.repository.estructura.Cola;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class VehiculoRepository {

    private final Cola<Vehiculo> cola = new Cola<>();

    public synchronized Vehiculo save(Vehiculo vehiculo) {
        cola.encolar(vehiculo);
        return vehiculo;
    }

    public synchronized boolean deleteById(String placa) {
        return cola.sacarEspecifico(v -> v.getPlaca().equals(placa)) != null;
    }

    // saca el vehiculo de la cola para asignarlo al pedido
    public synchronized Vehiculo sacarParaAsignar(String placa) {
        return cola.sacarEspecifico(v -> v.getPlaca().equals(placa));
    }

    // al terminar el pedido, el vehiculo vuelve al final de la cola
    public synchronized void liberar(Vehiculo vehiculo) {
        cola.encolar(vehiculo);
    }

    public Vehiculo findById(String placa) {
        return cola.buscar(v -> v.getPlaca().equals(placa));
    }

    public boolean existsById(String placa) {
        return findById(placa) != null;
    }

    public List<Vehiculo> findAll() {
        List<Vehiculo> resultado = new ArrayList<>();
        cola.recorrer(resultado::add);
        return resultado;
    }

    public int count() {
        return cola.getTamanio();
    }

    public Cola<Vehiculo> getEstructura() {
        return cola;
    }
}
