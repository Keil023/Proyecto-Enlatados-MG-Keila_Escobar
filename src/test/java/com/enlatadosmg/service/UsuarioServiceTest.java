package com.enlatadosmg.service;

import com.enlatadosmg.entity.Usuario;
import com.enlatadosmg.repository.UsuarioRepository;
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
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private static final String ID_VALIDO   = "USR001";
    private static final String NOMBRE      = "Maria";
    private static final String APELLIDO    = "Garcia";
    private static final String CONTRASENIA = "pass123";

    @Test
    public void registrar_idNuevo_invocaExistsByIdYSave() {
        when(usuarioRepository.existsById(ID_VALIDO)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        usuarioService.registrar(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);

        verify(usuarioRepository).existsById(ID_VALIDO);
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    public void registrar_idNuevo_retornaUsuarioConDatosCorrectos() {
        when(usuarioRepository.existsById(ID_VALIDO)).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Usuario resultado = usuarioService.registrar(
                ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);

        assertNotNull("El usuario no debe ser nulo", resultado);
        assertEquals("El ID debe coincidir", ID_VALIDO, resultado.getId());
        assertEquals("El nombre debe coincidir", NOMBRE, resultado.getNombre());
        assertEquals("El apellido debe coincidir", APELLIDO, resultado.getApellido());
    }

    @Test
    public void registrar_idDuplicado_noInvocaSaveYLanzaExcepcion() {
        when(usuarioRepository.existsById(ID_VALIDO)).thenReturn(true);

        try {
            usuarioService.registrar(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
            fail("Debia lanzar IllegalArgumentException");
        } catch (IllegalArgumentException excepcion) {
            verify(usuarioRepository, never()).save(any(Usuario.class));
        }
    }

    @Test
    public void autenticar_credencialesValidas_delegaARepositorioYRetornaUsuario() {
        Usuario usuarioEsperado = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findByIdAndPassword(ID_VALIDO, CONTRASENIA))
                .thenReturn(usuarioEsperado);

        Usuario resultado = usuarioService.autenticar(ID_VALIDO, CONTRASENIA);

        assertNotNull("Debe retornar el usuario autenticado", resultado);
        assertEquals("El ID debe coincidir", ID_VALIDO, resultado.getId());
        verify(usuarioRepository).findByIdAndPassword(ID_VALIDO, CONTRASENIA);
    }

    @Test
    public void autenticar_credencialesInvalidas_retornaNull() {
        when(usuarioRepository.findByIdAndPassword(ID_VALIDO, "claveErronea"))
                .thenReturn(null);

        Usuario resultado = usuarioService.autenticar(ID_VALIDO, "claveErronea");

        assertNull("Credenciales invalidas deben retornar null", resultado);
    }

    @Test
    public void obtener_usuarioExistente_delegaARepositorioYRetornaUsuario() {
        Usuario usuarioEsperado = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findById(ID_VALIDO)).thenReturn(usuarioEsperado);

        Usuario resultado = usuarioService.obtener(ID_VALIDO);

        assertNotNull("Debe retornar el usuario", resultado);
        verify(usuarioRepository).findById(ID_VALIDO);
    }

    @Test
    public void obtener_usuarioInexistente_retornaNull() {
        when(usuarioRepository.findById("ID_INEXISTENTE")).thenReturn(null);

        Usuario resultado = usuarioService.obtener("ID_INEXISTENTE");

        assertNull("ID inexistente debe retornar null", resultado);
    }

    @Test
    public void eliminar_usuarioExistente_delegaARepositorioYRetornaTrue() {
        when(usuarioRepository.deleteById(ID_VALIDO)).thenReturn(true);

        boolean resultado = usuarioService.eliminar(ID_VALIDO);

        assertTrue("Debe retornar true al eliminar usuario existente", resultado);
        verify(usuarioRepository).deleteById(ID_VALIDO);
    }

    @Test
    public void eliminar_usuarioInexistente_retornaFalse() {
        when(usuarioRepository.deleteById("ID_INEXISTENTE")).thenReturn(false);

        boolean resultado = usuarioService.eliminar("ID_INEXISTENTE");

        assertFalse("Debe retornar false si el usuario no existe", resultado);
    }

    @Test
    public void listarTodos_sinUsuarios_delegaARepositorioYRetornaListaVacia() {
        when(usuarioRepository.findAll()).thenReturn(Collections.emptyList());

        List<Usuario> lista = usuarioService.listarTodos();

        assertNotNull("La lista no debe ser nula", lista);
        assertTrue("Debe retornar lista vacia", lista.isEmpty());
        verify(usuarioRepository).findAll();
    }

    @Test
    public void listarTodos_dosUsuarios_retornaAmbos() {
        List<Usuario> esperados = Arrays.asList(
                new Usuario("U1", "Ana",  "Perez", "p1"),
                new Usuario("U2", "Luis", "Ruiz",  "p2"));
        when(usuarioRepository.findAll()).thenReturn(esperados);

        List<Usuario> lista = usuarioService.listarTodos();

        assertEquals("Debe retornar 2 usuarios", 2, lista.size());
    }

    @Test
    public void autenticarIterando_credencialesValidas_invocaFindAllYRetornaUsuario() {
        Usuario usuarioEsperado = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findAll())
                .thenReturn(Collections.singletonList(usuarioEsperado));

        Usuario resultado = usuarioService.autenticarIterando(ID_VALIDO, CONTRASENIA);

        assertNotNull("Debe retornar el usuario autenticado", resultado);
        assertEquals("El ID debe coincidir", ID_VALIDO, resultado.getId());
        // usa findAll, no findByIdAndPassword
        verify(usuarioRepository).findAll();
        verify(usuarioRepository, never()).findByIdAndPassword(anyString(), anyString());
    }

    @Test
    public void autenticarIterando_contraseniaMal_retornaNull() {
        Usuario usuario = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findAll())
                .thenReturn(Collections.singletonList(usuario));

        Usuario resultado = usuarioService.autenticarIterando(ID_VALIDO, "claveErronea");

        assertNull("Contrasenia incorrecta debe retornar null", resultado);
    }

    @Test
    public void autenticarIterando_idNoEncontrado_retornaNull() {
        Usuario usuario = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findAll())
                .thenReturn(Collections.singletonList(usuario));

        Usuario resultado = usuarioService.autenticarIterando("ID_OTRO", CONTRASENIA);

        assertNull("ID no encontrado en la lista debe retornar null", resultado);
    }

    @Test
    public void autenticarIterando_listaVacia_retornaNull() {
        when(usuarioRepository.findAll()).thenReturn(Collections.emptyList());

        Usuario resultado = usuarioService.autenticarIterando(ID_VALIDO, CONTRASENIA);

        assertNull("Lista vacia debe retornar null sin lanzar excepcion", resultado);
    }

    @Test
    public void autenticarIterando_variosUsuarios_encuentraElCorrecto() {
        Usuario u1 = new Usuario("U1", "Ana",  "Perez", "p1");
        Usuario u2 = new Usuario("U2", "Luis", "Ruiz",  "p2");
        Usuario u3 = new Usuario(ID_VALIDO, NOMBRE, APELLIDO, CONTRASENIA);
        when(usuarioRepository.findAll()).thenReturn(Arrays.asList(u1, u2, u3));

        Usuario resultado = usuarioService.autenticarIterando(ID_VALIDO, CONTRASENIA);

        assertNotNull("Debe encontrar al usuario correcto entre varios", resultado);
        assertEquals("El ID debe coincidir", ID_VALIDO, resultado.getId());
    }
}
