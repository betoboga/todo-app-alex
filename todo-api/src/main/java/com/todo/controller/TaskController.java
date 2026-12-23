package com.todo.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.todo.http.HttpResponses;
import com.todo.model.Task;
import com.todo.service.TaskService;

public class TaskController {
    
    private TaskService service;

    public TaskController() {
        this.service = new TaskService();
    }

    // Decide qué método atiende la petición según el método HTTP y la ruta
    public void handle(HttpExchange ex) throws IOException {
        String metodo = ex.getRequestMethod();
        String ruta = ex.getRequestURI().getPath();
        
        if (metodo.equals("GET") && ruta.equals("/tasks")) {
            getAll(ex);
        }else if (metodo.equals("GET") && ruta.startsWith("/tasks/nombre-propio/")) {
            devolverNombrePorID(ex);
        }else if (metodo.equals("GET") && ruta.startsWith("/tasks/importancia/")) {
            ordenarPorImportancia(ex);
            ordenarPorImportancia(ex);
        } else if (metodo.equals("POST") && ruta.equals("/tasks")) {
            create(ex);
        } else if (metodo.equals("GET") && ruta.startsWith("/tasks/")) {
            devolverPorID(ex);
        } else {
            HttpResponses.send(ex, 404, "No encontrado");
        }
    }

    // Devuelve todas las tareas en un array JSON
    private void getAll(HttpExchange ex) throws IOException {
        List<Task> tasks = service.findAll();
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(tasks.get(i).toJson());
        }

        json.append("]");
        HttpResponses.sendJson(ex, 200, json.toString());
    }

    // Devuelve una tarea por su id
    private void devolverPorID(HttpExchange ex) throws IOException {
        String ruta = ex.getRequestURI().getPath();
        String idTexto = ruta.substring("/tasks/".length());

        int id;
        try {
            id = Integer.parseInt(idTexto);
        } catch (NumberFormatException e) {
            HttpResponses.send(ex, 400, "ID no válido");
            return;
        }

        Task task = service.devolverPorID(id);
        if (task == null) {
            HttpResponses.send(ex, 404, "Tarea no encontrada");
            return;
        }

        HttpResponses.sendJson(ex, 200, task.toJson());
    }
    private void ordenarPorImportancia(HttpExchange ex) throws IOException{
    String ruta = ex.getRequestURI().getPath();
    String importancia = ruta.substring(ruta.lastIndexOf("/") + 1);

        if(importancia.isEmpty()){
            HttpResponses.send(ex, 400, "El título no puede estar vacío");
        }
        List<Task> tasks = service.ordenarPorImportancia(importancia);
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < tasks.size(); i++) {
            if (i > 0) {
                json.append(",");
            }
            json.append(tasks.get(i).toJson());
        }

        json.append("]");
        HttpResponses.sendJson(ex, 200, json.toString());
    }

    // Devuelve solo el nombre de una tarea por su id
    private void devolverNombrePorID(HttpExchange ex) throws IOException {
        String ruta = ex.getRequestURI().getPath();
        String idTexto = ruta.substring("/tasks/nombre-propio/".length());

        int id;
        try {
            id = Integer.parseInt(idTexto);
        } catch (NumberFormatException e) {
            HttpResponses.send(ex, 400, "ID no válido");
            return;
        }

        Task task = service.devolverPorID(id);
        if (task == null) {
            HttpResponses.send(ex, 404, "Tarea no encontrada");
            return;
        }

        HttpResponses.send(ex, 200, task.getTitulo());
    }

    // Crea una nueva tarea con el título que llega en el cuerpo de la petición
    private void create(HttpExchange ex) throws IOException {
        String titulo = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();

        if (titulo.isEmpty()) {
            HttpResponses.send(ex, 400, "El título no puede estar vacío");
            return;
        }

        Task task = new Task( titulo, false);
        if (!service.createTask(task)) {
            HttpResponses.send(ex, 500, "No se ha podido crear la tarea");
            return;
        }

        HttpResponses.sendJson(ex, 201, task.toJson());
    }

 
}