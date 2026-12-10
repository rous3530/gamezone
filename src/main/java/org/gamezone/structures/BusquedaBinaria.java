package org.gamezone.structures;

import org.gamezone.model.tad.Videojuego;

public class BusquedaBinaria {

    public static Videojuego buscarPorId(Videojuego[] arr, int idObjetivo) {
        Ordenamiento.quickSort(arr, Ordenamiento.Criterio.ID);
        int izq = 0, der = arr.length - 1;
        while (izq <= der) {
            int mid = izq + (der - izq) / 2;
            int idActual = arr[mid].getIdVideojuego();
            if (idActual == idObjetivo) return arr[mid];
            if (idActual < idObjetivo) izq = mid + 1;
            else der = mid - 1;
        }
        return null;
    }

    public static Videojuego buscarPorNombre(Videojuego[] arr, String nombreObjetivo) {
        Ordenamiento.quickSort(arr, Ordenamiento.Criterio.NOMBRE);
        int izq = 0, der = arr.length - 1;
        while (izq <= der) {
            int mid = izq + (der - izq) / 2;
            int cmp = arr[mid].getNombre().compareToIgnoreCase(nombreObjetivo.trim());
            if (cmp == 0) return arr[mid];
            if (cmp < 0) izq = mid + 1;
            else der = mid - 1;
        }
        return null;
    }
}