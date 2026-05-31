package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    public Pedido crearPedido(String origen, String destino,
                              String cuiCliente, String cuiRepartidor,
                              String placaVehiculo, int numCajas) {
        return pedidoService.crear(origen, destino,
                cuiCliente, cuiRepartidor, placaVehiculo, numCajas);
    }

    public Pedido completarPedido(int numero) {
        return pedidoService.completar(numero);
    }

    public Pedido obtenerPedido(int numero) {
        return pedidoService.obtener(numero);
    }

    public List<Pedido> listarPedidos() {
        return pedidoService.listarTodos();
    }
}
