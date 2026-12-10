package org.gamezone.controller;

import org.gamezone.dao.VentaDAO;
import org.gamezone.dao.VideojuegoDAO;
import org.gamezone.model.tad.Venta;
import org.gamezone.model.tad.Videojuego;
import org.gamezone.structures.*;

import java.sql.SQLException;
import java.util.List;

public class TiendaController {
    private final ListaEnlazada inventarioLista = new ListaEnlazada();
    private final ColaVentas colaVentas = new ColaVentas();
    private final PilaHistorial pilaHistorial = new PilaHistorial();
    private final VideojuegoDAO videojuegoDAO = new VideojuegoDAO();
    private final VentaDAO ventaDAO = new VentaDAO();

    public void sincronizarInventario() throws SQLException {
        videojuegoDAO.cargarTodosEnLista(inventarioLista);
    }

    public Videojuego[] obtenerInventarioArreglo() {
        return inventarioLista.toArray();
    }

    public Videojuego[] obtenerInventarioOrdenado(Ordenamiento.Criterio criterio) {
        Videojuego[] arr = inventarioLista.toArray();
        Ordenamiento.quickSort(arr, criterio);
        return arr;
    }

    public Videojuego buscarJuegoBinarioPorId(int id) {
        return BusquedaBinaria.buscarPorId(inventarioLista.toArray(), id);
    }

    public Videojuego buscarJuegoBinarioPorNombre(String nombre) {
        return BusquedaBinaria.buscarPorNombre(inventarioLista.toArray(), nombre);
    }

    public void agregarVideojuego(String nombre, String genero, String plataforma, double precio, int stock) throws SQLException {
        Videojuego nuevo = new Videojuego(0, nombre.trim(), genero, plataforma, precio, stock);
        videojuegoDAO.insertar(nuevo);
        sincronizarInventario();
        pilaHistorial.apilar("ALTA: " + nombre.trim() + " (" + stock + " uds.)");
    }

    public void editarVideojuego(int id, double precio, int stock) throws SQLException {
        videojuegoDAO.actualizar(id, precio, stock);
        sincronizarInventario();
        pilaHistorial.apilar("EDICIÓN ID #" + id + " -> Precio: $" + precio + ", Stock: " + stock);
    }

    public void eliminarVideojuego(int id) throws SQLException {
        videojuegoDAO.eliminar(id);
        sincronizarInventario();
        pilaHistorial.apilar("BAJA ID #" + id);
    }

    public Venta procesarVenta(int idVideojuego, int cantidad) throws SQLException {
        if (cantidad <= 0) throw new SQLException("La cantidad debe ser mayor a 0.");
        colaVentas.encolar(new ColaVentas.SolicitudVenta(idVideojuego, cantidad));
        ColaVentas.SolicitudVenta turno = colaVentas.desencolar();
        Venta ventaRealizada = ventaDAO.registrarVentaTransaccional(turno.idVideojuego, turno.cantidad);
        sincronizarInventario();
        pilaHistorial.apilar("VENTA Folio #" + ventaRealizada.getFolioVenta() + " ($" + ventaRealizada.getTotal() + ")");
        return ventaRealizada;
    }

    public List<Venta> obtenerHistorialVentas() throws SQLException {
        return ventaDAO.listarHistorial();
    }

    public String[] obtenerHistorialAuditoria() {
        return pilaHistorial.toArray();
    }
}