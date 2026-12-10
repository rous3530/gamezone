package org.gamezone.structures;

import org.gamezone.model.tad.Videojuego;

public class Ordenamiento {
    public enum Criterio { ID, PRECIO, NOMBRE }

    public static void quickSort(Videojuego[] arr, Criterio criterio) {
        if (arr == null || arr.length <= 1) return;
        quickSortRec(arr, 0, arr.length - 1, criterio);
    }

    private static void quickSortRec(Videojuego[] arr, int izq, int der, Criterio criterio) {
        if (izq >= der) return;
        int pivoteIdx = particionar(arr, izq, der, criterio);
        quickSortRec(arr, izq, pivoteIdx - 1, criterio);
        quickSortRec(arr, pivoteIdx + 1, der, criterio);
    }

    private static int particionar(Videojuego[] arr, int izq, int der, Criterio criterio) {
        Videojuego pivote = arr[der];
        int i = izq - 1;
        for (int j = izq; j < der; j++) {
            if (comparar(arr[j], pivote, criterio) <= 0) {
                i++;
                Videojuego temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        Videojuego temp = arr[i + 1];
        arr[i + 1] = arr[der];
        arr[der] = temp;
        return i + 1;
    }

    private static int comparar(Videojuego a, Videojuego b, Criterio criterio) {
        return switch (criterio) {
            case ID -> Integer.compare(a.getIdVideojuego(), b.getIdVideojuego());
            case PRECIO -> Double.compare(a.getPrecioUnitario(), b.getPrecioUnitario());
            case NOMBRE -> a.getNombre().compareToIgnoreCase(b.getNombre());
        };
    }
}