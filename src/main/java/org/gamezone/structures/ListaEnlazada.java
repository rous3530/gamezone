package org.gamezone.structures;

import org.gamezone.model.tad.Videojuego;

public class ListaEnlazada {
    private static class Nodo {
        Videojuego dato;
        Nodo siguiente;
        Nodo(Videojuego dato) { this.dato = dato; }
    }

    private Nodo cabeza;
    private int tamanio;

    public void insertar(Videojuego juego) {
        Nodo nuevo = new Nodo(juego);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo actual = cabeza;
            while (actual.siguiente != null) actual = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamanio++;
    }

    public Videojuego buscarPorId(int id) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.dato.getIdVideojuego() == id) return actual.dato;
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean eliminarPorId(int id) {
        if (cabeza == null) return false;
        if (cabeza.dato.getIdVideojuego() == id) {
            cabeza = cabeza.siguiente;
            tamanio--;
            return true;
        }
        Nodo actual = cabeza;
        while (actual.siguiente != null) {
            if (actual.siguiente.dato.getIdVideojuego() == id) {
                actual.siguiente = actual.siguiente.siguiente;
                tamanio--;
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    public void limpiar() {
        cabeza = null;
        tamanio = 0;
    }

    public int getTamanio() { return tamanio; }

    public Videojuego[] toArray() {
        Videojuego[] arreglo = new Videojuego[tamanio];
        Nodo actual = cabeza;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }
}