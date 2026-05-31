package com.enlatadosmg.repository.estructura;

import java.util.function.Consumer;

public class Pila<T> {

    private static class Nodo<T> {
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
        }
    }

    private Nodo<T> tope;
    private int tamanio;

    public Pila() {
        this.tope = null;
        this.tamanio = 0;
    }

    // mete un elemento al tope
    public void push(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = tope;
        tope = nuevo;
        tamanio++;
    }

    // saca el elemento del tope
    public T pop() {
        if (tope == null) {
            throw new IllegalStateException("La pila esta vacia");
        }
        T dato = tope.dato;
        tope = tope.siguiente;
        tamanio--;
        return dato;
    }

    public T peek() {
        return tope == null ? null : tope.dato;
    }

    public void recorrer(Consumer<T> accion) {
        Nodo<T> actual = tope;
        while (actual != null) {
            accion.accept(actual.dato);
            actual = actual.siguiente;
        }
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    // genera el script DOT para visualizar la pila en Graphviz
    public String toDot(String nombreGrafo) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(nombreGrafo).append(" {\n");
        sb.append("  rankdir=TB;\n");
        sb.append("  node [shape=box, fontname=\"Helvetica\"];\n");

        if (tope == null) {
            sb.append("  vacio [label=\"Pila vacia\", shape=plaintext];\n");
        } else {
            java.util.List<String> etiquetas = new java.util.ArrayList<>();
            recorrer(d -> etiquetas.add(escaparDot(String.valueOf(d))));

            sb.append("  TOPE [shape=plaintext, fontcolor=blue];\n");
            for (int i = 0; i < etiquetas.size(); i++) {
                sb.append(String.format("  n%d [label=\"%s\"];\n", i, etiquetas.get(i)));
            }
            sb.append("  TOPE -> n0;\n");
            for (int i = 0; i < etiquetas.size() - 1; i++) {
                sb.append(String.format("  n%d -> n%d;\n", i, i + 1));
            }
        }
        sb.append("}\n");
        return sb.toString();
    }

    private static String escaparDot(String texto) {
        if (texto == null) return "null";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
