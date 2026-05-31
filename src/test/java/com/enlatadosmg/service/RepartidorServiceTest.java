package com.enlatadosmg.service;

import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.repository.RepartidorRepository;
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
public class RepartidorServiceTest {

    @Mock
    private RepartidorRepository repartidorRepository;

    @InjectMocks
    private RepartidorService repartidorService;

    private static final String CUI      = "2000000000101";
    private static final String NOMBRE   = "Carlos";
    private static final String APELLIDO = "Ruiz";
    private static final String LICENCIA = "A-001";
    private static final String TELEFONO = "55552222";

    private final Repartidor repartidorMock =
            new Repartidor(CUI, NOMBRE, APELLIDO, LICENCIA, TELEFONO);

    @Test
    public void registrar_cuiNuevo_invocaExistsByIdYSave() {
        when(repartidorRepository.existsById(CUI)).thenReturn(false);
        when(repartidorRepository.save(any(Repartidor.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        repartidorService.registrar(CUI, NOMBRE, APELLIDO, LICENCIA, TELEFONO);

        verify(repartidorRepository).existsById(CUI);
        verify(repartidorRepository).save(any(Repartidor.class));
    }

    @Test
    public void registrar_cuiNuevo_retornaRepartidorConDatosCorrectos() {
        when(repartidorRepository.existsById(CUI)).thenReturn(false);
        when(repartidorRepository.save(any(Repartidor.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Repartidor resultado = repartidorService.registrar(
                CUI, NOMBRE, APELLIDO, LICENCIA, TELEFONO);

        assertNotNull("El repartidor no debe ser nulo", resultado);
        assertEquals("El CUI debe coincidir",      CUI,      resultado.getCui());
        assertEquals("La licencia debe coincidir", LICENCIA, resultado.getLicencia());
    }

    @Test
    public void registrar_cuiDuplicado_noInvocaSaveYLanzaExcepcion() {
        when(repartidorRepository.existsById(CUI)).thenReturn(true);

        try {
            repartidorService.registrar(CUI, NOMBRE, APELLIDO, LICENCIA, TELEFONO);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(repartidorRepository, never()).save(any(Repartidor.class));
        }
    }

    @Test
    public void asignar_repartidorDisponible_invocaSacarParaAsignarYRetornaRepartidor() {
        when(repartidorRepository.sacarParaAsignar(CUI)).thenReturn(repartidorMock);

        Repartidor resultado = repartidorService.asignar(CUI);

        assertNotNull("El repartidor asignado no debe ser nulo", resultado);
        assertEquals("El CUI debe coincidir", CUI, resultado.getCui());
        verify(repartidorRepository).sacarParaAsignar(CUI);
    }

    @Test
    public void asignar_repartidorNoDisponible_lanzaIllegalArgumentException() {
        when(repartidorRepository.sacarParaAsignar("CUI_INVALIDO")).thenReturn(null);

        try {
            repartidorService.asignar("CUI_INVALIDO");
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertTrue("El mensaje debe indicar que no esta disponible",
                    excepcion.getMessage().contains("CUI_INVALIDO"));
        }
    }

    @Test
    public void liberar_repartidorAsignado_invocaEncolaEnRepositorio() {
        repartidorService.liberar(repartidorMock);

        verify(repartidorRepository).liberar(repartidorMock);
    }

    @Test
    public void eliminar_repartidorExistente_delegaARepositorioYRetornaTrue() {
        when(repartidorRepository.deleteById(CUI)).thenReturn(true);

        boolean resultado = repartidorService.eliminar(CUI);

        assertTrue("Debe retornar true", resultado);
        verify(repartidorRepository).deleteById(CUI);
    }

    @Test
    public void eliminar_repartidorInexistente_retornaFalse() {
        when(repartidorRepository.deleteById("CUI_INVALIDO")).thenReturn(false);

        boolean resultado = repartidorService.eliminar("CUI_INVALIDO");

        assertFalse("Debe retornar false", resultado);
    }

    @Test
    public void listarTodos_sinRepartidores_retornaListaVacia() {
        when(repartidorRepository.findAll()).thenReturn(Collections.emptyList());

        List<Repartidor> lista = repartidorService.listarTodos();

        assertTrue("Debe retornar lista vacia", lista.isEmpty());
        verify(repartidorRepository).findAll();
    }

    @Test
    public void listarTodos_dosRepartidores_retornaAmbos() {
        List<Repartidor> esperados = Arrays.asList(
                repartidorMock,
                new Repartidor("2000000000202", "Luisa", "Paz", "B-002", "5556"));
        when(repartidorRepository.findAll()).thenReturn(esperados);

        List<Repartidor> lista = repartidorService.listarTodos();

        assertEquals("Debe retornar 2 repartidores", 2, lista.size());
    }
}
