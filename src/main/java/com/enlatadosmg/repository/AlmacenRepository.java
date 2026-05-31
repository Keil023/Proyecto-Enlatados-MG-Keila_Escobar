package com.enlatadosmg.repository;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.repository.estructura.Pila;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AlmacenRepository {

    private final Pila<Caja> pila = new Pila<>();
    private int correlativoActual = 0;

    public synchronized List<Caja> agregarCajas(int cantidad) {
        List<Caja> creadas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            correlativoActual++;
            Caja caja = new Caja(correlativoActual, LocalDateTime.now());
            pila.push(caja);
            creadas.add(caja);
        }
        return creadas;
    }

    public synchronized List<Caja> sacarCajas(int cantidad) {
        if (pila.getTamanio() < cantidad) {
            return null;
        }
        List<Caja> sacadas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            sacadas.add(pila.pop());
        }
        return sacadas;
    }

    // devuelve en orden inverso para mantener el orden LIFO original
    public synchronized void devolverCajas(List<Caja> cajas) {
        for (int i = cajas.size() - 1; i >= 0; i--) {
            pila.push(cajas.get(i));
        }
    }

    public List<Caja> findAll() {
        List<Caja> resultado = new ArrayList<>();
        pila.recorrer(resultado::add);
        return resultado;
    }

    public int count() {
        return pila.getTamanio();
    }

    public Pila<Caja> getEstructura() {
        return pila;
    }
}
