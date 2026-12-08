package com.todo.repository;

import java.util.ArrayList;
import java.util.List;

import com.todo.model.Task;


//**Clase java en local -----> Se usara el reposuitory conectado a la base de datos */
public class InMemoryTaskRepository implements TaskRepository {

    // Datos en memoria mientras la aplicación está en marcha
    private final List<Task> tasks = new ArrayList<>();

    public InMemoryTaskRepository() {
        //TODO: AGREGAR CATEGORÍA A LAS TAREAS (EJEMPLO: "Trabajo", "Personal", "Hogar", etc.)
        //TODO AÑADIR CATEGORIA IMPORTANCIA (EJEMPLO: "Alta", "Media", "Baja")
        tasks.add(new Task(1, "Aprender Java", true ));
        tasks.add(new Task(2, "Crear la API de tareas", false));
        tasks.add(new Task(3, "Probar GET /tasks en Postman", false ));
    }

    @Override
    public List<Task> findAll() {
        return tasks;
    }

    @Override
    public Task devolverPorID(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                return task;
            }
        }
        return null;
    }
}