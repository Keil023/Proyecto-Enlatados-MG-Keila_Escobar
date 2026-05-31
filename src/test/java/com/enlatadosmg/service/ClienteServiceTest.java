package com.enlatadosmg.service;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.repository.ClienteRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private static final String CUI       = "1000000000101";
    private static final String NOMBRE    = "Ana";
    private static final String APELLIDO  = "Lopez";
    private static final String TELEFONO  = "55551111";
    private static final String DIRECCION = "Zona 1, Guatemala";

    @Test
    public void registrar_cuiNuevo_invocaExistsByIdYSave() {
        when(clienteRepository.existsById(CUI)).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        clienteService.registrar(CUI, NOMBRE, APELLIDO, TELEFONO, DIRECCION);

        verify(clienteRepository).existsById(CUI);
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    public void registrar_cuiNuevo_retornaClienteConDatosCorrectos() {
        when(clienteRepository.existsById(CUI)).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Cliente resultado = clienteService.registrar(
                CUI, NOMBRE, APELLIDO, TELEFONO, DIRECCION);

        assertNotNull("El cliente no debe ser nulo", resultado);
        assertEquals("El CUI debe coincidir",       CUI,       resultado.getCui());
        assertEquals("El nombre debe coincidir",    NOMBRE,    resultado.getNombre());
        assertEquals("El apellido debe coincidir",  APELLIDO,  resultado.getApellido());
        assertEquals("El telefono debe coincidir",  TELEFONO,  resultado.getTelefono());
        assertEquals("La direccion debe coincidir", DIRECCION, resultado.getDireccion());
    }

    @Test
    public void registrar_cuiDuplicado_noInvocaSaveYLanzaExcepcion() {
        when(clienteRepository.existsById(CUI)).thenReturn(true);

        try {
            clienteService.registrar(CUI, NOMBRE, APELLIDO, TELEFONO, DIRECCION);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(clienteRepository, never()).save(any(Cliente.class));
        }
    }

    @Test
    public void obtener_clienteExistente_delegaARepositorioYRetornaCliente() {
        Cliente clienteEsperado = new Cliente(CUI, NOMBRE, APELLIDO, TELEFONO, DIRECCION);
        when(clienteRepository.findById(CUI)).thenReturn(clienteEsperado);

        Cliente resultado = clienteService.obtener(CUI);

        assertNotNull("Debe retornar el cliente", resultado);
        assertEquals("El CUI debe coincidir", CUI, resultado.getCui());
        verify(clienteRepository).findById(CUI);
    }

    @Test
    public void obtener_cuiInexistente_retornaNull() {
        when(clienteRepository.findById("9999999999999")).thenReturn(null);

        Cliente resultado = clienteService.obtener("9999999999999");

        assertNull("Buscar CUI inexistente en el arbol debe retornar null", resultado);
        verify(clienteRepository).findById("9999999999999");
    }

    @Test
    public void eliminar_clienteExistente_delegaARepositorioYRetornaTrue() {
        when(clienteRepository.deleteById(CUI)).thenReturn(true);

        boolean resultado = clienteService.eliminar(CUI);

        assertTrue("Debe retornar true al eliminar cliente existente", resultado);
        verify(clienteRepository).deleteById(CUI);
    }

    @Test
    public void eliminar_clienteInexistente_retornaFalse() {
        when(clienteRepository.deleteById("CUI_INVALIDO")).thenReturn(false);

        boolean resultado = clienteService.eliminar("CUI_INVALIDO");

        assertFalse("Debe retornar false si el cliente no existe", resultado);
    }

    @Test
    public void listarTodos_sinClientes_delegaARepositorioYRetornaListaVacia() {
        when(clienteRepository.findAll()).thenReturn(Collections.emptyList());

        List<Cliente> lista = clienteService.listarTodos();

        assertNotNull("La lista no debe ser nula", lista);
        assertTrue("Debe retornar lista vacia", lista.isEmpty());
        verify(clienteRepository).findAll();
    }

    @Test
    public void listarTodos_tresClientes_retornaListaCompletataMockitoOrdenadaPorRepositorio() {
        List<Cliente> esperados = Arrays.asList(
                new Cliente("1000", "Ana",    "Lopez",  "555", "Zona 1"),
                new Cliente("2000", "Beatriz","Mendez", "666", "Zona 2"),
                new Cliente("3000", "Carlos", "Ruiz",   "777", "Zona 3"));
        when(clienteRepository.findAll()).thenReturn(esperados);

        List<Cliente> lista = clienteService.listarTodos();

        assertEquals("Debe retornar 3 clientes", 3, lista.size());
        assertEquals("El primer CUI debe ser 1000", "1000", lista.get(0).getCui());
    }
}
