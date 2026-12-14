package com.todo.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import com.todo.database.ConexionBD;
import com.todo.model.Task;
import com.todo.repository.TaskRepository;

public class TaskRepositoryImpl implements TaskRepository  {

    @Override
    public List<Task> findAll() {
        String query = "SELECT * FROM tasks"; // Reemplaza "tasks" con el nombre de tu tabla en la base de datos
        try (Connection conexionBD = ConexionBD.conectar();
    PreparedStatement preparedStatement = conexionBD.prepareStatement(query)) {

            ResultSet resultSet = preparedStatement.executeQuery();

            //TODO: Transformar el ResultSet en una lista de objetos Task y devolverla
            //TODO: DEVOVLER LA LISTA
            
        } catch (Exception e) {
            // TODO: handle exception
        }
        return null;
    }

    @Override
    public Task devolverPorID(int id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'devolverPorID'");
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
    
}
