package com.todo.repository;

import com.todo.model.Task;

import java.util.ArrayList;
import java.util.List;

public class InMemoryTaskRepository implements TaskRepository {

    // Datos en memoria mientras la aplicación está en marcha
    private final List<Task> tasks = new ArrayList<>();

    public InMemoryTaskRepository() {
        tasks.add(new Task(1, "Aprender Java", true));
        tasks.add(new Task(2, "Crear la API de tareas", false));
        tasks.add(new Task(3, "Probar GET /tasks en Postman", false));
    }

    @Override
    public List<Task> findAll() {
        return tasks;
    }
}
