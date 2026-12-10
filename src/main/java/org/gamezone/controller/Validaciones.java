package org.gamezone.controller;

public class Validaciones {

    public static String validarNuevoVideojuego(String nombre, String precioStr, String stockStr) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "El nombre del videojuego es obligatorio.";
        }
        try {
            double precio = Double.parseDouble(precioStr);
            if (precio <= 0) return "El precio unitario debe ser mayor a $0.00.";
        } catch (NumberFormatException e) {
            return "El precio debe ser un número válido.";
        }
        try {
            int stock = Integer.parseInt(stockStr);
            if (stock < 0) return "El stock no puede ser negativo.";
        } catch (NumberFormatException e) {
            return "El stock debe ser un número entero válido.";
        }
        return null;
    }

    public static String validarEdicion(String precioStr, String stockStr) {
        try {
            double precio = Double.parseDouble(precioStr);
            if (precio <= 0) return "El precio debe ser mayor a $0.00.";
        } catch (NumberFormatException e) {
            return "Precio inválido.";
        }
        try {
            int stock = Integer.parseInt(stockStr);
            if (stock < 0) return "El stock no puede ser negativo.";
        } catch (NumberFormatException e) {
            return "Stock inválido.";
        }
        return null;
    }
}