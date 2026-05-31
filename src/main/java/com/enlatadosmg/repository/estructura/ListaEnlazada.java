package com.enlatadosmg.repository.estructura;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class ListaEnlazada<T> {

    private static class Nodo<T> {
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo<T> cabeza;
    private int tamanio;

    public ListaEnlazada() {
        this.cabeza = null;
        this.tamanio = 0;
    }

    // agrega al final recorriendo hasta el ultimo nodo
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo<T> actual = cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }
        tamanio++;
    }

    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        tamanio++;
    }

    public boolean eliminar(Predicate<T> condicion) {
        if (cabeza == null) {
            return false;
        }
        if (condicion.test(cabeza.dato)) {
            cabeza = cabeza.siguiente;
            tamanio--;
            return true;
        }
        Nodo<T> actual = cabeza;
        while (actual.siguiente != null) {
            if (condicion.test(actual.siguiente.dato)) {
                actual.siguiente = actual.siguiente.siguiente;
                tamanio--;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public T buscar(Predicate<T> condicion) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.dato)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public T obtener(int indice) {
        if (indice < 0 || indice >= tamanio) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + indice);
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public void recorrer(Consumer<T> accion) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    // genera el script DOT para visualizar la lista en Graphviz
    public String toDot(String nombreGrafo) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(nombreGrafo).append(" {\n");
        sb.append("  rankdir=LR;\n");
        sb.append("  node [shape=box, fontname=\"Helvetica\"];\n");

        if (cabeza == null) {
            sb.append("  vacio [label=\"Lista vacia\", shape=plaintext];\n");
        } else {
            sb.append("  CABEZA [shape=plaintext, fontcolor=blue];\n");
            Nodo<T> actual = cabeza;
            int i = 0;
            while (actual != null) {
                sb.append(String.format("  n%d [label=\"%s\"];\n",
                        i, escaparDot(String.valueOf(actual.dato))));
                actual = actual.siguiente;
                i++;
            }
            sb.append("  CABEZA -> n0;\n");
            for (int j = 0; j < i - 1; j++) {
                sb.append(String.format("  n%d -> n%d;\n", j, j + 1));
            }
            sb.append(String.format("  n%d -> NULL;\n", i - 1));
            sb.append("  NULL [label=\"null\", shape=plaintext];\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String escaparDot(String texto) {
        if (texto == null) return "null";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
