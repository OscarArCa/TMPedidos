package com.oscar.tmpedidos.models;

public class modelClientes {
    private String id;       // 🔹 ID real del documento en Firestore
    private String nombre;
    private String dni;
    private String direccion;

    public modelClientes() {} // 🔹 Necesario para Firestore

    public modelClientes(String nombre, String dni, String direccion) {
        this.nombre = nombre;
        this.dni = dni;
        this.direccion = direccion;
    }

    // Getters
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDni() { return dni; }
    public String getDireccion() { return direccion; }

    // Setters
    public void setId(String id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDni(String dni) { this.dni = dni; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
