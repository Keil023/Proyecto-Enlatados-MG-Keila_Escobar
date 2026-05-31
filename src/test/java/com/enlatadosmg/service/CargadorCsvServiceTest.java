package com.enlatadosmg.service;

import com.enlatadosmg.entity.Cliente;
import com.enlatadosmg.entity.Repartidor;
import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.entity.Vehiculo;
import com.enlatadosmg.service.CargadorCsvService.ResultadoCarga;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class CargadorCsvServiceTest {

    @Mock private UsuarioService     usuarioService;
    @Mock private ClienteService     clienteService;
    @Mock private RepartidorService  repartidorService;
    @Mock private VehiculoService    vehiculoService;

    @InjectMocks
    private CargadorCsvService cargadorCsvService;

    private static InputStream flujoDesde(String contenido) {
        return new ByteArrayInputStream(contenido.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void cargarUsuarios_csvValido_registraTodosLosUsuarios() {
        String csv = "12345;Juan;Arevalo;pass1\n45678;Maria;Lopez;pass2\n";
        when(usuarioService.registrar(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> new Usuario(
                        inv.getArgument(0), inv.getArgument(1),
                        inv.getArgument(2), inv.getArgument(3)));

        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        assertEquals("Deben registrarse 2 usuarios", 2, resultado.getExitosos());
        assertEquals("No debe haber omitidos",        0, resultado.getOmitidos());
        assertEquals("No debe haber errores",         0, resultado.getErrores());
        verify(usuarioService, times(2))
                .registrar(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void cargarUsuarios_columnasInsuficientes_registraErrorSinDetener() {
        // linea 1 invalida (2 columnas), linea 2 valida (4 columnas)
        String csv = "12345;Juan\n45678;Maria;Lopez;pass2\n";
        when(usuarioService.registrar(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> new Usuario(
                        inv.getArgument(0), inv.getArgument(1),
                        inv.getArgument(2), inv.getArgument(3)));

        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        assertEquals("Solo 1 usuario debe registrarse", 1, resultado.getExitosos());
        assertEquals("Debe haber 1 error de formato",   1, resultado.getErrores());
        assertFalse("La bitacora no debe estar vacia", resultado.getBitacora().isEmpty());
        assertTrue("El mensaje debe indicar ERROR",
                resultado.getBitacora().get(0).startsWith("[ERROR]"));
    }

    @Test
    public void cargarUsuarios_registroDuplicado_seOmiteSinDetener() {
        String csv = "12345;Juan;Arevalo;pass1\n12345;Juan;Arevalo;pass1\n";
        when(usuarioService.registrar("12345", "Juan", "Arevalo", "pass1"))
                .thenReturn(new Usuario("12345", "Juan", "Arevalo", "pass1"))
                .thenThrow(new IllegalArgumentException("El usuario ya existe: 12345"));

        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        assertEquals("Solo 1 usuario exitoso", 1, resultado.getExitosos());
        assertEquals("1 omitido por duplicado", 1, resultado.getOmitidos());
        assertTrue("La bitacora debe contener [OMITIDO]",
                resultado.getBitacora().stream()
                        .anyMatch(m -> m.startsWith("[OMITIDO]")));
    }

    @Test
    public void cargarUsuarios_lineasVaciasYComentarios_sonIgnorados() {
        String csv = "\n# Cabecera de ejemplo\n12345;Juan;Arevalo;pass1\n\n";
        when(usuarioService.registrar(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> new Usuario(
                        inv.getArgument(0), inv.getArgument(1),
                        inv.getArgument(2), inv.getArgument(3)));

        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        assertEquals("Solo 1 usuario real debe procesarse", 1, resultado.getExitosos());
        assertFalse("No deben reportarse problemas",         resultado.tieneProblemas());
    }

    @Test
    public void cargarUsuarios_csvVacio_retornaContadoresEnCero() {
        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(""));

        assertEquals(0, resultado.getExitosos());
        assertEquals(0, resultado.getOmitidos());
        assertEquals(0, resultado.getErrores());
        verifyNoInteractions(usuarioService);
    }

    @Test
    public void cargarUsuarios_pasaParametrosCorrectosAlServicio() {
        String csv = "99999;Admin;Sistema;admin123\n";
        when(usuarioService.registrar("99999", "Admin", "Sistema", "admin123"))
                .thenReturn(new Usuario("99999", "Admin", "Sistema", "admin123"));

        cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        verify(usuarioService).registrar("99999", "Admin", "Sistema", "admin123");
    }

    @Test
    public void cargarClientes_csvValido_registraTodosLosClientes() {
        String csv = "1000000000101;Ana;Lopez;55551111;Zona 1\n"
                   + "2000000000101;Luis;Ruiz;55552222;Zona 2\n";
        when(clienteService.registrar(anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenAnswer(inv -> new Cliente(
                        inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                        inv.getArgument(3), inv.getArgument(4)));

        ResultadoCarga resultado = cargadorCsvService.cargarClientes(flujoDesde(csv));

        assertEquals("Deben registrarse 2 clientes", 2, resultado.getExitosos());
        assertEquals(0, resultado.getErrores());
        verify(clienteService, times(2))
                .registrar(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    public void cargarClientes_pasaParametrosCorrectosAlServicio() {
        String csv = "2547896320101;Pedro;Ramirez;55551234;5a Avenida 12-34 Zona 1\n";
        when(clienteService.registrar(
                "2547896320101", "Pedro", "Ramirez", "55551234", "5a Avenida 12-34 Zona 1"))
                .thenReturn(new Cliente(
                        "2547896320101", "Pedro", "Ramirez", "55551234", "5a Avenida 12-34 Zona 1"));

        cargadorCsvService.cargarClientes(flujoDesde(csv));

        verify(clienteService).registrar(
                "2547896320101", "Pedro", "Ramirez", "55551234", "5a Avenida 12-34 Zona 1");
    }

    @Test
    public void cargarClientes_columnasInsuficientes_registraError() {
        String csv = "1000000000101;Ana\n";

        ResultadoCarga resultado = cargadorCsvService.cargarClientes(flujoDesde(csv));

        assertEquals("No debe haber exitosos", 0, resultado.getExitosos());
        assertEquals("Debe haber 1 error",     1, resultado.getErrores());
        verifyNoInteractions(clienteService);
    }

    @Test
    public void cargarRepartidores_csvValido_registraTodosLosRepartidores() {
        String csv = "1111111110101;Jorge;Perez;A;55001111\n"
                   + "2222222220202;Carlos;Mendoza;B;55002222\n";
        when(repartidorService.registrar(anyString(), anyString(), anyString(),
                anyString(), anyString()))
                .thenAnswer(inv -> new Repartidor(
                        inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                        inv.getArgument(3), inv.getArgument(4)));

        ResultadoCarga resultado =
                cargadorCsvService.cargarRepartidores(flujoDesde(csv));

        assertEquals("Deben registrarse 2 repartidores", 2, resultado.getExitosos());
        assertEquals(0, resultado.getErrores());
    }

    @Test
    public void cargarRepartidores_pasaParametrosCorrectosAlServicio() {
        String csv = "1111111110101;Jorge;Perez;A;55001111\n";
        when(repartidorService.registrar(
                "1111111110101", "Jorge", "Perez", "A", "55001111"))
                .thenReturn(new Repartidor(
                        "1111111110101", "Jorge", "Perez", "A", "55001111"));

        cargadorCsvService.cargarRepartidores(flujoDesde(csv));

        verify(repartidorService).registrar(
                "1111111110101", "Jorge", "Perez", "A", "55001111");
    }

    @Test
    public void cargarVehiculos_csvValido_registraTodosLosVehiculos() {
        String csv = "P-123ABC;Toyota;Dyna;Blanco;2020;Mecanico\n"
                   + "P-456DEF;Nissan;UD;Azul;2021;Mecanico\n";
        when(vehiculoService.registrar(anyString(), anyString(), anyString(),
                anyString(), anyInt(), anyString()))
                .thenAnswer(inv -> new Vehiculo(
                        inv.getArgument(0), inv.getArgument(1), inv.getArgument(2),
                        inv.getArgument(3), inv.getArgument(4), inv.getArgument(5)));

        ResultadoCarga resultado = cargadorCsvService.cargarVehiculos(flujoDesde(csv));

        assertEquals("Deben registrarse 2 vehiculos", 2, resultado.getExitosos());
        assertEquals(0, resultado.getErrores());
    }

    @Test
    public void cargarVehiculos_pasaParametrosCorrectosAlServicio() {
        String csv = "P-123ABC;Toyota;Dyna;Blanco;2020;Mecanico\n";
        when(vehiculoService.registrar(
                "P-123ABC", "Toyota", "Dyna", "Blanco", 2020, "Mecanico"))
                .thenReturn(new Vehiculo(
                        "P-123ABC", "Toyota", "Dyna", "Blanco", 2020, "Mecanico"));

        cargadorCsvService.cargarVehiculos(flujoDesde(csv));

        verify(vehiculoService).registrar(
                "P-123ABC", "Toyota", "Dyna", "Blanco", 2020, "Mecanico");
    }

    @Test
    public void cargarVehiculos_anioInvalido_registraErrorFormatoSinDetener() {
        // linea 1 tiene anio invalido, linea 2 es valida
        String csv = "P-123ABC;Toyota;Dyna;Blanco;NO_ES_ANIO;Mecanico\n"
                   + "P-456DEF;Nissan;UD;Azul;2021;Mecanico\n";
        when(vehiculoService.registrar(
                "P-456DEF", "Nissan", "UD", "Azul", 2021, "Mecanico"))
                .thenReturn(new Vehiculo(
                        "P-456DEF", "Nissan", "UD", "Azul", 2021, "Mecanico"));

        ResultadoCarga resultado = cargadorCsvService.cargarVehiculos(flujoDesde(csv));

        assertEquals("Solo el vehiculo con año valido debe registrarse",
                1, resultado.getExitosos());
        assertEquals("Debe haber 1 error de formato para el año invalido",
                1, resultado.getErrores());
        assertTrue("El mensaje de error debe estar en la bitacora",
                resultado.getBitacora().stream()
                        .anyMatch(m -> m.startsWith("[ERROR]")));
        assertEquals("No debe haber omitidos", 0, resultado.getOmitidos());
    }

    @Test
    public void cargarVehiculos_placaDuplicada_seOmiteSinDetener() {
        String csv = "P-123ABC;Toyota;Dyna;Blanco;2020;Mecanico\n"
                   + "P-123ABC;Toyota;Dyna;Blanco;2020;Mecanico\n";
        when(vehiculoService.registrar(
                "P-123ABC", "Toyota", "Dyna", "Blanco", 2020, "Mecanico"))
                .thenReturn(new Vehiculo(
                        "P-123ABC", "Toyota", "Dyna", "Blanco", 2020, "Mecanico"))
                .thenThrow(new IllegalArgumentException("El vehiculo ya existe: P-123ABC"));

        ResultadoCarga resultado = cargadorCsvService.cargarVehiculos(flujoDesde(csv));

        assertEquals("1 exitoso",           1, resultado.getExitosos());
        assertEquals("1 omitido duplicado", 1, resultado.getOmitidos());
        assertEquals("0 errores",           0, resultado.getErrores());
    }

    @Test
    public void cargarVehiculos_columnasInsuficientes_registraError() {
        // solo 5 columnas en lugar de 6
        String csv = "P-123ABC;Toyota;Dyna;Blanco;2020\n";

        ResultadoCarga resultado = cargadorCsvService.cargarVehiculos(flujoDesde(csv));

        assertEquals(0, resultado.getExitosos());
        assertEquals(1, resultado.getErrores());
        verifyNoInteractions(vehiculoService);
    }

    @Test
    public void resultadoCarga_tieneProblemas_retornaFalseSinProblemas() {
        String csv = "12345;Juan;Arevalo;pass1\n";
        when(usuarioService.registrar(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> new Usuario(
                        inv.getArgument(0), inv.getArgument(1),
                        inv.getArgument(2), inv.getArgument(3)));

        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        assertFalse("tieneProblemas debe ser false cuando todo es exitoso",
                resultado.tieneProblemas());
    }

    @Test
    public void resultadoCarga_getBitacora_esInmutable() {
        ResultadoCarga resultado = cargadorCsvService.cargarUsuarios(flujoDesde(""));

        try {
            resultado.getBitacora().add("modificacion no permitida");
            fail("Debia lanzar UnsupportedOperationException");
        } catch (UnsupportedOperationException excepcion) {
            // esperada
        }
    }

    @Test
    public void cargarUsuarios_multiplasEntidades_noInteractuaConOtrosServicios() {
        String csv = "12345;Juan;Arevalo;pass1\n";
        when(usuarioService.registrar(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> new Usuario(
                        inv.getArgument(0), inv.getArgument(1),
                        inv.getArgument(2), inv.getArgument(3)));

        cargadorCsvService.cargarUsuarios(flujoDesde(csv));

        verifyNoInteractions(clienteService, repartidorService, vehiculoService);
    }
}
