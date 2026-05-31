package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.service.VehiculoService;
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
public class VehiculoControllerTest {

    @Mock
    private VehiculoService vehiculoService;

    @InjectMocks
    private VehiculoController vehiculoController;

    private static final String PLACA = "ABC-001";
    private static final String MARCA = "Toyota";
    private static final String MOD   = "Hilux";
    private static final String COL   = "Blanco";
    private static final int    ANIO  = 2022;
    private static final String TRANS = "Manual";

    private final Vehiculo vehiculoMock = new Vehiculo(PLACA, MARCA, MOD, COL, ANIO, TRANS);

    @Test
    public void registrarVehiculo_delegaAServicioYRetornaVehiculo() {
        when(vehiculoService.registrar(PLACA, MARCA, MOD, COL, ANIO, TRANS))
                .thenReturn(vehiculoMock);

        Vehiculo resultado = vehiculoController.registrarVehiculo(
                PLACA, MARCA, MOD, COL, ANIO, TRANS);

        assertNotNull("El resultado no debe ser nulo", resultado);
        assertEquals("La placa debe coincidir", PLACA, resultado.getPlaca());
        verify(vehiculoService).registrar(PLACA, MARCA, MOD, COL, ANIO, TRANS);
    }

    @Test
    public void registrarVehiculo_placaDuplicada_propagaExcepcionDelServicio() {
        when(vehiculoService.registrar(PLACA, MARCA, MOD, COL, ANIO, TRANS))
                .thenThrow(new IllegalArgumentException("El vehiculo ya existe: " + PLACA));

        try {
            vehiculoController.registrarVehiculo(PLACA, MARCA, MOD, COL, ANIO, TRANS);
            fail("Debia propagar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertTrue(excepcion.getMessage().contains(PLACA));
        }
    }

    @Test
    public void eliminarVehiculo_vehiculoExistente_delegaYRetornaTrue() {
        when(vehiculoService.eliminar(PLACA)).thenReturn(true);

        boolean resultado = vehiculoController.eliminarVehiculo(PLACA);

        assertTrue("Debe retornar true", resultado);
        verify(vehiculoService).eliminar(PLACA);
    }

    @Test
    public void eliminarVehiculo_vehiculoInexistente_retornaFalse() {
        when(vehiculoService.eliminar("ZZZ-999")).thenReturn(false);

        boolean resultado = vehiculoController.eliminarVehiculo("ZZZ-999");

        assertFalse("Debe retornar false", resultado);
    }

    @Test
    public void listarVehiculos_sinVehiculos_retornaListaVacia() {
        when(vehiculoService.listarTodos()).thenReturn(Collections.emptyList());

        List<Vehiculo> lista = vehiculoController.listarVehiculos();

        assertTrue("La lista debe estar vacia", lista.isEmpty());
        verify(vehiculoService).listarTodos();
    }

    @Test
    public void listarVehiculos_conVehiculos_retornaTodos() {
        when(vehiculoService.listarTodos()).thenReturn(Arrays.asList(
                vehiculoMock,
                new Vehiculo("XYZ-002", "Honda", "CR-V", "Gris", 2021, "Automatica")));

        List<Vehiculo> lista = vehiculoController.listarVehiculos();

        assertEquals("Debe retornar 2 vehiculos", 2, lista.size());
    }
}
