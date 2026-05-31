package com.enlatadosmg.service;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.repository.PedidoRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PedidoServiceTest {

    @Mock private PedidoRepository   pedidoRepository;
    @Mock private ClienteService     clienteService;
    @Mock private RepartidorService  repartidorService;
    @Mock private VehiculoService    vehiculoService;
    @Mock private AlmacenService     almacenService;

    @InjectMocks
    private PedidoService pedidoService;

    private static final String ORIGEN  = "Guatemala";
    private static final String DESTINO = "Quetzaltenango";
    private static final String CUI_CLIENTE    = "1000000000101";
    private static final String CUI_REPARTIDOR = "2000000000101";
    private static final String PLACA_VEHICULO = "ABC-001";
    private static final int    NUM_CAJAS      = 5;

    private final Cliente    cliente    = new Cliente(CUI_CLIENTE, "Ana", "Lopez", "5555", "Z1");
    private final Repartidor repartidor = new Repartidor(CUI_REPARTIDOR, "Carlos", "Ruiz", "A-1", "5556");
    private final Vehiculo   vehiculo   = new Vehiculo(PLACA_VEHICULO, "Toyota", "Hilux", "Blanco", 2022, "Manual");
    private final List<Caja> cajas      = Arrays.asList(
            new Caja(3, LocalDateTime.now()),
            new Caja(2, LocalDateTime.now()),
            new Caja(1, LocalDateTime.now()));

    private void configurarCaminoFeliz() {
        when(clienteService.obtener(CUI_CLIENTE)).thenReturn(cliente);
        when(repartidorService.asignar(CUI_REPARTIDOR)).thenReturn(repartidor);
        when(vehiculoService.asignar(PLACA_VEHICULO)).thenReturn(vehiculo);
        when(almacenService.sacarCajas(NUM_CAJAS)).thenReturn(cajas);
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(inv -> {
                    Pedido p = inv.getArgument(0);
                    p.setNumero(100);
                    return p;
                });
    }

    @Test
    public void crear_pedidoValido_persisteEnRepositorioYRetornaPedido() {
        configurarCaminoFeliz();

        Pedido resultado = pedidoService.crear(
                ORIGEN, DESTINO, CUI_CLIENTE, CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);

        assertNotNull("El pedido no debe ser nulo", resultado);
        assertEquals("El numero debe ser 100", 100, resultado.getNumero());
        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    public void crear_pedidoValido_estadoInicialEsPendiente() {
        configurarCaminoFeliz();

        Pedido resultado = pedidoService.crear(
                ORIGEN, DESTINO, CUI_CLIENTE, CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);

        assertEquals("El estado inicial debe ser PENDIENTE",
                Pedido.Estado.PENDIENTE, resultado.getEstado());
    }

    @Test
    public void crear_pedidoValido_invocaServiciosEnOrdenCorrecto() {
        configurarCaminoFeliz();

        pedidoService.crear(
                ORIGEN, DESTINO, CUI_CLIENTE, CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);

        verify(clienteService).obtener(CUI_CLIENTE);
        verify(repartidorService).asignar(CUI_REPARTIDOR);
        verify(vehiculoService).asignar(PLACA_VEHICULO);
        verify(almacenService).sacarCajas(NUM_CAJAS);
        verify(pedidoRepository).save(any(Pedido.class));
    }

    @Test
    public void crear_clienteInexistente_noAsignaRecursosYLanzaExcepcion() {
        when(clienteService.obtener("CUI_INVALIDO")).thenReturn(null);

        try {
            pedidoService.crear(ORIGEN, DESTINO, "CUI_INVALIDO",
                    CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verifyNoInteractions(repartidorService, vehiculoService,
                    almacenService, pedidoRepository);
        }
    }

    // si el vehiculo falla, el repartidor ya sacado de la cola debe liberarse
    @Test
    public void crear_vehiculoNoDisponible_liberaRepartidorYNotoAlmacen() {
        when(clienteService.obtener(CUI_CLIENTE)).thenReturn(cliente);
        when(repartidorService.asignar(CUI_REPARTIDOR)).thenReturn(repartidor);
        when(vehiculoService.asignar(PLACA_VEHICULO))
                .thenThrow(new IllegalArgumentException("Vehiculo no disponible"));

        try {
            pedidoService.crear(ORIGEN, DESTINO, CUI_CLIENTE,
                    CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(repartidorService).liberar(repartidor);
            verifyNoInteractions(almacenService, pedidoRepository);
        }
    }

    // si el almacen falla, se liberan tanto repartidor como vehiculo
    @Test
    public void crear_stockInsuficiente_liberaRepartidorYVehiculo() {
        when(clienteService.obtener(CUI_CLIENTE)).thenReturn(cliente);
        when(repartidorService.asignar(CUI_REPARTIDOR)).thenReturn(repartidor);
        when(vehiculoService.asignar(PLACA_VEHICULO)).thenReturn(vehiculo);
        when(almacenService.sacarCajas(NUM_CAJAS))
                .thenThrow(new IllegalStateException("Stock insuficiente"));

        try {
            pedidoService.crear(ORIGEN, DESTINO, CUI_CLIENTE,
                    CUI_REPARTIDOR, PLACA_VEHICULO, NUM_CAJAS);
            fail("Debia lanzar IllegalStateException");
        } catch (IllegalStateException excepcion) {
            verify(repartidorService).liberar(repartidor);
            verify(vehiculoService).liberar(vehiculo);
            verifyNoInteractions(pedidoRepository);
        }
    }

    @Test
    public void completar_pedidoPendiente_cambiaEstadoYLiberaRecursos() {
        Pedido pedido = new Pedido();
        pedido.setNumero(100);
        pedido.setEstado(Pedido.Estado.PENDIENTE);
        pedido.setRepartidor(repartidor);
        pedido.setVehiculo(vehiculo);
        when(pedidoRepository.findById(100)).thenReturn(pedido);

        Pedido resultado = pedidoService.completar(100);

        assertEquals("El estado debe ser COMPLETADO",
                Pedido.Estado.COMPLETADO, resultado.getEstado());
        verify(repartidorService).liberar(repartidor);
        verify(vehiculoService).liberar(vehiculo);
    }

    @Test
    public void completar_pedidoNoExiste_lanzaIllegalArgumentException() {
        when(pedidoRepository.findById(99999)).thenReturn(null);

        try {
            pedidoService.completar(99999);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(pedidoRepository).findById(99999);
            verifyNoInteractions(repartidorService, vehiculoService);
        }
    }

    @Test
    public void completar_pedidoYaCompletado_lanzaIllegalStateException() {
        Pedido pedidoCompletado = new Pedido();
        pedidoCompletado.setNumero(200);
        pedidoCompletado.setEstado(Pedido.Estado.COMPLETADO);
        when(pedidoRepository.findById(200)).thenReturn(pedidoCompletado);

        try {
            pedidoService.completar(200);
            fail("Debia lanzar IllegalStateException");
        } catch (IllegalStateException excepcion) {
            verifyNoInteractions(repartidorService, vehiculoService);
        }
    }

    @Test
    public void listarTodos_sinPedidos_delegaARepositorioYRetornaListaVacia() {
        when(pedidoRepository.findAll()).thenReturn(Collections.emptyList());

        List<Pedido> lista = pedidoService.listarTodos();

        assertTrue("Debe retornar lista vacia", lista.isEmpty());
        verify(pedidoRepository).findAll();
    }

    @Test
    public void listarTodos_conPedidos_retornaTodosLosPedidos() {
        Pedido p1 = new Pedido();
        p1.setNumero(100);
        Pedido p2 = new Pedido();
        p2.setNumero(101);
        when(pedidoRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<Pedido> lista = pedidoService.listarTodos();

        assertEquals("Debe retornar 2 pedidos", 2, lista.size());
    }
}
