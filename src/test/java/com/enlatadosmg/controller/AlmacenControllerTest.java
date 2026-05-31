package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Caja;
import com.enlatadosmg.service.AlmacenService;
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
public class AlmacenControllerTest {

    @Mock
    private AlmacenService almacenService;

    @InjectMocks
    private AlmacenController almacenController;

    private static final Caja CAJA_A = new Caja(3, LocalDateTime.now());
    private static final Caja CAJA_B = new Caja(2, LocalDateTime.now());

    @Test
    public void agregarCajas_cantidadValida_delegaAServicioYRetornaListaCreada() {
        List<Caja> cajasCreadas = Arrays.asList(CAJA_A, CAJA_B);
        when(almacenService.agregarCajas(2)).thenReturn(cajasCreadas);

        List<Caja> resultado = almacenController.agregarCajas(2);

        assertNotNull("La lista no debe ser nula", resultado);
        assertEquals("Deben haberse creado 2 cajas", 2, resultado.size());
        verify(almacenService).agregarCajas(2);
    }

    @Test
    public void agregarCajas_cantidadInvalida_propagaExcepcionDelServicio() {
        when(almacenService.agregarCajas(0))
                .thenThrow(new IllegalArgumentException("La cantidad debe ser mayor a cero"));

        try {
            almacenController.agregarCajas(0);
            fail("Debia propagar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(almacenService).agregarCajas(0);
        }
    }

    @Test
    public void listarCajas_almacenVacio_retornaListaVacia() {
        when(almacenService.listarCajas()).thenReturn(Collections.emptyList());

        List<Caja> lista = almacenController.listarCajas();

        assertTrue("La lista debe estar vacia", lista.isEmpty());
        verify(almacenService).listarCajas();
    }

    @Test
    public void listarCajas_conStock_retornaTodasLasCajas() {
        when(almacenService.listarCajas()).thenReturn(Arrays.asList(CAJA_A, CAJA_B));

        List<Caja> lista = almacenController.listarCajas();

        assertEquals("Debe retornar 2 cajas", 2, lista.size());
    }

    @Test
    public void contarCajas_delegaAServicioYRetornaStockActual() {
        when(almacenService.contarCajas()).thenReturn(25);

        int resultado = almacenController.contarCajas();

        assertEquals("Debe retornar el stock del servicio", 25, resultado);
        verify(almacenService).contarCajas();
    }

    @Test
    public void contarCajas_almacenVacio_retornaCero() {
        when(almacenService.contarCajas()).thenReturn(0);

        int resultado = almacenController.contarCajas();

        assertEquals("Almacen vacio debe retornar 0", 0, resultado);
    }
}
