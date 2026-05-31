package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.service.RepartidorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepartidorController {

    @Autowired
    private RepartidorService repartidorService;

    public Repartidor registrarRepartidor(String cui, String nombre, String apellido,
                                          String licencia, String telefono) {
        return repartidorService.registrar(cui, nombre, apellido, licencia, telefono);
    }

    public boolean eliminarRepartidor(String cui) {
        return repartidorService.eliminar(cui);
    }

    public List<Repartidor> listarRepartidores() {
        return repartidorService.listarTodos();
    }
}
