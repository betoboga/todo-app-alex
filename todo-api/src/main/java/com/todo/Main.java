package com.todo;

import com.sun.net.httpserver.HttpServer;
import com.todo.controller.TaskController;
import com.todo.repository.InMemoryTaskRepository;
import com.todo.repository.TaskRepository;
import com.todo.service.TaskService;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {
        // Inyección manual de dependencias: repository -> service -> controller

        TaskController controller = new TaskController();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/tasks", controller::handle);
        server.start(); 

        System.out.println("Servidor en http://localhost:8080");
        System.out.println("main terminado");
    }


 
}
