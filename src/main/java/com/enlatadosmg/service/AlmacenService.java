package com.enlatadosmg.service;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.repository.AlmacenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlmacenService {

    @Autowired
    private AlmacenRepository almacenRepository;

    public List<Caja> agregarCajas(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de cajas debe ser mayor a cero");
        }
        return almacenRepository.agregarCajas(cantidad);
    }

    public List<Caja> sacarCajas(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de cajas debe ser mayor a cero");
        }
        List<Caja> cajas = almacenRepository.sacarCajas(cantidad);
        if (cajas == null) {
            throw new IllegalStateException(
                    "Stock insuficiente. Disponibles: " + almacenRepository.count()
                    + ", solicitadas: " + cantidad);
        }
        return cajas;
    }

    public void devolverCajas(List<Caja> cajas) {
        almacenRepository.devolverCajas(cajas);
    }

    public List<Caja> listarCajas() {
        return almacenRepository.findAll();
    }

    public int contarCajas() {
        return almacenRepository.count();
    }
}
