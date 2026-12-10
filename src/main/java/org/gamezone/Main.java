package org.gamezone;

import org.gamezone.controller.TiendaController;
import org.gamezone.dao.AdminDAO;
import org.gamezone.views.WebServer;

public class Main {
    public static void main(String[] args) {
        try {
            TiendaController controller = new TiendaController();
            AdminDAO adminDAO = new AdminDAO();
            controller.sincronizarInventario();

            int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
            WebServer.iniciar(controller, adminDAO, puerto);
            System.out.println("Servidor GameZone activo en: http://localhost:" + puerto);
        } catch (Exception e) {
            System.err.println("Error al iniciar GameZone Web: " + e.getMessage());
        }
    }
}