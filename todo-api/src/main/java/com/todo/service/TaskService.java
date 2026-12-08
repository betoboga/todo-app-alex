package com.todo.service;

import com.todo.model.Task;
import com.todo.repository.InMemoryTaskRepository;
import com.todo.repository.TaskRepository;

import java.util.List;

public class TaskService {

    private InMemoryTaskRepository repository;

    public TaskService() {
        this.repository = new InMemoryTaskRepository();
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task devolverPorID(int id) {
        return repository.devolverPorID(id);
    }
}