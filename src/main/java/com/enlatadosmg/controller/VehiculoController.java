package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.service.VehiculoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VehiculoController {

    @Autowired
    private VehiculoService vehiculoService;

    public Vehiculo registrarVehiculo(String placa, String marca, String modelo,
                                      String color, int anio, String tipoTransmision) {
        return vehiculoService.registrar(placa, marca, modelo, color, anio, tipoTransmision);
    }

    public boolean eliminarVehiculo(String placa) {
        return vehiculoService.eliminar(placa);
    }

    public List<Vehiculo> listarVehiculos() {
        return vehiculoService.listarTodos();
    }
}
