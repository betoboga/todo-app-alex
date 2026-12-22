package com.todo.database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionBD {

	private static final String NOMBRE_BD = "localhost:3306/to-do-app" ;
	private static final String URL = "jdbc:mysql://" + NOMBRE_BD;
	private static final String USER = "root";
	private static final String PASSWORD = "";

	/**Este metodo en caso de error devuelve null :) */
	public static Connection conectar(){
		try{
			return DriverManager.getConnection(URL, USER, PASSWORD);

		}catch(SQLException e){
			System.out.println("No se ha podido conectar con la base de datos");
			System.out.println(e.getMessage());
		}
		return null;
	}
}
