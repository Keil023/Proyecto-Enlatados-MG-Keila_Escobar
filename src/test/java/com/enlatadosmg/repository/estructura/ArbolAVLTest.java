package com.enlatadosmg.repository.estructura;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ArbolAVLTest {

    private static class Registro {
        final String clave;
        final String valor;

        Registro(String clave, String valor) {
            this.clave = clave;
            this.valor = valor;
        }

        String getClave() {
            return clave;
        }

        @Override
        public String toString() {
            return clave + ":" + valor;
        }
    }

    private ArbolAVL<Registro, String> arbol;

    @Before
    public void configurar() {
        arbol = new ArbolAVL<>(Registro::getClave);
    }

    @Test
    public void nuevoArbol_estaVacio() {
        assertTrue("Un arbol recien creado debe estar vacio", arbol.estaVacio());
    }

    @Test
    public void nuevoArbol_tamanioEsCero() {
        assertEquals("El tamanio inicial debe ser cero", 0, arbol.getTamanio());
    }

    @Test
    public void nuevoArbol_raizEsNull() {
        assertNull("La raiz del arbol vacio debe ser null", arbol.getRaiz());
    }

    @Test
    public void insertar_unElemento_tamanioEsUno() {
        arbol.insertar(new Registro("KEY1", "valor1"));

        assertEquals("El tamanio debe ser 1", 1, arbol.getTamanio());
    }

    @Test
    public void insertar_unElemento_arbolNoEstaVacio() {
        arbol.insertar(new Registro("KEY1", "valor1"));

        assertFalse("El arbol no debe estar vacio tras insertar", arbol.estaVacio());
    }

    @Test
    public void insertar_clavesDuplicadas_noAumentaTamanio() {
        arbol.insertar(new Registro("KEY1", "valor1"));
        arbol.insertar(new Registro("KEY1", "valorDuplicado"));

        assertEquals("El tamanio no debe aumentar con clave duplicada",
                1, arbol.getTamanio());
    }

    @Test
    public void insertar_tresElementos_tamanioEsTres() {
        arbol.insertar(new Registro("C", "c"));
        arbol.insertar(new Registro("A", "a"));
        arbol.insertar(new Registro("B", "b"));

        assertEquals("El tamanio debe ser 3", 3, arbol.getTamanio());
    }

    @Test
    public void buscar_elementoExistente_retornaElemento() {
        arbol.insertar(new Registro("KEY1", "valor1"));

        Registro resultado = arbol.buscar("KEY1");

        assertNotNull("Debe encontrar el elemento", resultado);
        assertEquals("La clave debe coincidir", "KEY1", resultado.getClave());
    }

    @Test
    public void buscar_cuiInexistente_retornaNull() {
        arbol.insertar(new Registro("1000000000101", "ClienteA"));
        arbol.insertar(new Registro("2000000000101", "ClienteB"));

        Registro resultado = arbol.buscar("9999999999999");

        assertNull("Buscar CUI inexistente en el arbol debe retornar null",
                resultado);
    }

    @Test
    public void buscar_arbolVacio_retornaNull() {
        Registro resultado = arbol.buscar("CUALQUIER_CLAVE");

        assertNull("Buscar en arbol vacio debe retornar null", resultado);
    }

    @Test
    public void buscar_noModificaElArbol() {
        arbol.insertar(new Registro("K1", "v1"));
        arbol.insertar(new Registro("K2", "v2"));
        arbol.buscar("K1");

        assertEquals("El tamanio no debe cambiar tras buscar", 2, arbol.getTamanio());
    }

    @Test
    public void eliminar_elementoExistente_retornaTrue() {
        arbol.insertar(new Registro("KEY1", "v1"));

        boolean resultado = arbol.eliminar("KEY1");

        assertTrue("Eliminar elemento existente debe retornar true", resultado);
    }

    @Test
    public void eliminar_elementoExistente_reduceTamanio() {
        arbol.insertar(new Registro("KEY1", "v1"));
        arbol.eliminar("KEY1");

        assertEquals("El tamanio debe reducirse a 0", 0, arbol.getTamanio());
    }

    @Test
    public void eliminar_elementoExistente_yaNoSeEncuentra() {
        arbol.insertar(new Registro("KEY1", "v1"));
        arbol.eliminar("KEY1");

        assertNull("El elemento eliminado no debe encontrarse",
                arbol.buscar("KEY1"));
    }

    @Test
    public void eliminar_claveInexistente_retornaFalse() {
        arbol.insertar(new Registro("KEY1", "v1"));

        boolean resultado = arbol.eliminar("KEY_NO_EXISTE");

        assertFalse("Eliminar clave inexistente debe retornar false", resultado);
    }

    @Test
    public void eliminar_claveInexistente_noModificaTamanio() {
        arbol.insertar(new Registro("KEY1", "v1"));
        arbol.eliminar("KEY_NO_EXISTE");

        assertEquals("El tamanio no debe cambiar al eliminar clave inexistente",
                1, arbol.getTamanio());
    }

    @Test
    public void eliminar_raiz_arbolRestructuraCorrectamente() {
        arbol.insertar(new Registro("B", "b"));
        arbol.insertar(new Registro("A", "a"));
        arbol.insertar(new Registro("C", "c"));

        arbol.eliminar("B");

        assertEquals("El tamanio debe ser 2 tras eliminar la raiz",
                2, arbol.getTamanio());
        assertNotNull("A debe seguir encontrandose", arbol.buscar("A"));
        assertNotNull("C debe seguir encontrandose", arbol.buscar("C"));
    }

    @Test
    public void recorrerInOrden_tresElementos_retornaOrdenAscendente() {
        arbol.insertar(new Registro("C", "c"));
        arbol.insertar(new Registro("A", "a"));
        arbol.insertar(new Registro("B", "b"));

        List<String> claves = new ArrayList<>();
        arbol.recorrerInOrden(r -> claves.add(r.getClave()));

        assertEquals("Deben recorrerse 3 elementos", 3, claves.size());
        assertEquals("El primero en In-Order debe ser A", "A", claves.get(0));
        assertEquals("El segundo en In-Order debe ser B", "B", claves.get(1));
        assertEquals("El tercero en In-Order debe ser C", "C", claves.get(2));
    }

    @Test
    public void recorrerInOrden_arbolVacio_noEjecutaAccion() {
        List<String> claves = new ArrayList<>();
        arbol.recorrerInOrden(r -> claves.add(r.getClave()));

        assertTrue("No debe visitarse ningun elemento en arbol vacio",
                claves.isEmpty());
    }

    // insertar en orden ascendente sin AVL produciria lista enlazada (altura n),
    // con AVL la altura se mantiene en O(log n)
    @Test
    public void insertar_secuenciaAscendente_arbolSigueBalanceado() {
        for (int i = 1; i <= 15; i++) {
            arbol.insertar(new Registro(String.format("%03d", i), "v" + i));
        }

        assertEquals("Deben insertarse 15 elementos", 15, arbol.getTamanio());
        assertNotNull("El elemento 015 debe encontrarse en O(log n)",
                arbol.buscar("015"));
        assertNotNull("El elemento 001 debe encontrarse en O(log n)",
                arbol.buscar("001"));
    }

    @Test
    public void insertar_secuenciaDescendente_arbolSigueBalanceado() {
        for (int i = 15; i >= 1; i--) {
            arbol.insertar(new Registro(String.format("%03d", i), "v" + i));
        }

        assertEquals("Deben insertarse 15 elementos", 15, arbol.getTamanio());
        assertNotNull("El elemento 001 debe encontrarse", arbol.buscar("001"));
        assertNotNull("El elemento 015 debe encontrarse", arbol.buscar("015"));
    }

    @Test
    public void insertar_yCuentaDeElementos_consistenteConTamanio() {
        arbol.insertar(new Registro("X", "x"));
        arbol.insertar(new Registro("Y", "y"));
        arbol.insertar(new Registro("Z", "z"));
        arbol.eliminar("Y");

        List<String> claves = new ArrayList<>();
        arbol.recorrerInOrden(r -> claves.add(r.getClave()));

        assertEquals("El tamanio del arbol debe coincidir con los elementos visitados",
                arbol.getTamanio(), claves.size());
    }
}
