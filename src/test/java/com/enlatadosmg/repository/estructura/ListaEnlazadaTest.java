package com.enlatadosmg.repository.estructura;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ListaEnlazadaTest {

    private ListaEnlazada<String> lista;

    @Before
    public void configurar() {
        lista = new ListaEnlazada<>();
    }

    @Test
    public void nuevaLista_estaVacia() {
        assertTrue("Una lista recien creada debe estar vacia", lista.estaVacia());
    }

    @Test
    public void nuevaLista_tamanioEsCero() {
        assertEquals("El tamanio inicial debe ser cero", 0, lista.getTamanio());
    }

    @Test
    public void agregar_unElemento_tamanioEsUno() {
        lista.agregar("A");

        assertEquals("El tamanio debe ser 1", 1, lista.getTamanio());
    }

    @Test
    public void agregar_variosElementos_preservaOrdenDeInsercion() {
        lista.agregar("PRIMERO");
        lista.agregar("SEGUNDO");
        lista.agregar("TERCERO");

        assertEquals("El primer elemento debe ser PRIMERO",
                "PRIMERO", lista.obtener(0));
        assertEquals("El segundo elemento debe ser SEGUNDO",
                "SEGUNDO", lista.obtener(1));
        assertEquals("El tercer elemento debe ser TERCERO",
                "TERCERO", lista.obtener(2));
    }

    @Test
    public void agregar_unElemento_listaNoEstaVacia() {
        lista.agregar("X");

        assertFalse("La lista no debe estar vacia tras agregar", lista.estaVacia());
    }

    @Test
    public void agregarAlInicio_elementoQuedaEnPosicionCero() {
        lista.agregar("B");
        lista.agregarAlInicio("A");

        assertEquals("A debe quedar en posicion 0", "A", lista.obtener(0));
        assertEquals("B debe quedar en posicion 1", "B", lista.obtener(1));
    }

    @Test
    public void agregarAlInicio_enListaVacia_esElUnicoElemento() {
        lista.agregarAlInicio("UNICO");

        assertEquals("El elemento debe quedar en posicion 0",
                "UNICO", lista.obtener(0));
        assertEquals("El tamanio debe ser 1", 1, lista.getTamanio());
    }

    @Test
    public void obtener_indiceValido_retornaElementoCorrecto() {
        lista.agregar("X");
        lista.agregar("Y");
        lista.agregar("Z");

        assertEquals("El elemento en posicion 1 debe ser Y",
                "Y", lista.obtener(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void obtener_indiceNegativo_lanzaIndexOutOfBoundsException() {
        lista.agregar("A");
        lista.obtener(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void obtener_indiceIgualAlTamanio_lanzaIndexOutOfBoundsException() {
        lista.agregar("A");
        lista.obtener(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void obtener_listaVacia_lanzaIndexOutOfBoundsException() {
        lista.obtener(0);
    }

    @Test
    public void buscar_elementoExistente_retornaElemento() {
        lista.agregar("ALFA");
        lista.agregar("BETA");

        String resultado = lista.buscar(e -> e.equals("BETA"));

        assertEquals("Debe encontrar BETA", "BETA", resultado);
    }

    @Test
    public void buscar_elementoInexistente_retornaNull() {
        lista.agregar("ALFA");

        String resultado = lista.buscar(e -> e.equals("OMEGA"));

        assertNull("Buscar elemento inexistente debe retornar null", resultado);
    }

    @Test
    public void buscar_listaVacia_retornaNull() {
        String resultado = lista.buscar(e -> true);

        assertNull("Buscar en lista vacia debe retornar null", resultado);
    }

    @Test
    public void buscar_noModificaLaLista() {
        lista.agregar("A");
        lista.agregar("B");
        lista.buscar(e -> e.equals("A"));

        assertEquals("El tamanio no debe cambiar tras buscar", 2, lista.getTamanio());
    }

    @Test
    public void eliminar_elementoExistente_retornaTrue() {
        lista.agregar("A");
        lista.agregar("B");

        boolean resultado = lista.eliminar(e -> e.equals("A"));

        assertTrue("Debe retornar true al eliminar un elemento existente", resultado);
    }

    @Test
    public void eliminar_elementoExistente_reduceTamanio() {
        lista.agregar("A");
        lista.agregar("B");
        lista.eliminar(e -> e.equals("A"));

        assertEquals("El tamanio debe reducirse a 1", 1, lista.getTamanio());
    }

    @Test
    public void eliminar_elementoAlInicio_nuevoInicioEsCorrecto() {
        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");
        lista.eliminar(e -> e.equals("A"));

        assertEquals("El nuevo primer elemento debe ser B",
                "B", lista.obtener(0));
    }

    @Test
    public void eliminar_elementoAlFinal_listaPreservaResto() {
        lista.agregar("A");
        lista.agregar("B");
        lista.agregar("C");
        lista.eliminar(e -> e.equals("C"));

        assertEquals("El tamanio debe ser 2", 2, lista.getTamanio());
        assertEquals("El ultimo debe ser B", "B", lista.obtener(1));
    }

    @Test
    public void eliminar_elementoInexistente_retornaFalse() {
        lista.agregar("A");

        boolean resultado = lista.eliminar(e -> e.equals("Z"));

        assertFalse("Eliminar elemento inexistente debe retornar false", resultado);
    }

    @Test
    public void eliminar_listaVacia_retornaFalse() {
        boolean resultado = lista.eliminar(e -> true);

        assertFalse("Eliminar en lista vacia debe retornar false", resultado);
    }

    @Test
    public void eliminar_soloEliminaraPrimerCoincidencia() {
        lista.agregar("A");
        lista.agregar("A");
        lista.eliminar(e -> e.equals("A"));

        assertEquals("El tamanio debe ser 1 (solo se elimina la primera coincidencia)",
                1, lista.getTamanio());
    }

    @Test
    public void recorrer_tresElementos_visitaTodosEnOrden() {
        lista.agregar("UNO");
        lista.agregar("DOS");
        lista.agregar("TRES");

        List<String> visitados = new ArrayList<>();
        lista.recorrer(visitados::add);

        assertEquals("Deben visitarse 3 elementos", 3, visitados.size());
        assertEquals("Primero debe ser UNO",  "UNO",  visitados.get(0));
        assertEquals("Ultimo debe ser TRES", "TRES", visitados.get(2));
    }

    @Test
    public void recorrer_listaVacia_noEjecutaAccion() {
        List<String> visitados = new ArrayList<>();
        lista.recorrer(visitados::add);

        assertTrue("No debe visitarse ningun elemento en lista vacia",
                visitados.isEmpty());
    }
}
