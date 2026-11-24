
package org.example.ui;

import org.example.dao.UserDao;
import org.example.dao.ActivityLogDao;
import org.example.dao.CustomerDao;
import org.example.dao.BookingDao;
import org.example.dao.FitnessServiceDao;

import org.example.model.User;

import java.util.Scanner;
import java.sql.SQLException;

public class Authentication {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;

    public Authentication(
            UserDao userDao,
            ActivityLogDao activityLogDao,
            Scanner scanner
    ) {
        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.scanner = scanner;
    }

    // Main authentication menu
    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println(" FITNESS SERVICE BOOKING SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Register Account");
            System.out.println("2. Login");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1" -> register();

                case "2" -> login();

                case "0" -> {
                    running = false;
                    System.out.println("Application closed.");
                }

                default ->
                        System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Register account
    private void register() {

        System.out.println("\n--- REGISTER ACCOUNT ---");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Fields cannot be empty.");
            return;
        }

        System.out.println("\nSelect role:");
        System.out.println("1. Administrator");
        System.out.println("2. Receptionist");
        System.out.println("3. Staff");
        System.out.print("Enter choice: ");

        String choice = scanner.nextLine().trim();

        String role = switch (choice) {
            case "1" -> "ADMINISTRATOR";
            case "2" -> "RECEPTIONIST";
            case "3" -> "STAFF";
            default -> null;
        };

        if (role == null) {
            System.out.println("Invalid role.");
            return;
        }

        if (userDao.register(username, password, role)) {

            System.out.println("Registration successful!");
            System.out.println("Role: " + role);
            System.out.println("Status: PENDING");

            User registeredUser = userDao.findByUsername(username);

            if (registeredUser != null) {
                recordActivity(
                        registeredUser.id(),
                        "REGISTER",
                        "New account registered: " + username
                                + " with role " + role
                );
            }

        } else {
            System.out.println(
                    "Registration failed. Username may already exist."
            );
        }
    }

    // Login account
    private void login() {

        System.out.println("\n--- LOGIN ---");

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        User user = userDao.login(username, password);

        if (user == null) {
            System.out.println(
                    "Login failed. Check your credentials and account status."
            );
            return;
        }

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + user.username() + "!");
        System.out.println("Role: " + user.roles());

        recordActivity(
                user.id(),
                "LOGIN",
                user.username() + " logged into the system."
        );

        // Open menu based on user role
        switch (user.roles().toUpperCase()) {

            case "ADMINISTRATOR" -> {

                AdminMenu adminMenu = new AdminMenu(
                        userDao,
                        activityLogDao,
                        scanner,
                        user
                );

                adminMenu.start();
            }

            case "RECEPTIONIST" -> {

                ReceptionistMenu receptionistMenu =
                        new ReceptionistMenu(
                                new CustomerDao(),
                                new BookingDao(activityLogDao),
                                new FitnessServiceDao(),
                                activityLogDao,
                                scanner,
                                user
                        );

                receptionistMenu.start();
            }

            case "STAFF" -> {

                StaffMenu staffMenu = new StaffMenu(
                        new BookingDao(activityLogDao),
                        new FitnessServiceDao(),
                        activityLogDao,
                        scanner,
                        user
                );

                staffMenu.start();
            }

            default -> System.out.println("Unknown role.");
        }

        recordActivity(
                user.id(),
                "LOGOUT",
                user.username() + " logged out of the system."
        );

        System.out.println("\nReturned to the main menu.");
    }

    // Record activity
    private void recordActivity(
            int userId,
            String actionType,
            String description
    ) {

        try {
            activityLogDao.logAction(
                    userId,
                    actionType,
                    description
            );

        } catch (SQLException e) {
            System.out.println(
                    "Activity logging failed: " + e.getMessage()
            );
        }
    }
}
