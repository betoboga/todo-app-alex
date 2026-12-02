package com.todo.model;

public class Task {

    private int id;
    private String titulo;
    private boolean completada;

    public Task(int id, String titulo, boolean completada) {
        this.id = id;
        this.titulo = titulo;
        this.completada = completada;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public boolean isCompletada() {
        return completada;
    }

    // Construye el JSON a mano, sin librerías
    public String toJson() {
        String tituloEscapado = titulo.replace("\"", "\\\"");
        return String.format(
                "{\"id\":%d,\"titulo\":\"%s\",\"completada\":%b}",
                id, tituloEscapado, completada
        );
    }

    @Override
    public String toString() {
        String estado = completada ? "completada" : "pendiente";
        return "#" + id + " [" + estado + "] " + titulo;
    }
}
