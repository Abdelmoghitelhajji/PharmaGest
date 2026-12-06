package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/pharmacie_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    private static Connection connection = null;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion à la base de données MySQL réussie !");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur : Pilote JDBC MySQL introuvable ! " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à MySQL : " + e.getMessage());
        }
        return connection;
    }
}