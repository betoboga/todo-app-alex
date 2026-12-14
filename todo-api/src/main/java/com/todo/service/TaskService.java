package com.todo.service;

import com.todo.model.Task;
import com.todo.repository.InMemoryTaskRepository;

import java.util.List;

public class TaskService {

    private InMemoryTaskRepository repository;
//TODO: Cambiar al TaskRepositoryImpl
    public TaskService() {
        this.repository = new InMemoryTaskRepository();
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task devolverPorID(int id) {
        return repository.devolverPorID(id);
    }


    //TODO: CREAR TASK
}