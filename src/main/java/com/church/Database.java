package com.church;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Database {

    private static final String DB_NAME = "churches_db";

    private static final String FULL_URL =
            "jdbc:mysql://localhost:3306/" + DB_NAME;

    private static final String USER = "root";
    private static final String PASS = "Rosemie79!";

    static {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306",
                    USER,
                    PASS
            );

            Statement stmt = conn.createStatement();

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);

            stmt.close();
            conn.close();

        } catch (Exception e) {
            System.out.println("DB creation failed");
            e.printStackTrace();
        }
    }

    public static Connection connect() throws Exception {
        return DriverManager.getConnection(FULL_URL, USER, PASS);
    }
}