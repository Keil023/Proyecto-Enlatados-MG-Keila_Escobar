package com.enlatadosmg.service;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.repository.estructura.ListaEnlazada;
import com.enlatadosmg.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private RepartidorService repartidorService;

    @Autowired
    private VehiculoService vehiculoService;

    @Autowired
    private AlmacenService almacenService;

    public synchronized Pedido crear(String origen, String destino,
                                     String cuiCliente, String cuiRepartidor,
                                     String placaVehiculo, int numCajas) {

        // verificar que el cliente exista
        Cliente cliente = clienteService.obtener(cuiCliente);
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente no existe: " + cuiCliente);
        }

        // saca el repartidor de la cola
        Repartidor repartidor = repartidorService.asignar(cuiRepartidor);

        // saca el vehiculo, si falla devuelve el repartidor
        Vehiculo vehiculo;
        try {
            vehiculo = vehiculoService.asignar(placaVehiculo);
        } catch (Exception excepcion) {
            repartidorService.liberar(repartidor);
            throw excepcion;
        }

        // saca las cajas, si falla hace rollback de repartidor y vehiculo
        List<Caja> cajasArr;
        try {
            cajasArr = almacenService.sacarCajas(numCajas);
        } catch (Exception excepcion) {
            repartidorService.liberar(repartidor);
            vehiculoService.liberar(vehiculo);
            throw excepcion;
        }

        // armar la lista de cajas
        ListaEnlazada<Caja> listaCajas = new ListaEnlazada<>();
        for (Caja caja : cajasArr) {
            listaCajas.agregar(caja);
        }

        // armar y guardar el pedido
        Pedido pedido = new Pedido();
        pedido.setDepartamentoOrigen(origen);
        pedido.setDepartamentoDestino(destino);
        pedido.setCliente(cliente);
        pedido.setRepartidor(repartidor);
        pedido.setVehiculo(vehiculo);
        pedido.setCajas(listaCajas);
        pedido.setEstado(Pedido.Estado.PENDIENTE);

        return pedidoRepository.save(pedido);
    }

    public synchronized Pedido completar(int numero) {
        Pedido pedido = pedidoRepository.findById(numero);
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido no existe: " + numero);
        }
        if (pedido.getEstado() == Pedido.Estado.COMPLETADO) {
            throw new IllegalStateException("Pedido ya completado: " + numero);
        }

        pedido.setEstado(Pedido.Estado.COMPLETADO);
        repartidorService.liberar(pedido.getRepartidor());
        vehiculoService.liberar(pedido.getVehiculo());

        return pedido;
    }

    public Pedido obtener(int numero) {
        return pedidoRepository.findById(numero);
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }
}
