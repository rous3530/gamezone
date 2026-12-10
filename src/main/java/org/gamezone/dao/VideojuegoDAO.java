package org.gamezone.dao;

import org.gamezone.model.tad.Videojuego;
import org.gamezone.structures.ListaEnlazada;

import java.sql.*;

public class VideojuegoDAO {

    public void cargarTodosEnLista(ListaEnlazada lista) throws SQLException {
        lista.limpiar();
        String sql = "SELECT id_videojuego, nombre, genero, plataforma, precio_unitario, stock FROM videojuegos ORDER BY id_videojuego ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.insertar(new Videojuego(
                        rs.getInt("id_videojuego"),
                        rs.getString("nombre"),
                        rs.getString("genero"),
                        rs.getString("plataforma"),
                        rs.getDouble("precio_unitario"),
                        rs.getInt("stock")
                ));
            }
        }
    }

    public void insertar(Videojuego j) throws SQLException {
        String sql = "INSERT INTO videojuegos (nombre, genero, plataforma, precio_unitario, stock) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, j.getNombre());
            ps.setString(2, j.getGenero());
            ps.setString(3, j.getPlataforma());
            ps.setDouble(4, j.getPrecioUnitario());
            ps.setInt(5, j.getStock());
            ps.executeUpdate();
        }
    }

    public void actualizar(int id, double precio, int stock) throws SQLException {
        String sql = "UPDATE videojuegos SET precio_unitario = ?, stock = ? WHERE id_videojuego = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, precio);
            ps.setInt(2, stock);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM videojuegos WHERE id_videojuego = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}