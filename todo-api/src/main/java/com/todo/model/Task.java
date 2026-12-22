package com.todo.model;

public class Task {

    private int id;
    private String titulo;
    private boolean completada;
    private String categoria;
    private String importancia;

    



    public Task(int id, String titulo, boolean completada) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
        this.categoria = "General";
        this.importancia = "Media";
    }
    public Task( String titulo, boolean completada) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
        this.categoria = "General";
        this.importancia = "Media";
    }

    public Task(int id, String titulo, boolean completada, String categoria, String importancia) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
        this.categoria = categoria;
        this.importancia = importancia;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isCompletada() {
        return completada;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getImportancia() {
        return importancia;
    }

    // Construye el JSON a mano, sin librerías
    public String toJson() {
        String tituloEscapado = titulo.replace("\"", "\\\"");
        String categoriaEscapada = categoria != null ? categoria.replace("\"", "\\\"") : "";
        String importanciaEscapada = importancia != null ? importancia.replace("\"", "\\\"") : "";
        return String.format(
                "{\"id\":%d,\"titulo\":\"%s\",\"completada\":%b,\"categoria\":\"%s\",\"importancia\":\"%s\"}",
                id, tituloEscapado, completada, categoriaEscapada, importanciaEscapada
        );
    }

    @Override
    public String toString() {
        String estado = completada ? "completada" : "pendiente";
        return "#" + id + " [" + estado + "] " + titulo + " (" + categoria + " - " + importancia + ")";
    }
}