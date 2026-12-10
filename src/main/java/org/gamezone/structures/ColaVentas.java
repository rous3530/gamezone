package org.gamezone.structures;

public class ColaVentas {
    public static class SolicitudVenta {
        public final int idVideojuego;
        public final int cantidad;

        public SolicitudVenta(int idVideojuego, int cantidad) {
            this.idVideojuego = idVideojuego;
            this.cantidad = cantidad;
        }
    }

    private static class Nodo {
        SolicitudVenta dato;
        Nodo siguiente;
        Nodo(SolicitudVenta dato) { this.dato = dato; }
    }

    private Nodo frente;
    private Nodo fin;
    private int tamanio;

    public void encolar(SolicitudVenta solicitud) {
        Nodo nuevo = new Nodo(solicitud);
        if (fin != null) fin.siguiente = nuevo;
        fin = nuevo;
        if (frente == null) frente = nuevo;
        tamanio++;
    }

    public SolicitudVenta desencolar() {
        if (frente == null) return null;
        SolicitudVenta dato = frente.dato;
        frente = frente.siguiente;
        if (frente == null) fin = null;
        tamanio--;
        return dato;
    }

    public boolean estaVacia() { return frente == null; }
    public int getTamanio() { return tamanio; }
}