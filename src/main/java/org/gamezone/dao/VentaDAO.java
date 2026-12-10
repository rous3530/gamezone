package org.gamezone.dao;

import org.gamezone.model.tad.Venta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    public Venta registrarVentaTransaccional(int idVideojuego, int cantidad) throws SQLException {
        String selectSql = "SELECT nombre, precio_unitario, stock FROM videojuegos WHERE id_videojuego = ? FOR UPDATE";
        String updateStockSql = "UPDATE videojuegos SET stock = stock - ? WHERE id_videojuego = ?";
        String insertVentaSql = "INSERT INTO ventas (id_videojuego, cantidad, total) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                String nombreJuego;
                double precioUnitario;
                int stockActual;

                try (PreparedStatement psSel = con.prepareStatement(selectSql)) {
                    psSel.setInt(1, idVideojuego);
                    try (ResultSet rs = psSel.executeQuery()) {
                        if (!rs.next()) throw new SQLException("El videojuego seleccionado no existe.");
                        nombreJuego = rs.getString("nombre");
                        precioUnitario = rs.getDouble("precio_unitario");
                        stockActual = rs.getInt("stock");
                    }
                }

                if (stockActual < cantidad) {
                    throw new SQLException("Stock insuficiente. Disponible: " + stockActual + " unidades.");
                }

                double total = precioUnitario * cantidad;

                try (PreparedStatement psUpd = con.prepareStatement(updateStockSql)) {
                    psUpd.setInt(1, cantidad);
                    psUpd.setInt(2, idVideojuego);
                    psUpd.executeUpdate();
                }

                int folioGenerado = 0;
                try (PreparedStatement psIns = con.prepareStatement(insertVentaSql, Statement.RETURN_GENERATED_KEYS)) {
                    psIns.setInt(1, idVideojuego);
                    psIns.setInt(2, cantidad);
                    psIns.setDouble(3, total);
                    psIns.executeUpdate();
                    try (ResultSet keys = psIns.getGeneratedKeys()) {
                        if (keys.next()) folioGenerado = keys.getInt(1);
                    }
                }

                con.commit();
                return new Venta(folioGenerado, idVideojuego, nombreJuego, cantidad, precioUnitario, total, "Recién registrada");
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Venta> listarHistorial() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = """
            SELECT v.folio_venta, v.id_videojuego, j.nombre, v.cantidad, j.precio_unitario, v.total, v.fecha_venta
            FROM ventas v
            INNER JOIN videojuegos j ON v.id_videojuego = j.id_videojuego
            ORDER BY v.folio_venta DESC
        """;
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Venta(
                        rs.getInt("folio_venta"),
                        rs.getInt("id_videojuego"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getDouble("total"),
                        rs.getString("fecha_venta")
                ));
            }
        }
        return lista;
    }
}