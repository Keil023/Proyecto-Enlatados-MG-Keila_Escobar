package com.enlatadosmg.service;

import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VehiculoService {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    public Vehiculo registrar(String placa, String marca, String modelo,
                              String color, int anio, String tipoTransmision) {
        if (vehiculoRepository.existsById(placa)) {
            throw new IllegalArgumentException("El vehiculo ya existe: " + placa);
        }
        Vehiculo vehiculo = new Vehiculo(placa, marca, modelo, color, anio, tipoTransmision);
        return vehiculoRepository.save(vehiculo);
    }

    public Vehiculo asignar(String placa) {
        Vehiculo vehiculo = vehiculoRepository.sacarParaAsignar(placa);
        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "Vehiculo no disponible o no existe: " + placa);
        }
        return vehiculo;
    }

    public void liberar(Vehiculo vehiculo) {
        vehiculoRepository.liberar(vehiculo);
    }

    public Vehiculo obtener(String placa) {
        return vehiculoRepository.findById(placa);
    }

    public boolean eliminar(String placa) {
        return vehiculoRepository.deleteById(placa);
    }

    public List<Vehiculo> listarTodos() {
        return vehiculoRepository.findAll();
    }
}
