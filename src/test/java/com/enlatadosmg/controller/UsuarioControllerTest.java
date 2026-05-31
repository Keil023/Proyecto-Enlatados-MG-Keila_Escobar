package com.enlatadosmg.controller;

import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.service.UsuarioService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UsuarioControllerTest {

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private UsuarioController usuarioController;

    private static final String ID    = "USR001";
    private static final String NOM   = "Maria";
    private static final String APE   = "Garcia";
    private static final String PASS  = "pass123";

    private final Usuario usuarioMock = new Usuario(ID, NOM, APE, PASS);

    @Test
    public void registrarUsuario_delegaAServicioYRetornaUsuario() {
        when(usuarioService.registrar(ID, NOM, APE, PASS)).thenReturn(usuarioMock);

        Usuario resultado = usuarioController.registrarUsuario(ID, NOM, APE, PASS);

        assertNotNull("El resultado no debe ser nulo", resultado);
        assertEquals("El ID debe coincidir", ID, resultado.getId());
        verify(usuarioService).registrar(ID, NOM, APE, PASS);
    }

    @Test
    public void registrarUsuario_idDuplicado_propagaExcepcionDelServicio() {
        when(usuarioService.registrar(ID, NOM, APE, PASS))
                .thenThrow(new IllegalArgumentException("El usuario ya existe: " + ID));

        try {
            usuarioController.registrarUsuario(ID, NOM, APE, PASS);
            fail("Debia propagar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            assertTrue("El mensaje debe mencionar el ID",
                    excepcion.getMessage().contains(ID));
        }
    }

    @Test
    public void eliminarUsuario_usuarioExistente_delegaYRetornaTrue() {
        when(usuarioService.eliminar(ID)).thenReturn(true);

        boolean resultado = usuarioController.eliminarUsuario(ID);

        assertTrue("Debe retornar true", resultado);
        verify(usuarioService).eliminar(ID);
    }

    @Test
    public void eliminarUsuario_usuarioInexistente_retornaFalse() {
        when(usuarioService.eliminar("ID_INVALIDO")).thenReturn(false);

        boolean resultado = usuarioController.eliminarUsuario("ID_INVALIDO");

        assertFalse("Debe retornar false", resultado);
    }

    @Test
    public void obtenerUsuario_usuarioExistente_delegaYRetornaUsuario() {
        when(usuarioService.obtener(ID)).thenReturn(usuarioMock);

        Usuario resultado = usuarioController.obtenerUsuario(ID);

        assertNotNull("El resultado no debe ser nulo", resultado);
        verify(usuarioService).obtener(ID);
    }

    @Test
    public void obtenerUsuario_usuarioInexistente_retornaNull() {
        when(usuarioService.obtener("ID_INEXISTENTE")).thenReturn(null);

        Usuario resultado = usuarioController.obtenerUsuario("ID_INEXISTENTE");

        assertNull("Debe retornar null para usuario inexistente", resultado);
    }

    @Test
    public void autenticarUsuario_credencialesValidas_delegaAServicioYRetornaUsuario() {
        when(usuarioService.autenticarIterando(ID, PASS)).thenReturn(usuarioMock);

        Usuario resultado = usuarioController.autenticarUsuario(ID, PASS);

        assertNotNull("El usuario autenticado no debe ser nulo", resultado);
        assertEquals("El ID debe coincidir", ID, resultado.getId());
        verify(usuarioService).autenticarIterando(ID, PASS);
    }

    @Test
    public void autenticarUsuario_credencialesInvalidas_retornaNull() {
        when(usuarioService.autenticarIterando(ID, "claveErronea")).thenReturn(null);

        Usuario resultado = usuarioController.autenticarUsuario(ID, "claveErronea");

        assertNull("Credenciales invalidas deben retornar null", resultado);
        verify(usuarioService).autenticarIterando(ID, "claveErronea");
    }

    @Test
    public void autenticarUsuario_propagaExcepcionDelServicio() {
        when(usuarioService.autenticarIterando(anyString(), anyString()))
                .thenThrow(new RuntimeException("Error interno"));

        try {
            usuarioController.autenticarUsuario(ID, PASS);
            fail("Debia propagar la excepcion del servicio");
        } catch (RuntimeException excepcion) {
            assertEquals("Error interno", excepcion.getMessage());
        }
    }

    @Test
    public void listarUsuarios_sinUsuarios_retornaListaVacia() {
        when(usuarioService.listarTodos()).thenReturn(Collections.emptyList());

        List<Usuario> lista = usuarioController.listarUsuarios();

        assertTrue("La lista debe estar vacia", lista.isEmpty());
        verify(usuarioService).listarTodos();
    }

    @Test
    public void listarUsuarios_conUsuarios_retornaTodosLosUsuarios() {
        when(usuarioService.listarTodos())
                .thenReturn(Arrays.asList(usuarioMock, new Usuario("U2", "X", "Y", "p")));

        List<Usuario> lista = usuarioController.listarUsuarios();

        assertEquals("Debe retornar 2 usuarios", 2, lista.size());
    }
}
