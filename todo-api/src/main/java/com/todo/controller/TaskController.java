package com.todo.controller;

import com.sun.net.httpserver.HttpExchange;
import com.todo.http.HttpResponses;
import com.todo.model.Task;
import com.todo.service.TaskService;

import java.io.IOException;
import java.util.List;

public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // Decide qué método atiende la petición según el método HTTP y la ruta
    public void handle(HttpExchange ex) throws IOException {
        String metodo = ex.getRequestMethod();
        String ruta = ex.getRequestURI().getPath();

        if (metodo.equals("GET") && ruta.equals("/tasks")) {
            getAll(ex);
        } else if (metodo.equals("GET") && ruta.startsWith("/tasks/")) {
            devolverPorID(ex);
        } else if (metodo.equals("POST") && ruta.equals("/tasks")) {
            create(ex);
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

    // Crea una nueva tarea; de momento responde 501
    private void create(HttpExchange ex) throws IOException {
        // TODO (alumno): leer el cuerpo de la petición, crear la tarea y responder 201.
        HttpResponses.send(ex, 501, "No implementado");
    }

    // TODO (alumno): quedan por implementar PUT /tasks/{id}/completar y DELETE /tasks/{id}.
}