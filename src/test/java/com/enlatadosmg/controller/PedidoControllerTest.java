package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Pedido;
import com.enlatadosmg.service.PedidoService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @InjectMocks
    private PedidoController pedidoController;

    private static final String ORIGEN   = "Guatemala";
    private static final String DESTINO  = "Quetzaltenango";
    private static final String CUI_CLI  = "1000000000101";
    private static final String CUI_REP  = "2000000000101";
    private static final String PLACA    = "ABC-001";
    private static final int    CAJAS    = 5;

    @Test
    public void crearPedido_delegaAPedidoServiceConParametrosCorrectos() {
        Pedido pedidoEsperado = new Pedido();
        pedidoEsperado.setNumero(100);
        when(pedidoService.crear(ORIGEN, DESTINO, CUI_CLI, CUI_REP, PLACA, CAJAS))
                .thenReturn(pedidoEsperado);

        Pedido resultado = pedidoController.crearPedido(
                ORIGEN, DESTINO, CUI_CLI, CUI_REP, PLACA, CAJAS);

        assertNotNull("El resultado no debe ser nulo", resultado);
        assertEquals("El numero debe coincidir", 100, resultado.getNumero());
        verify(pedidoService).crear(ORIGEN, DESTINO, CUI_CLI, CUI_REP, PLACA, CAJAS);
    }

    @Test
    public void crearPedido_propagaExcepcionDelServicio() {
        when(pedidoService.crear(anyString(), anyString(), anyString(),
                anyString(), anyString(), anyInt()))
                .thenThrow(new IllegalArgumentException("Cliente no existe"));

        try {
            pedidoController.crearPedido(ORIGEN, DESTINO, CUI_CLI, CUI_REP, PLACA, CAJAS);
            fail("Debia propagar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertEquals("Cliente no existe", excepcion.getMessage());
        }
    }

    @Test
    public void completarPedido_delegaAPedidoServiceConNumeroCorrectoYRetornaPedido() {
        Pedido pedidoCompletado = new Pedido();
        pedidoCompletado.setNumero(100);
        pedidoCompletado.setEstado(Pedido.Estado.COMPLETADO);
        when(pedidoService.completar(100)).thenReturn(pedidoCompletado);

        Pedido resultado = pedidoController.completarPedido(100);

        assertEquals("El estado debe ser COMPLETADO",
                Pedido.Estado.COMPLETADO, resultado.getEstado());
        verify(pedidoService).completar(100);
    }

    @Test
    public void obtenerPedido_pedidoExistente_delegaYRetornaPedido() {
        Pedido pedidoEsperado = new Pedido();
        pedidoEsperado.setNumero(100);
        when(pedidoService.obtener(100)).thenReturn(pedidoEsperado);

        Pedido resultado = pedidoController.obtenerPedido(100);

        assertNotNull("El pedido no debe ser nulo", resultado);
        verify(pedidoService).obtener(100);
    }

    @Test
    public void obtenerPedido_pedidoInexistente_retornaNull() {
        when(pedidoService.obtener(99999)).thenReturn(null);

        Pedido resultado = pedidoController.obtenerPedido(99999);

        assertNull("Pedido inexistente debe retornar null", resultado);
    }

    @Test
    public void listarPedidos_sinPedidos_retornaListaVacia() {
        when(pedidoService.listarTodos()).thenReturn(Collections.emptyList());

        List<Pedido> lista = pedidoController.listarPedidos();

        assertTrue("La lista debe estar vacia", lista.isEmpty());
        verify(pedidoService).listarTodos();
    }

    @Test
    public void listarPedidos_conPedidos_retornaTodosLosPedidos() {
        Pedido p1 = new Pedido(); p1.setNumero(100);
        Pedido p2 = new Pedido(); p2.setNumero(101);
        when(pedidoService.listarTodos()).thenReturn(Arrays.asList(p1, p2));

        List<Pedido> lista = pedidoController.listarPedidos();

        assertEquals("Debe retornar 2 pedidos", 2, lista.size());
    }
}
