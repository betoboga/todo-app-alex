package com.todo.repository;

import java.util.ArrayList;
import java.util.List;

import com.todo.model.Task;


//**Clase java en local -----> Se usara el reposuitory conectado a la base de datos */
public class InMemoryTaskRepository implements TaskRepository {

    // Datos en memoria mientras la aplicación está en marcha
    private final List<Task> tasks = new ArrayList<>();

    public InMemoryTaskRepository() {
        tasks.add(new Task(1, "Aprender Java", true, "Trabajo", "Alta"));
        tasks.add(new Task(2, "Crear la API de tareas", false, "Personal", "Media"));
        tasks.add(new Task(3, "Probar GET /tasks en Postman", false, "Hogar", "Baja"));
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

    @Override
    public boolean createTask(Task task) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createTask'");
    }

    @Override
    public Task updateTask(Task task) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'updateTask'");
    }

    @Override
    public Task deleteTask(int id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deleteTask'");
    }

    //TODO: CREATE TASK

}