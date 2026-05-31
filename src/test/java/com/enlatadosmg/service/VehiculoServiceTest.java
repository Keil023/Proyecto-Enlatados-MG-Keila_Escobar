package com.enlatadosmg.service;

import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.repository.VehiculoRepository;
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
public class VehiculoServiceTest {

    @Mock
    private VehiculoRepository vehiculoRepository;

    @InjectMocks
    private VehiculoService vehiculoService;

    private static final String PLACA       = "ABC-001";
    private static final String MARCA       = "Toyota";
    private static final String MODELO      = "Hilux";
    private static final String COLOR       = "Blanco";
    private static final int    ANIO        = 2022;
    private static final String TRANSMISION = "Manual";

    private final Vehiculo vehiculoMock =
            new Vehiculo(PLACA, MARCA, MODELO, COLOR, ANIO, TRANSMISION);

    @Test
    public void registrar_placaNueva_invocaExistsByIdYSave() {
        when(vehiculoRepository.existsById(PLACA)).thenReturn(false);
        when(vehiculoRepository.save(any(Vehiculo.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        vehiculoService.registrar(PLACA, MARCA, MODELO, COLOR, ANIO, TRANSMISION);

        verify(vehiculoRepository).existsById(PLACA);
        verify(vehiculoRepository).save(any(Vehiculo.class));
    }

    @Test
    public void registrar_placaNueva_retornaVehiculoConDatosCorrectos() {
        when(vehiculoRepository.existsById(PLACA)).thenReturn(false);
        when(vehiculoRepository.save(any(Vehiculo.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Vehiculo resultado = vehiculoService.registrar(
                PLACA, MARCA, MODELO, COLOR, ANIO, TRANSMISION);

        assertNotNull("El vehiculo no debe ser nulo", resultado);
        assertEquals("La placa debe coincidir", PLACA, resultado.getPlaca());
        assertEquals("La marca debe coincidir", MARCA, resultado.getMarca());
        assertEquals("El anio debe coincidir",  ANIO,  resultado.getAnio());
    }

    @Test
    public void registrar_placaDuplicada_noInvocaSaveYLanzaExcepcion() {
        when(vehiculoRepository.existsById(PLACA)).thenReturn(true);

        try {
            vehiculoService.registrar(PLACA, MARCA, MODELO, COLOR, ANIO, TRANSMISION);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(vehiculoRepository, never()).save(any(Vehiculo.class));
        }
    }

    @Test
    public void asignar_vehiculoDisponible_invocaSacarParaAsignarYRetornaVehiculo() {
        when(vehiculoRepository.sacarParaAsignar(PLACA)).thenReturn(vehiculoMock);

        Vehiculo resultado = vehiculoService.asignar(PLACA);

        assertNotNull("El vehiculo asignado no debe ser nulo", resultado);
        assertEquals("La placa debe coincidir", PLACA, resultado.getPlaca());
        verify(vehiculoRepository).sacarParaAsignar(PLACA);
    }

    @Test
    public void asignar_vehiculoNoDisponible_lanzaIllegalArgumentException() {
        when(vehiculoRepository.sacarParaAsignar("ZZZ-999")).thenReturn(null);

        try {
            vehiculoService.asignar("ZZZ-999");
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertTrue("El mensaje debe contener la placa invalida",
                    excepcion.getMessage().contains("ZZZ-999"));
        }
    }

    @Test
    public void liberar_vehiculoAsignado_invocaLiberarEnRepositorio() {
        vehiculoService.liberar(vehiculoMock);

        verify(vehiculoRepository).liberar(vehiculoMock);
    }

    @Test
    public void eliminar_vehiculoExistente_delegaARepositorioYRetornaTrue() {
        when(vehiculoRepository.deleteById(PLACA)).thenReturn(true);

        boolean resultado = vehiculoService.eliminar(PLACA);

        assertTrue("Debe retornar true", resultado);
        verify(vehiculoRepository).deleteById(PLACA);
    }

    @Test
    public void eliminar_vehiculoInexistente_retornaFalse() {
        when(vehiculoRepository.deleteById("ZZZ-999")).thenReturn(false);

        boolean resultado = vehiculoService.eliminar("ZZZ-999");

        assertFalse("Debe retornar false", resultado);
    }

    @Test
    public void listarTodos_sinVehiculos_retornaListaVacia() {
        when(vehiculoRepository.findAll()).thenReturn(Collections.emptyList());

        List<Vehiculo> lista = vehiculoService.listarTodos();

        assertTrue("Debe retornar lista vacia", lista.isEmpty());
        verify(vehiculoRepository).findAll();
    }

    @Test
    public void listarTodos_dosVehiculos_retornaAmbos() {
        List<Vehiculo> esperados = Arrays.asList(
                vehiculoMock,
                new Vehiculo("XYZ-002", "Honda", "CR-V", "Gris", 2021, "Automatica"));
        when(vehiculoRepository.findAll()).thenReturn(esperados);

        List<Vehiculo> lista = vehiculoService.listarTodos();

        assertEquals("Debe retornar 2 vehiculos", 2, lista.size());
    }
}
