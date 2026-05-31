package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.repository.AlmacenRepository;
import com.enlatadosmg.repository.ClienteRepository;
import com.enlatadosmg.repository.PedidoRepository;
import com.enlatadosmg.repository.RepartidorRepository;
import com.enlatadosmg.repository.UsuarioRepository;
import com.enlatadosmg.repository.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GeneradorReporte {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private AlmacenRepository almacenRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RepartidorRepository repartidorRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    public String generarDotUsuarios() {
        if (usuarioRepository.getEstructura().estaVacia()) {
            throw new IllegalStateException("La lista de usuarios esta vacia");
        }
        return usuarioRepository.getEstructura().toDot("ListaUsuarios");
    }

    public String generarDotClientes() {
        if (clienteRepository.getEstructura().estaVacio()) {
            throw new IllegalStateException("El arbol de clientes esta vacio");
        }
        return clienteRepository.getEstructura().toDot("ArbolAVL_Clientes");
    }

    public String generarDotRepartidores() {
        if (repartidorRepository.getEstructura().estaVacia()) {
            throw new IllegalStateException("La cola de repartidores esta vacia");
        }
        return repartidorRepository.getEstructura().toDot("ColaRepartidores");
    }

    public String generarDotVehiculos() {
        if (vehiculoRepository.getEstructura().estaVacia()) {
            throw new IllegalStateException("La cola de vehiculos esta vacia");
        }
        return vehiculoRepository.getEstructura().toDot("ColaVehiculos");
    }

    public String generarDotAlmacen() {
        if (almacenRepository.getEstructura().estaVacia()) {
            throw new IllegalStateException("La pila del almacen esta vacia");
        }
        return almacenRepository.getEstructura().toDot("PilaAlmacen");
    }

    // genera el dot de la lista de pedidos
    public String generarDotPedidos() {
        List<Pedido> pedidos = pedidoRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ListaPedidos {\n");
        sb.append("  rankdir=LR;\n");
        sb.append("  node [shape=record, fontname=\"Helvetica\"];\n");

        if (pedidos.isEmpty()) {
            sb.append("  vacio [label=\"Lista vacia\" shape=plaintext];\n");
        } else {
            for (int i = 0; i < pedidos.size(); i++) {
                Pedido p = pedidos.get(i);
                String etiqueta = String.format(
                        "{ #%d | %s | %s }",
                        p.getNumero(),
                        escaparDot(p.getEstado().name()),
                        escaparDot(p.getDepartamentoDestino()));
                sb.append(String.format("  nodo%d [label=\"%s\"];\n", i, etiqueta));
            }
            for (int i = 0; i < pedidos.size() - 1; i++) {
                sb.append(String.format("  nodo%d -> nodo%d;\n", i, i + 1));
            }
            sb.append(String.format("  nodo%d -> null [label=\"null\"];\n",
                    pedidos.size() - 1));
        }
        sb.append("  null [shape=plaintext];\n");
        sb.append("}\n");
        return sb.toString();
    }

    private String escaparDot(String texto) {
        if (texto == null) return "";
        return texto.replace("\"", "\\\"").replace("<", "\\<").replace(">", "\\>");
    }
}
