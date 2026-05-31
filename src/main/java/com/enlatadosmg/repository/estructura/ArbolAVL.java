package com.enlatadosmg.repository.estructura;

import java.util.function.Consumer;
import java.util.function.Function;

public class ArbolAVL<T, K extends Comparable<K>> {

    public static class Nodo<T> {
        public T dato;
        public Nodo<T> izquierdo;
        public Nodo<T> derecho;
        public int altura;

        Nodo(T dato) {
            this.dato = dato;
            this.altura = 1;
        }
    }

    private Nodo<T> raiz;
    private final Function<T, K> obtenerLlave;
    private int tamanio;

    public ArbolAVL(Function<T, K> obtenerLlave) {
        this.obtenerLlave = obtenerLlave;
        this.tamanio = 0;
    }

    public void insertar(T dato) {
        raiz = insertarRecursivo(raiz, dato);
    }

    private Nodo<T> insertarRecursivo(Nodo<T> nodo, T dato) {
        if (nodo == null) {
            tamanio++;
            return new Nodo<>(dato);
        }
        K llaveNueva = obtenerLlave.apply(dato);
        K llaveActual = obtenerLlave.apply(nodo.dato);
        int cmp = llaveNueva.compareTo(llaveActual);

        if (cmp < 0) {
            nodo.izquierdo = insertarRecursivo(nodo.izquierdo, dato);
        } else if (cmp > 0) {
            nodo.derecho = insertarRecursivo(nodo.derecho, dato);
        } else {
            return nodo;
        }
        actualizarAltura(nodo);
        return balancear(nodo);
    }

    public boolean eliminar(K llave) {
        int tamAntes = tamanio;
        raiz = eliminarRecursivo(raiz, llave);
        return tamanio < tamAntes;
    }

    private Nodo<T> eliminarRecursivo(Nodo<T> nodo, K llave) {
        if (nodo == null) {
            return null;
        }
        int cmp = llave.compareTo(obtenerLlave.apply(nodo.dato));

        if (cmp < 0) {
            nodo.izquierdo = eliminarRecursivo(nodo.izquierdo, llave);
        } else if (cmp > 0) {
            nodo.derecho = eliminarRecursivo(nodo.derecho, llave);
        } else {
            if (nodo.izquierdo == null || nodo.derecho == null) {
                Nodo<T> hijo = (nodo.izquierdo != null) ? nodo.izquierdo : nodo.derecho;
                nodo = hijo;
                tamanio--;
            } else {
                Nodo<T> sucesor = minimo(nodo.derecho);
                nodo.dato = sucesor.dato;
                nodo.derecho = eliminarRecursivo(nodo.derecho, obtenerLlave.apply(sucesor.dato));
            }
        }
        if (nodo == null) {
            return null;
        }
        actualizarAltura(nodo);
        return balancear(nodo);
    }

    public T buscar(K llave) {
        Nodo<T> nodo = buscarNodo(raiz, llave);
        return nodo == null ? null : nodo.dato;
    }

    private Nodo<T> buscarNodo(Nodo<T> nodo, K llave) {
        if (nodo == null) {
            return null;
        }
        int cmp = llave.compareTo(obtenerLlave.apply(nodo.dato));
        if (cmp == 0) {
            return nodo;
        }
        if (cmp < 0) {
            return buscarNodo(nodo.izquierdo, llave);
        }
        return buscarNodo(nodo.derecho, llave);
    }

    // recorre el arbol en orden y aplica la accion a cada nodo
    public void recorrerInOrden(Consumer<T> accion) {
        inOrden(raiz, accion);
    }

    private void inOrden(Nodo<T> nodo, Consumer<T> accion) {
        if (nodo == null) {
            return;
        }
        inOrden(nodo.izquierdo, accion);
        accion.accept(nodo.dato);
        inOrden(nodo.derecho, accion);
    }

    private int altura(Nodo<T> n) {
        return n == null ? 0 : n.altura;
    }

    private void actualizarAltura(Nodo<T> n) {
        n.altura = 1 + Math.max(altura(n.izquierdo), altura(n.derecho));
    }

    private int factorBalance(Nodo<T> n) {
        return n == null ? 0 : altura(n.izquierdo) - altura(n.derecho);
    }

    // rotacion simple a la derecha (caso LL)
    private Nodo<T> rotarDerecha(Nodo<T> y) {
        Nodo<T> x = y.izquierdo;
        Nodo<T> t2 = x.derecho;
        x.derecho = y;
        y.izquierdo = t2;
        actualizarAltura(y);
        actualizarAltura(x);
        return x;
    }

    // rotacion simple a la izquierda (caso RR)
    private Nodo<T> rotarIzquierda(Nodo<T> x) {
        Nodo<T> y = x.derecho;
        Nodo<T> t2 = y.izquierdo;
        y.izquierdo = x;
        x.derecho = t2;
        actualizarAltura(x);
        actualizarAltura(y);
        return y;
    }

    private Nodo<T> balancear(Nodo<T> nodo) {
        int balance = factorBalance(nodo);

        if (balance > 1 && factorBalance(nodo.izquierdo) >= 0) {
            return rotarDerecha(nodo);
        }
        if (balance > 1 && factorBalance(nodo.izquierdo) < 0) {
            nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            return rotarDerecha(nodo);
        }
        if (balance < -1 && factorBalance(nodo.derecho) <= 0) {
            return rotarIzquierda(nodo);
        }
        if (balance < -1 && factorBalance(nodo.derecho) > 0) {
            nodo.derecho = rotarDerecha(nodo.derecho);
            return rotarIzquierda(nodo);
        }
        return nodo;
    }

    private Nodo<T> minimo(Nodo<T> nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }
        return nodo;
    }

    public Nodo<T> getRaiz() {
        return raiz;
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    // genera el script DOT para visualizar el arbol en Graphviz
    public String toDot(String nombreGrafo) {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph ").append(nombreGrafo).append(" {\n");
        sb.append("  node [shape=circle, fontname=\"Helvetica\"];\n");

        if (raiz == null) {
            sb.append("  vacio [label=\"Arbol vacio\", shape=plaintext];\n");
        } else {
            dotRecursivo(raiz, sb);
        }
        sb.append("}\n");
        return sb.toString();
    }

    private void dotRecursivo(Nodo<T> nodo, StringBuilder sb) {
        if (nodo == null) return;
        int id = System.identityHashCode(nodo);
        String etiqueta = escaparDot(String.valueOf(nodo.dato)) + "\\nh=" + nodo.altura;
        sb.append(String.format("  n%d [label=\"%s\"];\n", id, etiqueta));

        if (nodo.izquierdo != null) {
            int idIzq = System.identityHashCode(nodo.izquierdo);
            sb.append(String.format("  n%d -> n%d [label=\"L\"];\n", id, idIzq));
            dotRecursivo(nodo.izquierdo, sb);
        }
        if (nodo.derecho != null) {
            int idDer = System.identityHashCode(nodo.derecho);
            sb.append(String.format("  n%d -> n%d [label=\"R\"];\n", id, idDer));
            dotRecursivo(nodo.derecho, sb);
        }
    }

    private static String escaparDot(String texto) {
        if (texto == null) return "null";
        return texto.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
