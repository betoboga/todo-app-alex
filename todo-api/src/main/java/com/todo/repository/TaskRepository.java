package com.todo.repository;

import java.util.List;

import com.todo.model.Task;

public interface TaskRepository {

    List<Task> findAll();
    
    Task devolverPorID(int id);

    boolean createTask(Task task);

    Task updateTask(Task task);

    Task deleteTask(int id);
}
