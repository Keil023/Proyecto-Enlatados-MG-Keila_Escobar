package com.enlatadosmg.repository.estructura;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class Cola<T> {

    private static class Nodo<T> {
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> frente;
    private Nodo<T> finalCola;
    private int tamanio;

    public Cola() {
        this.frente = null;
        this.finalCola = null;
        this.tamanio = 0;
    }

    // agrega un elemento al final de la cola
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (finalCola == null) {
            frente = nuevo;
            finalCola = nuevo;
        } else {
            finalCola.siguiente = nuevo;
            finalCola = nuevo;
        }
        tamanio++;
    }

    public T desencolar() {
        if (frente == null) {
            throw new IllegalStateException("La cola esta vacia");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) {
            finalCola = null;
        }
        tamanio--;
        return dato;
    }

    // saca un elemento especifico de cualquier posicion
    public T sacarEspecifico(Predicate<T> condicion) {
        if (frente == null) {
            return null;
        }
        if (condicion.test(frente.dato)) {
            return desencolar();
        }
        Nodo<T> actual = frente;
        while (actual.siguiente != null) {
            if (condicion.test(actual.siguiente.dato)) {
                T dato = actual.siguiente.dato;
                actual.siguiente = actual.siguiente.siguiente;
                if (actual.siguiente == null) {
                    finalCola = actual;
                }
                tamanio--;
                return dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public T verFrente() {
        return frente == null ? null : frente.dato;
    }

    public T buscar(Predicate<T> condicion) {
        Nodo<T> actual = frente;
        while (actual != null) {
            if (condicion.test(actual.dato)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public void recorrer(Consumer<T> accion) {
        Nodo<T> actual = frente;
        while (actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    // genera el script DOT para visualizar la cola en Graphviz
    public String toDot(String nombreGrafo) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(nombreGrafo).append(" {\n");
        sb.append("  rankdir=LR;\n");
        sb.append("  node [shape=box, fontname=\"Helvetica\"];\n");

        if (frente == null) {
            sb.append("  vacio [label=\"Cola vacia\", shape=plaintext];\n");
        } else {
            java.util.List<String> etiquetas = new java.util.ArrayList<>();
            recorrer(d -> etiquetas.add(escaparDot(String.valueOf(d))));

            sb.append("  FRENTE [shape=plaintext, fontcolor=blue];\n");
            for (int i = 0; i < etiquetas.size(); i++) {
                sb.append(String.format("  n%d [label=\"%s\"];\n", i, etiquetas.get(i)));
            }
            sb.append("  FRENTE -> n0;\n");
            for (int i = 0; i < etiquetas.size() - 1; i++) {
                sb.append(String.format("  n%d -> n%d;\n", i, i + 1));
            }
            sb.append(String.format("  n%d -> FINAL;\n", etiquetas.size() - 1));
            sb.append("  FINAL [shape=plaintext, fontcolor=blue];\n");
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String escaparDot(String texto) {
        if (texto == null) return "null";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
