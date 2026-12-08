package com.todo.repository;

import com.todo.model.Task;

import java.util.List;

public interface TaskRepository {

    List<Task> findAll();

}
