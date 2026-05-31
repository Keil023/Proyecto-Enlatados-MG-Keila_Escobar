package com.enlatadosmg.repository.estructura;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class PilaTest {

    private Pila<Integer> pila;

    @Before
    public void configurar() {
        pila = new Pila<>();
    }

    @Test
    public void nuevaPila_estaVacia() {
        assertTrue("Una pila recien creada debe estar vacia", pila.estaVacia());
    }

    @Test
    public void nuevaPila_tamanioEsCero() {
        assertEquals("El tamanio inicial debe ser cero", 0, pila.getTamanio());
    }

    @Test
    public void nuevaPila_peekRetornaNull() {
        assertNull("peek en pila vacia debe retornar null", pila.peek());
    }

    @Test
    public void push_unElemento_tamanioEsUno() {
        pila.push(10);

        assertEquals("El tamanio debe ser 1 tras un push", 1, pila.getTamanio());
    }

    @Test
    public void push_unElemento_pilaNoEstaVacia() {
        pila.push(42);

        assertFalse("La pila no debe estar vacia tras un push", pila.estaVacia());
    }

    @Test
    public void push_variosElementos_tamanioCorrespondiente() {
        pila.push(1);
        pila.push(2);
        pila.push(3);

        assertEquals("El tamanio debe ser 3", 3, pila.getTamanio());
    }

    @Test
    public void peek_unElemento_retornaTopeCorrectamente() {
        pila.push(99);

        assertEquals("peek debe retornar el elemento del tope",
                Integer.valueOf(99), pila.peek());
    }

    @Test
    public void peek_noModificaLaPila() {
        pila.push(7);
        pila.peek();

        assertEquals("El tamanio no debe cambiar tras peek", 1, pila.getTamanio());
    }

    @Test
    public void peek_variosElementos_retornaUltimoApilado() {
        pila.push(1);
        pila.push(2);
        pila.push(3);

        assertEquals("peek debe retornar el ultimo elemento apilado",
                Integer.valueOf(3), pila.peek());
    }

    @Test
    public void pop_unElemento_retornaEseElemento() {
        pila.push(55);

        Integer resultado = pila.pop();

        assertEquals("pop debe retornar el elemento apilado",
                Integer.valueOf(55), resultado);
    }

    @Test
    public void pop_unElemento_pilaQuedaVacia() {
        pila.push(55);
        pila.pop();

        assertTrue("La pila debe quedar vacia tras extraer el unico elemento",
                pila.estaVacia());
    }

    @Test
    public void pop_variosElementos_respetaOrdenLIFO() {
        pila.push(1);
        pila.push(2);
        pila.push(3);

        assertEquals("Primer pop debe retornar 3 (ultimo en entrar)",
                Integer.valueOf(3), pila.pop());
        assertEquals("Segundo pop debe retornar 2",
                Integer.valueOf(2), pila.pop());
        assertEquals("Tercer pop debe retornar 1 (primero en entrar)",
                Integer.valueOf(1), pila.pop());
    }

    @Test
    public void pop_reduceTamanioCadaVez() {
        pila.push(1);
        pila.push(2);
        pila.pop();

        assertEquals("El tamanio debe ser 1 tras un pop", 1, pila.getTamanio());
    }

    @Test(expected = IllegalStateException.class)
    public void pop_pilaVacia_lanzaIllegalStateException() {
        pila.pop();
    }

    @Test
    public void pop_pilaVacia_estadoNoCambia() {
        try {
            pila.pop();
        } catch (IllegalStateException ignorada) {
            // esperada
        }
        assertTrue("La pila debe seguir vacia tras el intento fallido",
                pila.estaVacia());
        assertEquals("El tamanio debe seguir siendo cero", 0, pila.getTamanio());
    }

    @Test
    public void recorrer_tresElementos_visitaTodosEnOrdenTopeABase() {
        pila.push(1);
        pila.push(2);
        pila.push(3);

        List<Integer> visitados = new ArrayList<>();
        pila.recorrer(visitados::add);

        assertEquals("Deben visitarse 3 elementos", 3, visitados.size());
        assertEquals("Primero debe ser el tope (3)", Integer.valueOf(3), visitados.get(0));
        assertEquals("Ultimo debe ser la base (1)",  Integer.valueOf(1), visitados.get(2));
    }

    @Test
    public void recorrer_pilaVacia_noEjecutaAccion() {
        List<Integer> visitados = new ArrayList<>();
        pila.recorrer(visitados::add);

        assertTrue("No debe visitarse ningun elemento en pila vacia",
                visitados.isEmpty());
    }
}
