package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DB {
    private  static final String url = "jdbc:mysql://localhost:3306/stock_control";
    private static final String user = System.getenv("DB_USER");
    private static final String password = System.getenv("DB_PASSWORD");

    public static Connection getConexao() {
        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            return conn;
        }
        catch (SQLException e) {
            throw new RuntimeException("Erro ao conectar ao banco de dados.", e);
        }
    }

}
