package org.gamezone.views;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import org.gamezone.controller.TiendaController;
import org.gamezone.controller.Validaciones;
import org.gamezone.model.tad.Venta;
import org.gamezone.model.tad.Videojuego;
import org.gamezone.structures.Ordenamiento;
import org.gamezone.dao.AdminDAO;

import java.util.Map;

public class WebServer {

    public static void iniciar(TiendaController controller, AdminDAO adminDAO, int puerto) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/public", Location.CLASSPATH);
            config.bundledPlugins.enableCors(cors -> cors.addRule(it -> it.anyHost()));
        });

        // 1. Filtro de seguridad para proteger páginas y operaciones de administrador
        app.before(ctx -> {
            String path = ctx.path();
            boolean esAdmin = Boolean.TRUE.equals(ctx.sessionAttribute("adminAutenticado"));

            // Bloquear acceso directo a las vistas HTML de Inventario y Punto de Venta
            if ((path.equals("/inventario.html") || path.equals("/ventas.html") || path.equals("/punto-venta.html")) && !esAdmin) {
                ctx.redirect("/login.html");
                return;
            }

            // Bloquear modificaciones al inventario (POST, PUT, DELETE), ventas y auditoría
            boolean esRutaProtegidaApi =
                    (path.startsWith("/api/inventario") && !ctx.method().name().equals("GET")) ||
                            path.startsWith("/api/ventas") ||
                            path.startsWith("/api/auditoria");

            if (esRutaProtegidaApi && !esAdmin) {
                ctx.status(401).json(Map.of("error", "No autorizado. Inicia sesión como administrador."));
            }
        });

        // 2. Endpoints de inicio y cierre de sesión
        app.post("/api/login", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            String usuario = String.valueOf(body.getOrDefault("usuario", ""));
            String password = String.valueOf(body.getOrDefault("password", ""));

            if (adminDAO.validarCredenciales(usuario, password)) {
                ctx.sessionAttribute("adminAutenticado", true);
                ctx.sessionAttribute("adminUsuario", usuario);
                ctx.status(200).json(Map.of("mensaje", "Sesión iniciada correctamente."));
            } else {
                ctx.status(401).json(Map.of("error", "Usuario o contraseña incorrectos."));
            }
        });

        app.get("/api/sesion", ctx -> {
            boolean esAdmin = Boolean.TRUE.equals(ctx.sessionAttribute("adminAutenticado"));
            String usuario = ctx.sessionAttribute("adminUsuario");
            ctx.json(Map.of(
                    "autenticado", esAdmin,
                    "usuario", usuario != null ? usuario : ""
            ));
        });

        app.post("/api/logout", ctx -> {
            ctx.req().getSession().invalidate();
            ctx.status(200).json(Map.of("mensaje", "Sesión cerrada."));
        });

        // 3. Rutas públicas de consulta (Catálogo)
        app.get("/api/inventario", ctx -> {
            controller.sincronizarInventario();
            ctx.json(controller.obtenerInventarioArreglo());
        });

        app.get("/api/inventario/ordenar", ctx -> {
            String criterioStr = ctx.queryParamAsClass("criterio", String.class).getOrDefault("ID");
            Ordenamiento.Criterio criterio = Ordenamiento.Criterio.valueOf(criterioStr.toUpperCase());
            controller.sincronizarInventario();
            ctx.json(controller.obtenerInventarioOrdenado(criterio));
        });

        app.get("/api/inventario/binario", ctx -> {
            controller.sincronizarInventario();
            String idParam = ctx.queryParam("id");
            String nombreParam = ctx.queryParam("nombre");
            Videojuego encontrado = null;

            if (idParam != null && !idParam.isBlank()) {
                encontrado = controller.buscarJuegoBinarioPorId(Integer.parseInt(idParam.trim()));
            } else if (nombreParam != null && !nombreParam.isBlank()) {
                encontrado = controller.buscarJuegoBinarioPorNombre(nombreParam);
            }

            if (encontrado != null) ctx.json(encontrado);
            else ctx.status(404).json(Map.of("error", "Videojuego no encontrado mediante búsqueda binaria."));
        });

        // 4. Rutas protegidas de escritura (Inventario, Ventas y Auditoría)
        app.post("/api/inventario", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            String nombre = String.valueOf(body.getOrDefault("nombre", ""));
            String genero = String.valueOf(body.getOrDefault("genero", "Acción"));
            String plataforma = String.valueOf(body.getOrDefault("plataforma", "PS5"));
            String precio = String.valueOf(body.getOrDefault("precio_unitario", "0"));
            String stock = String.valueOf(body.getOrDefault("stock", "0"));

            String error = Validaciones.validarNuevoVideojuego(nombre, precio, stock);
            if (error != null) {
                ctx.status(400).json(Map.of("error", error));
                return;
            }

            controller.agregarVideojuego(nombre, genero, plataforma, Double.parseDouble(precio), Integer.parseInt(stock));
            ctx.status(201).json(Map.of("mensaje", "Videojuego registrado correctamente en MySQL y ListaEnlazada."));
        });

        app.put("/api/inventario/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            String precio = String.valueOf(body.getOrDefault("precio_unitario", "0"));
            String stock = String.valueOf(body.getOrDefault("stock", "0"));

            String error = Validaciones.validarEdicion(precio, stock);
            if (error != null) {
                ctx.status(400).json(Map.of("error", error));
                return;
            }

            controller.editarVideojuego(id, Double.parseDouble(precio), Integer.parseInt(stock));
            ctx.json(Map.of("mensaje", "Videojuego actualizado correctamente."));
        });

        app.delete("/api/inventario/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            try {
                controller.eliminarVideojuego(id);
                ctx.json(Map.of("mensaje", "Videojuego eliminado correctamente."));
            } catch (Exception e) {
                ctx.status(400).json(Map.of("error", e.getMessage()));
            }
        });

        app.get("/api/ventas", ctx -> ctx.json(controller.obtenerHistorialVentas()));
        app.get("/api/auditoria", ctx -> ctx.json(controller.obtenerHistorialAuditoria()));

        app.post("/api/ventas", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            int idJuego = Integer.parseInt(String.valueOf(body.get("id_videojuego")));
            int cantidad = Integer.parseInt(String.valueOf(body.get("cantidad")));

            try {
                Venta venta = controller.procesarVenta(idJuego, cantidad);
                ctx.status(201).json(venta);
            } catch (Exception e) {
                ctx.status(400).json(Map.of("error", e.getMessage()));
            }
        });

        app.start(puerto);
    }
}