package com.todo.service;

import com.todo.model.Task;

import java.util.List;

import com.todo.repository.impl.TaskRepositoryImpl;

public class TaskService {

    private TaskRepositoryImpl repository;
    
    public TaskService() {
        this.repository = new TaskRepositoryImpl();
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task devolverPorID(int id) {
        return repository.devolverPorID(id);
    }

    public List<Task> ordenarPorImportancia(String importancia){
        /*repository.ordenarPorImportancia(importancia);*/
        return null;
    }

    public boolean createTask(Task task) {
        return repository.createTask(task);
    }
}