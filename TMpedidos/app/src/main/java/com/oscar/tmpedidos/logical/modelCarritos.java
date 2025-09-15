package com.oscar.tmpedidos.logical;

public class modelCarritos {
    private String idProducto;
    private String nombre;
    private String foto;
    private double precio;
    private int cantidad;

    public modelCarritos() {} // Constructor vacío para Firestore

    public modelCarritos(String idProducto, String nombre, String foto, double precio, int cantidad) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.foto = foto;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public String getIdProducto() { return idProducto; }
    public void setIdProducto(String idProducto) { this.idProducto = idProducto; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}