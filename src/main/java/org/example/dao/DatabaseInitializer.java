
package org.example.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public void initialize() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            // Check and migrate old users table if necessary
            migrateUsersTable(connection);

            // Enable foreign key support
            statement.execute("PRAGMA foreign_keys = ON");

            // Create Activity Logs table
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS activity_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        action_type TEXT NOT NULL,
                        description TEXT NOT NULL,
                        timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                    """);

            System.out.println("Activity Logs table is ready.");

            // Create Customers table
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Customers (
                        customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_name TEXT NOT NULL,
                        contact_number TEXT NOT NULL,
                        email TEXT NOT NULL
                    )
                    """);

            System.out.println("Customers table is ready.");

            // Create Fitness Services table
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Fitness_Services (
                        service_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        service_name TEXT NOT NULL,
                        description TEXT,
                        price REAL NOT NULL
                    )
                    """);

            System.out.println("Fitness Services table is ready.");

            // Create Bookings table
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS Bookings (
                        booking_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        customer_id INTEGER NOT NULL,
                        service_id INTEGER NOT NULL,
                        user_id INTEGER NOT NULL,
                        booking_date TEXT NOT NULL,
                        booking_time TEXT NOT NULL,
                        booking_status TEXT NOT NULL DEFAULT 'PENDING',

                        FOREIGN KEY (customer_id)
                            REFERENCES Customers(customer_id)
                            ON DELETE CASCADE,

                        FOREIGN KEY (service_id)
                            REFERENCES Fitness_Services(service_id)
                            ON DELETE CASCADE,

                        FOREIGN KEY (user_id)
                            REFERENCES users(id)
                            ON DELETE CASCADE
                    )
                    """);

            System.out.println("Bookings table is ready.");
            System.out.println("Database is ready.");
        }
    }

    // Check and migrate legacy users table
    private void migrateUsersTable(Connection connection) throws SQLException {

        String tableSql = "";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT sql FROM sqlite_master WHERE type='table' AND name='users'")) {

            if (resultSet.next()) {
                tableSql = resultSet.getString("sql");
            }
        }

        // Migrate only if the old TEACHER/STUDENT roles exist
        if (tableSql != null
                && tableSql.contains("TEACHER")
                && tableSql.contains("STUDENT")) {

            try (Statement statement = connection.createStatement()) {

                statement.execute("PRAGMA foreign_keys = OFF");

                statement.execute("""
                        CREATE TABLE users_new (
                            id INTEGER PRIMARY KEY AUTOINCREMENT,
                            username TEXT NOT NULL UNIQUE,
                            password TEXT NOT NULL,
                            roles TEXT NOT NULL,
                            status TEXT NOT NULL DEFAULT 'PENDING'
                        )
                        """);

                statement.execute("""
                        INSERT INTO users_new (id, username, password, roles, status)
                        SELECT id, username, password, roles, status
                        FROM users
                        """);

                statement.execute("DROP TABLE users");

                statement.execute("ALTER TABLE users_new RENAME TO users");

                statement.execute("PRAGMA foreign_keys = ON");
            }

            System.out.println("Users table migration completed.");
        }
    }
}
