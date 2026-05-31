package com.enlatadosmg.service;

import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.repository.RepartidorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepartidorService {

    @Autowired
    private RepartidorRepository repartidorRepository;

    public Repartidor registrar(String cui, String nombre, String apellido,
                                String licencia, String telefono) {
        if (repartidorRepository.existsById(cui)) {
            throw new IllegalArgumentException("El repartidor ya existe: " + cui);
        }
        Repartidor repartidor = new Repartidor(cui, nombre, apellido, licencia, telefono);
        return repartidorRepository.save(repartidor);
    }

    public Repartidor asignar(String cui) {
        Repartidor repartidor = repartidorRepository.sacarParaAsignar(cui);
        if (repartidor == null) {
            throw new IllegalArgumentException(
                    "Repartidor no disponible o no existe: " + cui);
        }
        return repartidor;
    }

    public void liberar(Repartidor repartidor) {
        repartidorRepository.liberar(repartidor);
    }

    public Repartidor obtener(String cui) {
        return repartidorRepository.findById(cui);
    }

    public boolean eliminar(String cui) {
        return repartidorRepository.deleteById(cui);
    }

    public List<Repartidor> listarTodos() {
        return repartidorRepository.findAll();
    }
}
