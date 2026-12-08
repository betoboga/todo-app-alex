package com.todo.service;

import com.todo.model.Task;
import com.todo.repository.TaskRepository;

import java.util.List;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task devolverPorID(int id) {
        return repository.devolverPorID(id);
    }
}