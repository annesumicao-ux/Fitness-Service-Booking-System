
package org.example.ui;

import org.example.dao.UserDao;
import org.example.dao.ActivityLogDao;
import org.example.dao.FitnessServiceDao;
import org.example.dao.SummaryReportDao;

import org.example.model.User;
import org.example.model.ActivityLog;
import org.example.model.FitnessService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final UserDao userDao;
    private final ActivityLogDao activityLogDao;
    private final FitnessServiceDao fitnessServiceDao;
    private final SummaryReportDao summaryReportDao;
    private final Scanner scanner;
    private final User currentAdmin;

    public AdminMenu(
            UserDao userDao,
            ActivityLogDao activityLogDao,
            Scanner scanner,
            User currentAdmin
    ) {
        this.userDao = userDao;
        this.activityLogDao = activityLogDao;
        this.fitnessServiceDao = new FitnessServiceDao();
        this.summaryReportDao = new SummaryReportDao();
        this.scanner = scanner;
        this.currentAdmin = currentAdmin;
    }

    // MAIN ADMIN MENU
    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("       ADMINISTRATOR MENU");
            System.out.println("==================================");
            System.out.println("1. View All System Users");
            System.out.println("2. View Pending Registrations");
            System.out.println("3. Approve User Account");
            System.out.println("4. Update User Role and Status");
            System.out.println("5. View System Audit Logs");
            System.out.println("6. Delete User Account");
            System.out.println("7. Manage Fitness Services");
            System.out.println("8. View Summary Report");
            System.out.println("0. Logout");

            int choice = readIntInput("Enter choice: ");

            switch (choice) {

                case 1 -> displayUsers(userDao.getAllUsers());

                case 2 -> displayUsers(userDao.getPendingUsers());

                case 3 -> approveAccount();

                case 4 -> updateUser();

                case 5 -> auditLogMenu();

                case 6 -> deleteUserAccount();

                case 7 -> fitnessServiceMenu();

                case 8 -> viewSummaryReport();

                case 0 -> {
                    running = false;
                    System.out.println("Administrator logged out.");
                }

                default ->
                        System.out.println("Invalid choice. Please enter 0 to 8.");
            }
        }
    }

    // DISPLAY USERS
    private void displayUsers(List<User> users) {

        System.out.println();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        printTable(users);
    }

    private void printTable(List<User> users) {

        String border =
                "---------------------------------------------------------------";

        System.out.println(border);

        System.out.printf(
                "%-5s %-20s %-20s %-12s%n",
                "ID", "USERNAME", "ROLE", "STATUS"
        );

        System.out.println(border);

        for (User user : users) {

            System.out.printf(
                    "%-5d %-20s %-20s %-12s%n",
                    user.id(),
                    shorten(user.username(), 20),
                    user.roles(),
                    user.status()
            );
        }

        System.out.println(border);
    }

    private String shorten(String value, int maxLength) {

        if (value == null) {
            return "";
        }

        if (value.length() > maxLength) {
            return value.substring(0, maxLength);
        }

        return value;
    }

    // APPROVE USER ACCOUNT
    private void approveAccount() {

        List<User> pendingUsers = userDao.getPendingUsers();

        if (pendingUsers.isEmpty()) {
            System.out.println("There are no pending registrations.");
            return;
        }

        System.out.println("\n--- PENDING REGISTRATIONS ---");
        printTable(pendingUsers);

        int userId = readIntInput(
                "Enter User ID to approve (0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Approval cancelled.");
            return;
        }

        if (userId < 0) {
            System.out.println("User ID must be positive.");
            return;
        }

        boolean exists = pendingUsers.stream()
                .anyMatch(user -> user.id() == userId);

        if (!exists) {
            System.out.println("User ID not found in pending registrations.");
            return;
        }

        if (userDao.approveUser(userId, currentAdmin.id())) {
            System.out.println(
                    "SUCCESS: User ID " + userId + " has been approved!"
            );
        } else {
            System.out.println("Approval failed. Please check the database.");
        }
    }

    // UPDATE USER ROLE AND STATUS
    private void updateUser() {

        List<User> users = userDao.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users available to update.");
            return;
        }

        System.out.println("\n--- UPDATE USER ROLE AND STATUS ---");
        printTable(users);

        int userId = readIntInput(
                "Enter User ID to update (0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Update cancelled.");
            return;
        }

        if (userId < 0) {
            System.out.println("User ID must be positive.");
            return;
        }

        if (userId == currentAdmin.id()) {
            System.out.println(
                    "WARNING: Modifying the currently active admin account is restricted."
            );
            return;
        }

        User targetUser = users.stream()
                .filter(user -> user.id() == userId)
                .findFirst()
                .orElse(null);

        if (targetUser == null) {
            System.out.println("User ID not found.");
            return;
        }

        System.out.println("Selected username: " + targetUser.username());
        System.out.println("Current role: " + targetUser.roles());
        System.out.println("Current status: " + targetUser.status());

        System.out.println("Enter 0 at any prompt to cancel.");

        String newRole = readValidRole();

        if (newRole == null) {
            System.out.println("Update cancelled.");
            return;
        }

        String newStatus = readValidStatus();

        if (newStatus == null) {
            System.out.println("Update cancelled.");
            return;
        }

        System.out.println("\nConfirm the following update:");
        System.out.println("User ID: " + userId);
        System.out.println("New role: " + newRole);
        System.out.println("New status: " + newStatus);

        System.out.print("Proceed? (Y/N or 0 to cancel): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Update cancelled.");
            return;
        }

        if (userDao.updateUserRoleAndStatus(
                userId,
                newRole,
                newStatus,
                currentAdmin.id()
        )) {
            System.out.println("User role and status updated successfully!");
        } else {
            System.out.println("Update failed. Please check the database.");
        }

        System.out.println("\n--- UPDATED USER LIST ---");
        displayUsers(userDao.getAllUsers());
    }

    // DELETE USER ACCOUNT
    private void deleteUserAccount() {

        List<User> users = userDao.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users available.");
            return;
        }

        System.out.println("\n--- DELETE USER ACCOUNT ---");
        printTable(users);

        int userId = readIntInput(
                "Enter User ID to delete (0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Deletion cancelled.");
            return;
        }

        if (userId < 0) {
            System.out.println("User ID must be positive.");
            return;
        }

        if (userId == currentAdmin.id()) {
            System.out.println(
                    "You cannot delete your currently logged-in account."
            );
            return;
        }

        User targetUser = users.stream()
                .filter(user -> user.id() == userId)
                .findFirst()
                .orElse(null);

        if (targetUser == null) {
            System.out.println("User ID not found.");
            return;
        }

        System.out.println("Selected username: " + targetUser.username());
        System.out.println("Selected role: " + targetUser.roles());

        System.out.print(
                "Are you sure you want to delete this user? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        if (userDao.deleteUser(userId, currentAdmin.id())) {

            System.out.println("User account deleted successfully!");

            System.out.println("\n--- UPDATED USER LIST ---");
            displayUsers(userDao.getAllUsers());

        } else {
            System.out.println("Unable to delete user account.");
        }
    }

    // FITNESS SERVICE MENU
    private void fitnessServiceMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("       MANAGE FITNESS SERVICES");
            System.out.println("==================================");
            System.out.println("1. Add Fitness Service");
            System.out.println("2. View All Fitness Services");
            System.out.println("3. Update Fitness Service");
            System.out.println("4. Delete Fitness Service");
            System.out.println("0. Back to Administrator Menu");

            int choice = readIntInput("Enter choice: ");

            switch (choice) {

                case 1 -> addFitnessService();

                case 2 -> viewFitnessServices();

                case 3 -> updateFitnessService();

                case 4 -> deleteFitnessService();

                case 0 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ADD FITNESS SERVICE
    private void addFitnessService() {

        try {

            System.out.println("\n--- ADD FITNESS SERVICE ---");

            System.out.print("Service Name: ");
            String name = scanner.nextLine().trim();

            if (name.isBlank()) {
                System.out.println("Service name is required.");
                return;
            }

            System.out.print("Description: ");
            String description = scanner.nextLine().trim();

            double price;

            try {
                System.out.print("Price: ");
                price = Double.parseDouble(scanner.nextLine().trim());

                if (!Double.isFinite(price) || price < 0) {
                    System.out.println("Enter a valid non-negative price.");
                    return;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid price.");
                return;
            }

            int id = fitnessServiceDao.addService(
                    name,
                    description,
                    price,
                    currentAdmin.id()
            );

            System.out.println(
                    "Fitness service added successfully. ID: " + id
            );

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Unable to add service: " + e.getMessage());
        }
    }

    // VIEW FITNESS SERVICES
    private void viewFitnessServices() {

        try {
            fitnessServiceDao.displayServices();

        } catch (SQLException e) {
            System.out.println(
                    "Unable to retrieve services: " + e.getMessage()
            );
        }
    }

    // UPDATE FITNESS SERVICE
    private void updateFitnessService() {

        try {

            List<FitnessService> services =
                    fitnessServiceDao.getAllServices();

            if (services.isEmpty()) {
                System.out.println("No fitness services available.");
                return;
            }

            viewFitnessServices();

            int serviceId = readIntInput(
                    "Enter Service ID to update (0 to cancel): "
            );

            if (serviceId == 0) {
                System.out.println("Update cancelled.");
                return;
            }

            if (serviceId < 0) {
                System.out.println("Service ID must be positive.");
                return;
            }

            boolean exists = services.stream()
                    .anyMatch(service -> service.serviceId() == serviceId);

            if (!exists) {
                System.out.println("Service ID not found.");
                return;
            }

            System.out.print("New Service Name: ");
            String name = scanner.nextLine().trim();

            if (name.isBlank()) {
                System.out.println("Service name is required.");
                return;
            }

            System.out.print("New Description: ");
            String description = scanner.nextLine().trim();

            double price;

            try {
                System.out.print("New Price: ");
                price = Double.parseDouble(scanner.nextLine().trim());

                if (!Double.isFinite(price) || price < 0) {
                    System.out.println("Enter a valid non-negative price.");
                    return;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid price.");
                return;
            }

            boolean updated = fitnessServiceDao.updateService(
                    serviceId,
                    name,
                    description,
                    price,
                    currentAdmin.id()
            );

            System.out.println(updated
                    ? "Fitness service updated successfully."
                    : "Service update failed.");

        } catch (SQLException | IllegalArgumentException e) {
            System.out.println("Unable to update service: " + e.getMessage());
        }
    }

    // DELETE FITNESS SERVICE
    private void deleteFitnessService() {

        try {

            List<FitnessService> services =
                    fitnessServiceDao.getAllServices();

            if (services.isEmpty()) {
                System.out.println("No fitness services available.");
                return;
            }

            viewFitnessServices();

            int serviceId = readIntInput(
                    "Enter Service ID to delete (0 to cancel): "
            );

            if (serviceId == 0) {
                System.out.println("Deletion cancelled.");
                return;
            }

            if (serviceId < 0) {
                System.out.println("Service ID must be positive.");
                return;
            }

            boolean exists = services.stream()
                    .anyMatch(service -> service.serviceId() == serviceId);

            if (!exists) {
                System.out.println("Service ID not found.");
                return;
            }

            System.out.print("Confirm deletion? (Y/N): ");
            String confirmation = scanner.nextLine().trim();

            if (!confirmation.equalsIgnoreCase("Y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            boolean deleted = fitnessServiceDao.deleteService(
                    serviceId,
                    currentAdmin.id()
            );

            System.out.println(deleted
                    ? "Fitness service deleted successfully."
                    : "Service deletion failed.");

        } catch (SQLException e) {
            System.out.println("Unable to delete service: " + e.getMessage());
        }
    }

    // SUMMARY REPORT
    private void viewSummaryReport() {

        try {

            summaryReportDao.displaySummaryReport();

        } catch (SQLException e) {

            System.out.println(
                    "Unable to generate summary report: " + e.getMessage()
            );
        }
    }

    // INTEGER INPUT
    private int readIntInput(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a whole number."
                );
            }
        }
    }

    // VALIDATE USER ROLE
    private String readValidRole() {

        while (true) {

            System.out.println("\nAvailable roles:");
            System.out.println("1. ADMINISTRATOR");
            System.out.println("2. RECEPTIONIST");
            System.out.println("3. STAFF");

            System.out.print("Enter new role (or 0 to cancel): ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            String role = switch (input) {
                case "1" -> "ADMINISTRATOR";
                case "2" -> "RECEPTIONIST";
                case "3" -> "STAFF";
                default -> null;
            };

            if (role != null) {
                return role;
            }

            System.out.println("Invalid role. Please enter 1, 2, or 3.");
        }
    }

    // VALIDATE USER STATUS
    private String readValidStatus() {

        while (true) {

            System.out.println("\nAvailable statuses:");
            System.out.println("1. APPROVED");
            System.out.println("2. PENDING");

            System.out.print("Enter new status (or 0 to cancel): ");

            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                return null;
            }

            String status = switch (input) {
                case "1" -> "APPROVED";
                case "2" -> "PENDING";
                default -> null;
            };

            if (status != null) {
                return status;
            }

            System.out.println("Invalid status. Please enter 1 or 2.");
        }
    }

    // AUDIT LOG MENU
    private void auditLogMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("       SYSTEM AUDIT LOGS");
            System.out.println("==================================");
            System.out.println("1. View All System Logs");
            System.out.println("2. Filter Logs by User ID");
            System.out.println("3. Clear Historical Logs");
            System.out.println("0. Back to Administrator Menu");

            int choice = readIntInput("Enter choice: ");

            switch (choice) {

                case 1 -> viewAllLogs();

                case 2 -> filterLogsByUserId();

                case 3 -> clearHistoricalLogs();

                case 0 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // VIEW ALL LOGS
    private void viewAllLogs() {

        try {

            List<ActivityLog> logs = activityLogDao.getAllLogs();

            displayLogs(logs);

        } catch (SQLException e) {
            System.out.println(
                    "Unable to retrieve activity logs: " + e.getMessage()
            );
        }
    }

    // FILTER LOGS BY USER ID
    private void filterLogsByUserId() {

        int userId = readIntInput(
                "Enter User ID to filter (0 to cancel): "
        );

        if (userId == 0) {
            System.out.println("Filtering cancelled.");
            return;
        }

        if (userId < 0) {
            System.out.println("User ID must be positive.");
            return;
        }

        try {

            List<ActivityLog> logs =
                    activityLogDao.getLogsByUserId(userId);

            System.out.println(
                    "\n--- ACTIVITY LOGS FOR USER ID " + userId + " ---"
            );

            displayLogs(logs);

        } catch (SQLException e) {
            System.out.println(
                    "Unable to filter activity logs: " + e.getMessage()
            );
        }
    }

    // DISPLAY LOGS
    private void displayLogs(List<ActivityLog> logs) {

        if (logs.isEmpty()) {
            System.out.println("No activity logs found.");
            return;
        }

        String border =
                "----------------------------------------------------------------------------------------------------------";

        System.out.println(border);

        System.out.printf(
                "%-5s | %-8s | %-18s | %-35s | %-20s%n",
                "ID",
                "USER ID",
                "ACTION TYPE",
                "DESCRIPTION",
                "TIMESTAMP"
        );

        System.out.println(border);

        for (ActivityLog log : logs) {

            System.out.printf(
                    "%-5d | %-8d | %-18s | %-35s | %-20s%n",
                    log.id(),
                    log.userId(),
                    shorten(log.actionType(), 18),
                    shorten(log.description(), 35),
                    shorten(log.timestamp(), 20)
            );
        }

        System.out.println(border);
    }

    // CLEAR HISTORICAL ACTIVITY LOGS
    private void clearHistoricalLogs() {

        System.out.print(
                "Are you sure you want to clear all historical logs? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Clear operation cancelled.");
            return;
        }

        try {

            int deletedRows = activityLogDao.clearAllLogs();

            System.out.println(
                    deletedRows + " historical log(s) cleared successfully."
            );

        } catch (SQLException e) {
            System.out.println(
                    "Unable to clear activity logs: " + e.getMessage()
            );
        }
    }
}
