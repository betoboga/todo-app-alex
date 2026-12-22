package com.todo;

import java.io.IOException;
import java.net.InetSocketAddress;

import com.sun.net.httpserver.HttpServer;
import com.todo.controller.TaskController;


public class Main {

    public static void main(String[] args) throws IOException {
        // Inyección manual de dependencias: repository -> service -> controller
        TaskController taskController = new TaskController();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/tasks", taskController::handle); /** localhost:8080/tasks */
        server.createContext("/task/", taskController::handle); /** localhost:8080/task/{id} */
        server.start(); 

        System.out.println("Servidor en http://localhost:8080");
        System.out.println("main terminado");
    }
}
