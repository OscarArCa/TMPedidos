package com.oscar.tmpedidos.models;

public class modelCategorias {
    private String id;
    private String nombre;
    private String url; // 🔹 Nuevo campo para la imagen

    public modelCategorias() {
        // Constructor vacío requerido por Firebase
    }

    public modelCategorias(String id, String nombre, String url) {
        this.id = id;
        this.nombre = nombre;
        this.url = url;
    }

    // Getter y Setter para id
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Getter y Setter para nombre
    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    // Getter y Setter para url
    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
