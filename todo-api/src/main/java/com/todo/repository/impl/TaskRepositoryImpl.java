package com.todo.repository.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.todo.database.ConexionBD;
import com.todo.model.Task;
import com.todo.repository.TaskRepository;

public class TaskRepositoryImpl implements TaskRepository  {

    @Override
    public List<Task> findAll() {
        //TODO: Transformar el ResultSet en una lista de objetos Task y devolverla
        //TODO: DEVOVLER LA LISTA
        List<Task> tasks = new ArrayList<>();
        String query = "SELECT * FROM task";

        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement = conexionBD.prepareStatement(query);
            ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                tasks.add(new Task(
                        resultSet.getInt("id"),
                        resultSet.getString("nombre"),
                        resultSet.getBoolean("completada"),
                        resultSet.getString("categoria"),
                        resultSet.getString("importancia")
                ));
            }
        } catch (SQLException | NullPointerException e) {
            // TODO: handle exception
            System.out.println("Error al obtener las tareas: " + e.getMessage());
        }
        return tasks;
    }

    @Override
    public Task devolverPorID(int id) {
        // TODO Auto-generated method stub
        String query = "SELECT id, nombre, completada, categoria, importancia FROM task WHERE id = ?";

        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement = conexionBD.prepareStatement(query)) {

            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapTask(resultSet);
                }
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println("Error al obtener la tarea " + id + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean createTask(Task task) {
        String query = "INSERT INTO task (nombre, completada, categoria, importancia) VALUES (?, ?, ?, ?)";

        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement =
                    conexionBD.prepareStatement(query)) {

            preparedStatement.setString(1, task.getTitulo());
            preparedStatement.setBoolean(2, task.isCompletada());
            preparedStatement.setString(3, task.getCategoria());
            preparedStatement.setString(4, task.getImportancia());

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected != 1) {
                return false;
            }

         
            return true;
        } catch (SQLException | NullPointerException e) {
            System.out.println("Error al crear la tarea: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Task updateTask(Task task) {
        // TODO Auto-generated method stub
        String query =
                "UPDATE task SET titulo = ?, completada = ?, categoria = ?, importancia = ? WHERE id = ?";

        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement = conexionBD.prepareStatement(query)) {

            preparedStatement.setString(1, task.getTitulo());
            preparedStatement.setBoolean(2, task.isCompletada());
            preparedStatement.setString(3, task.getCategoria());
            preparedStatement.setString(4, task.getImportancia());
            preparedStatement.setInt(5, task.getId());

            if (preparedStatement.executeUpdate() == 1) {
                return task;
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println("Error al actualizar la tarea " + task.getId() + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public Task deleteTask(int id) {
        // TODO Auto-generated method stub
        Task task = devolverPorID(id);
        if (task == null) {
            return null;
        }

        String query = "DELETE FROM task WHERE id = ?";
        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement = conexionBD.prepareStatement(query)) {

            preparedStatement.setInt(1, id);
            if (preparedStatement.executeUpdate() == 1) {
                return task;
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println("Error al eliminar la tarea " + id + ": " + e.getMessage());
        }
        return null;
    }

    private Task mapTask(ResultSet resultSet) throws SQLException {
        return new Task(
                resultSet.getInt("id"),
                resultSet.getString("nombre"),
                resultSet.getBoolean("completada"),
                resultSet.getString("categoria"),
                resultSet.getString("importancia")
        );
    }

    public List<Task> ordenarPorImportancia(String importancia) {
        String sql = "SELECT * FROM task WHERE importancia = ?1 ";
        List<Task> tasks = new ArrayList<>();
        try (Connection conexionBD = ConexionBD.conectar();
            PreparedStatement preparedStatement = conexionBD.prepareStatement(sql)) {

            preparedStatement.setString(1, importancia);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                tasks.add(mapTask(resultSet));
            }
        } catch (SQLException | NullPointerException e) {
            System.out.println("Error al ordenar tareas por importancia " + importancia + ": " + e.getMessage());
        }
        return tasks;
   
    }
    
}
