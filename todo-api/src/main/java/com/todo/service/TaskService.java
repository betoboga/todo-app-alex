package com.todo.service;

import com.todo.model.Task;
import com.todo.repository.InMemoryTaskRepository;


import java.util.List;

public class TaskService {

    private InMemoryTaskRepository inMemoryTaskRepository;

    public TaskService() {
        this.inMemoryTaskRepository = new InMemoryTaskRepository();
    }

    public List<Task> findAll() {
        return inMemoryTaskRepository.findAll();
    }
}
