package com.example.salvadordesemestres.vistas.vistas;

/**
 * Modelo requerido por firebase realtime Database
 */
public class SesionEstudio {
    private String id;
    private String correoUsuario;
    private String tema;
    private String descripcion;
    private String tiempo;

    public SesionEstudio() {
    }

    public SesionEstudio(String id, String correoUsuario, String tema, String descripcion, String tiempo) {
        this.id = id;
        this.correoUsuario = correoUsuario;
        this.tema = tema;
        this.descripcion = descripcion;
        this.tiempo = tiempo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCorreoUsuario() { return correoUsuario; }
    public void setCorreoUsuario(String correoUsuario) { this.correoUsuario = correoUsuario; }

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTiempo() { return tiempo; }
    public void setTiempo(String tiempo) { this.tiempo = tiempo; }
}
