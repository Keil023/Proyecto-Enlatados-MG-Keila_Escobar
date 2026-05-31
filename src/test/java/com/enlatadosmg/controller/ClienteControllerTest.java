package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.service.ClienteService;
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
public class ClienteControllerTest {

    @Mock
    private ClienteService clienteService;

    @InjectMocks
    private ClienteController clienteController;

    private static final String CUI  = "1000000000101";
    private static final String NOM  = "Ana";
    private static final String APE  = "Lopez";
    private static final String TEL  = "55551111";
    private static final String DIR  = "Zona 1";

    private final Cliente clienteMock = new Cliente(CUI, NOM, APE, TEL, DIR);

    @Test
    public void registrarCliente_delegaAServicioYRetornaCliente() {
        when(clienteService.registrar(CUI, NOM, APE, TEL, DIR)).thenReturn(clienteMock);

        Cliente resultado = clienteController.registrarCliente(CUI, NOM, APE, TEL, DIR);

        assertNotNull("El resultado no debe ser nulo", resultado);
        assertEquals("El CUI debe coincidir", CUI, resultado.getCui());
        verify(clienteService).registrar(CUI, NOM, APE, TEL, DIR);
    }

    @Test
    public void registrarCliente_cuiDuplicado_propagaExcepcionDelServicio() {
        when(clienteService.registrar(CUI, NOM, APE, TEL, DIR))
                .thenThrow(new IllegalArgumentException("El cliente ya existe: " + CUI));

        try {
            clienteController.registrarCliente(CUI, NOM, APE, TEL, DIR);
            fail("Debia propagar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertTrue("El mensaje debe mencionar el CUI",
                    excepcion.getMessage().contains(CUI));
        }
    }

    @Test
    public void eliminarCliente_clienteExistente_delegaYRetornaTrue() {
        when(clienteService.eliminar(CUI)).thenReturn(true);

        boolean resultado = clienteController.eliminarCliente(CUI);

        assertTrue("Debe retornar true", resultado);
        verify(clienteService).eliminar(CUI);
    }

    @Test
    public void eliminarCliente_clienteInexistente_retornaFalse() {
        when(clienteService.eliminar("CUI_INVALIDO")).thenReturn(false);

        boolean resultado = clienteController.eliminarCliente("CUI_INVALIDO");

        assertFalse("Debe retornar false", resultado);
    }

    @Test
    public void listarClientes_sinClientes_retornaListaVacia() {
        when(clienteService.listarTodos()).thenReturn(Collections.emptyList());

        List<Cliente> lista = clienteController.listarClientes();

        assertTrue("La lista debe estar vacia", lista.isEmpty());
        verify(clienteService).listarTodos();
    }

    @Test
    public void listarClientes_conClientes_retornaTodosOrdenadosPorCui() {
        List<Cliente> esperados = Arrays.asList(
                new Cliente("1000", "A", "B", "1", "Z1"),
                new Cliente("2000", "C", "D", "2", "Z2"));
        when(clienteService.listarTodos()).thenReturn(esperados);

        List<Cliente> lista = clienteController.listarClientes();

        assertEquals("Debe retornar 2 clientes", 2, lista.size());
        assertEquals("Primer CUI debe ser 1000", "1000", lista.get(0).getCui());
    }
}
