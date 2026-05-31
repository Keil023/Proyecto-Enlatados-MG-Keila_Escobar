package com.enlatadosmg.controller;

import com.enlatadosmg.service.AlmacenService;
import com.enlatadosmg.service.CargadorCsvService;
import com.enlatadosmg.service.CargadorCsvService.ResultadoCarga;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class CargaDatoController {

    @Autowired
    private CargadorCsvService cargadorCsvService;

    @Autowired
    private AlmacenService almacenService;

    public ResultadoCarga cargarUsuarios(InputStream flujo) {
        return cargadorCsvService.cargarUsuarios(flujo);
    }

    public ResultadoCarga cargarClientes(InputStream flujo) {
        return cargadorCsvService.cargarClientes(flujo);
    }

    public ResultadoCarga cargarRepartidores(InputStream flujo) {
        return cargadorCsvService.cargarRepartidores(flujo);
    }

    public ResultadoCarga cargarVehiculos(InputStream flujo) {
        return cargadorCsvService.cargarVehiculos(flujo);
    }

    // agrega cajas y retorna el stock total resultante
    public int inicializarAlmacen(int cantidad) {
        almacenService.agregarCajas(cantidad);
        return almacenService.contarCajas();
    }
}
