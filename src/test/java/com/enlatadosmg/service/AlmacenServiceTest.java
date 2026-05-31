package com.enlatadosmg.service;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.repository.AlmacenRepository;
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
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AlmacenServiceTest {

    @Mock
    private AlmacenRepository almacenRepository;

    @InjectMocks
    private AlmacenService almacenService;

    private static final Caja CAJA_1 = new Caja(1, LocalDateTime.now());
    private static final Caja CAJA_2 = new Caja(2, LocalDateTime.now());
    private static final Caja CAJA_3 = new Caja(3, LocalDateTime.now());

    @Test
    public void agregarCajas_cantidadPositiva_delegaAlRepositorioYRetornaListaCreada() {
        List<Caja> cajasCreadas = Arrays.asList(CAJA_1, CAJA_2);
        when(almacenRepository.agregarCajas(2)).thenReturn(cajasCreadas);

        List<Caja> resultado = almacenService.agregarCajas(2);

        assertNotNull("La lista no debe ser nula", resultado);
        assertEquals("Deben crearse 2 cajas", 2, resultado.size());
        verify(almacenRepository).agregarCajas(2);
    }

    @Test
    public void agregarCajas_cantidadCero_noInvocaRepositorioYLanzaExcepcion() {
        try {
            almacenService.agregarCajas(0);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verifyNoInteractions(almacenRepository);
        }
    }

    @Test
    public void agregarCajas_cantidadNegativa_noInvocaRepositorioYLanzaExcepcion() {
        try {
            almacenService.agregarCajas(-10);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verifyNoInteractions(almacenRepository);
        }
    }

    @Test
    public void sacarCajas_stockSuficiente_delegaAlRepositorioYRetornaCajas() {
        List<Caja> cajasSacadas = Arrays.asList(CAJA_3, CAJA_2);
        when(almacenRepository.sacarCajas(2)).thenReturn(cajasSacadas);

        List<Caja> resultado = almacenService.sacarCajas(2);

        assertNotNull("La lista no debe ser nula", resultado);
        assertEquals("Deben sacarse 2 cajas", 2, resultado.size());
        verify(almacenRepository).sacarCajas(2);
    }

    @Test
    public void sacarCajas_stockInsuficiente_lanzaIllegalStateException() {
        when(almacenRepository.sacarCajas(50)).thenReturn(null);
        when(almacenRepository.count()).thenReturn(3);

        try {
            almacenService.sacarCajas(50);
            fail("Debia lanzar IllegalStateException");
        } catch (IllegalStateException excepcion) {
            assertTrue("El mensaje debe indicar el stock disponible",
                    excepcion.getMessage().contains("3"));
            verify(almacenRepository).sacarCajas(50);
            verify(almacenRepository).count();
        }
    }

    @Test
    public void sacarCajas_almacenVacio_lanzaIllegalStateException() {
        when(almacenRepository.sacarCajas(1)).thenReturn(null);
        when(almacenRepository.count()).thenReturn(0);

        try {
            almacenService.sacarCajas(1);
            fail("Debia lanzar IllegalStateException");
        } catch (IllegalStateException excepcion) {
            assertTrue("El mensaje debe indicar stock 0",
                    excepcion.getMessage().contains("0"));
        }
    }

    @Test
    public void sacarCajas_cantidadCero_noInvocaRepositorioYLanzaExcepcion() {
        try {
            almacenService.sacarCajas(0);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verifyNoInteractions(almacenRepository);
        }
    }

    @Test
    public void devolverCajas_listaValida_delegaAlRepositorio() {
        List<Caja> cajas = Arrays.asList(CAJA_1, CAJA_2);

        almacenService.devolverCajas(cajas);

        verify(almacenRepository).devolverCajas(cajas);
    }

    @Test
    public void contarCajas_delegaAlRepositorioYRetornaStock() {
        when(almacenRepository.count()).thenReturn(42);

        int resultado = almacenService.contarCajas();

        assertEquals("Debe retornar el stock del repositorio", 42, resultado);
        verify(almacenRepository).count();
    }

    @Test
    public void listarCajas_delegaAlRepositorioYRetornaLista() {
        List<Caja> cajasEsperadas = Arrays.asList(CAJA_3, CAJA_2, CAJA_1);
        when(almacenRepository.findAll()).thenReturn(cajasEsperadas);

        List<Caja> resultado = almacenService.listarCajas();

        assertEquals("Debe retornar la lista del repositorio", 3, resultado.size());
        verify(almacenRepository).findAll();
    }

    @Test
    public void listarCajas_almacenVacio_retornaListaVacia() {
        when(almacenRepository.findAll()).thenReturn(Collections.emptyList());

        List<Caja> resultado = almacenService.listarCajas();

        assertTrue("Debe retornar lista vacia", resultado.isEmpty());
    }
}
