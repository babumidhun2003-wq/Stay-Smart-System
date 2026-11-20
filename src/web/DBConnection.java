package web;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/stay_smart";

    private static final String USER =
            "root";

    private static final String PASSWORD =
            "Midhun@2025";

    public static Connection getConnection() {

        Connection connection = null;

        try {

            Class.forName(
                "com.mysql.cj.jdbc.Driver"
            );

            connection =
                DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
                );

            System.out.println(
                "MySQL Connected Successfully!"
            );

        } catch (ClassNotFoundException e) {

            System.out.println(
                "MySQL JDBC Driver not found!"
            );

            e.printStackTrace();

        } catch (SQLException e) {

            System.out.println(
                "MySQL Connection Failed!"
            );

            e.printStackTrace();

        }

        return connection;
    }
}