package com.enlatadosmg.repository.estructura;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ColaTest {

    private Cola<String> cola;

    @Before
    public void configurar() {
        cola = new Cola<>();
    }

    @Test
    public void nuevaCola_estaVacia() {
        assertTrue("Una cola recien creada debe estar vacia", cola.estaVacia());
    }

    @Test
    public void nuevaCola_tamanioEsCero() {
        assertEquals("El tamanio inicial debe ser cero", 0, cola.getTamanio());
    }

    @Test
    public void nuevaCola_verFrenteRetornaNull() {
        assertNull("verFrente en cola vacia debe retornar null", cola.verFrente());
    }

    @Test
    public void encolar_unElemento_tamanioEsUno() {
        cola.encolar("A");

        assertEquals("El tamanio debe ser 1 tras encolar", 1, cola.getTamanio());
    }

    @Test
    public void encolar_unElemento_colaNoEstaVacia() {
        cola.encolar("X");

        assertFalse("La cola no debe estar vacia tras encolar", cola.estaVacia());
    }

    @Test
    public void encolar_variosElementos_tamanioCorrespondiente() {
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");

        assertEquals("El tamanio debe ser 3", 3, cola.getTamanio());
    }

    @Test
    public void verFrente_unElemento_retornaEseElemento() {
        cola.encolar("PRIMERO");

        assertEquals("verFrente debe retornar el primer elemento encolado",
                "PRIMERO", cola.verFrente());
    }

    @Test
    public void verFrente_noModificaLaCola() {
        cola.encolar("A");
        cola.verFrente();

        assertEquals("El tamanio no debe cambiar tras verFrente", 1, cola.getTamanio());
    }

    @Test
    public void verFrente_variosElementos_retornaPrimerEncolado() {
        cola.encolar("PRIMERO");
        cola.encolar("SEGUNDO");
        cola.encolar("TERCERO");

        assertEquals("verFrente debe retornar el primero encolado",
                "PRIMERO", cola.verFrente());
    }

    @Test
    public void desencolar_unElemento_retornaEseElemento() {
        cola.encolar("UNICO");

        String resultado = cola.desencolar();

        assertEquals("desencolar debe retornar el elemento encolado",
                "UNICO", resultado);
    }

    @Test
    public void desencolar_unElemento_colaQuedaVacia() {
        cola.encolar("UNICO");
        cola.desencolar();

        assertTrue("La cola debe quedar vacia tras desencolar el unico elemento",
                cola.estaVacia());
    }

    @Test
    public void desencolar_variosElementos_respetaOrdenFIFO() {
        cola.encolar("PRIMERO");
        cola.encolar("SEGUNDO");
        cola.encolar("TERCERO");

        assertEquals("Primer desencolar debe retornar PRIMERO",
                "PRIMERO", cola.desencolar());
        assertEquals("Segundo desencolar debe retornar SEGUNDO",
                "SEGUNDO", cola.desencolar());
        assertEquals("Tercer desencolar debe retornar TERCERO",
                "TERCERO", cola.desencolar());
    }

    @Test
    public void desencolar_reduceTamanioCadaVez() {
        cola.encolar("A");
        cola.encolar("B");
        cola.desencolar();

        assertEquals("El tamanio debe ser 1 tras un desencolar", 1, cola.getTamanio());
    }

    @Test(expected = IllegalStateException.class)
    public void desencolar_colaVacia_lanzaIllegalStateException() {
        cola.desencolar();
    }

    @Test
    public void desencolar_colaVacia_estadoNoCambia() {
        try {
            cola.desencolar();
        } catch (IllegalStateException ignorada) {
            // esperada
        }
        assertTrue("La cola debe seguir vacia tras el intento fallido",
                cola.estaVacia());
        assertEquals("El tamanio debe seguir siendo cero", 0, cola.getTamanio());
    }

    @Test
    public void buscar_elementoExistente_retornaElemento() {
        cola.encolar("ALFA");
        cola.encolar("BETA");

        String resultado = cola.buscar(e -> e.equals("BETA"));

        assertEquals("Debe encontrar BETA", "BETA", resultado);
    }

    @Test
    public void buscar_elementoInexistente_retornaNull() {
        cola.encolar("ALFA");

        String resultado = cola.buscar(e -> e.equals("ZETA"));

        assertNull("Buscar elemento inexistente debe retornar null", resultado);
    }

    @Test
    public void buscar_noModificaLaCola() {
        cola.encolar("A");
        cola.encolar("B");
        cola.buscar(e -> e.equals("A"));

        assertEquals("El tamanio no debe cambiar tras buscar", 2, cola.getTamanio());
    }

    @Test
    public void sacarEspecifico_elementoAlFrente_loExtraeYReduceTamanio() {
        cola.encolar("A");
        cola.encolar("B");

        String extraido = cola.sacarEspecifico(e -> e.equals("A"));

        assertEquals("Debe retornar el elemento extraido", "A", extraido);
        assertEquals("El tamanio debe reducirse a 1", 1, cola.getTamanio());
        assertEquals("El nuevo frente debe ser B", "B", cola.verFrente());
    }

    @Test
    public void sacarEspecifico_elementoAlFinal_loExtraeYReduceTamanio() {
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");

        String extraido = cola.sacarEspecifico(e -> e.equals("C"));

        assertEquals("Debe extraer C", "C", extraido);
        assertEquals("El tamanio debe reducirse a 2", 2, cola.getTamanio());
    }

    @Test
    public void sacarEspecifico_elementoAlMedio_loExtraeYPreservaOrden() {
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");

        String extraido = cola.sacarEspecifico(e -> e.equals("B"));

        assertEquals("Debe extraer B", "B", extraido);
        assertEquals("FIFO debe preservarse: A primero", "A", cola.desencolar());
        assertEquals("Luego C", "C", cola.desencolar());
    }

    @Test
    public void sacarEspecifico_elementoInexistente_retornaNull() {
        cola.encolar("A");

        String resultado = cola.sacarEspecifico(e -> e.equals("Z"));

        assertNull("sacarEspecifico con elemento inexistente debe retornar null",
                resultado);
        assertEquals("El tamanio no debe cambiar", 1, cola.getTamanio());
    }

    @Test
    public void sacarEspecifico_colaVacia_retornaNull() {
        String resultado = cola.sacarEspecifico(e -> true);

        assertNull("sacarEspecifico en cola vacia debe retornar null", resultado);
    }

    @Test
    public void recorrer_tresElementos_visitaTodosEnOrdenFIFO() {
        cola.encolar("A");
        cola.encolar("B");
        cola.encolar("C");

        List<String> visitados = new ArrayList<>();
        cola.recorrer(visitados::add);

        assertEquals("Deben visitarse 3 elementos", 3, visitados.size());
        assertEquals("Primero debe ser A (frente)", "A", visitados.get(0));
        assertEquals("Ultimo debe ser C (final)",   "C", visitados.get(2));
    }
}
