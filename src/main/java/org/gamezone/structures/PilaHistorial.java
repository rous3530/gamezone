package org.gamezone.structures;

public class PilaHistorial {
    private static class Nodo {
        String accion;
        Nodo siguiente;
        Nodo(String accion) { this.accion = accion; }
    }

    private Nodo cima;
    private int tamanio;

    public void apilar(String accion) {
        Nodo nuevo = new Nodo(accion);
        nuevo.siguiente = cima;
        cima = nuevo;
        tamanio++;
    }

    public String desapilar() {
        if (cima == null) return null;
        String dato = cima.accion;
        cima = cima.siguiente;
        tamanio--;
        return dato;
    }

    public String[] toArray() {
        String[] historial = new String[tamanio];
        Nodo actual = cima;
        int i = 0;
        while (actual != null) {
            historial[i++] = actual.accion;
            actual = actual.siguiente;
        }
        return historial;
    }
}