package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.service.AlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AlmacenController {

    @Autowired
    private AlmacenService almacenService;

    public List<Caja> agregarCajas(int cantidad) {
        return almacenService.agregarCajas(cantidad);
    }

    public List<Caja> listarCajas() {
        return almacenService.listarCajas();
    }

    public int contarCajas() {
        return almacenService.contarCajas();
    }
}
