package org.gamezone.model.tad;

public class Venta {
    private int folioVenta;
    private int idVideojuego;
    private String nombreJuego;
    private int cantidad;
    private double precioUnitario;
    private double total;
    private String fechaHora;

    public Venta() {}

    public Venta(int folioVenta, int idVideojuego, String nombreJuego, int cantidad, double precioUnitario, double total, String fechaHora) {
        this.folioVenta = folioVenta;
        this.idVideojuego = idVideojuego;
        this.nombreJuego = nombreJuego;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.total = total;
        this.fechaHora = fechaHora;
    }

    public int getFolioVenta() { return folioVenta; }
    public void setFolioVenta(int folioVenta) { this.folioVenta = folioVenta; }

    public int getIdVideojuego() { return idVideojuego; }
    public void setIdVideojuego(int idVideojuego) { this.idVideojuego = idVideojuego; }

    public String getNombreJuego() { return nombreJuego; }
    public void setNombreJuego(String nombreJuego) { this.nombreJuego = nombreJuego; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(double precioUnitario) { this.precioUnitario = precioUnitario; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getFechaHora() { return fechaHora; }
    public void setFechaHora(String fechaHora) { this.fechaHora = fechaHora; }
}