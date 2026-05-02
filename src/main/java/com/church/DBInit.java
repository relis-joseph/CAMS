package com.church;

import java.sql.Connection;
import java.sql.Statement;
public class DBInit {

    private static boolean initialized = false;

    public static void init() {

        if (initialized) return;   // 🔥 blocks duplicates
        initialized = true;

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS members (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255),
                    email VARCHAR(255),
                    monthly_target DOUBLE
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS events (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255),
                    date VARCHAR(50)
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS notes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    title VARCHAR(255),
                    content TEXT
                )
            """);

            stmt.execute("""
    CREATE TABLE IF NOT EXISTS contributions (
        id INT AUTO_INCREMENT PRIMARY KEY,
        member_id INT,
        amount DOUBLE,
        date VARCHAR(50),
        type VARCHAR(50)
    )
""");
            stmt.execute("DROP TABLE IF EXISTS member_attendance");
            stmt.execute("""
CREATE TABLE member_attendance (
    member_id INT NOT NULL,
    attendance_key VARCHAR(50) NOT NULL,
    PRIMARY KEY (member_id, attendance_key)
);
""");

            System.out.println("member_attendance recreated");
            stmt.execute("""
    CREATE TABLE IF NOT EXISTS users (
        id INT AUTO_INCREMENT PRIMARY KEY,
        username VARCHAR(50) UNIQUE NOT NULL,
        password VARCHAR(255) NOT NULL,
        role VARCHAR(20) DEFAULT 'user'
    )
""");

            stmt.execute("""
    INSERT IGNORE INTO users (username, password, role)
    VALUES ('admin', '1234', 'admin')
""");
            System.out.println("DB Initialized ✔");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}