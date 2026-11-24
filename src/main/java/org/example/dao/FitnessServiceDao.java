
package org.example.dao;

import org.example.model.FitnessService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FitnessServiceDao {

    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    // 1. Add fitness service
    public int addService(
            String serviceName,
            String description,
            double price,
            int adminId
    ) throws SQLException {

        if (serviceName == null || serviceName.isBlank() || price < 0) {
            throw new IllegalArgumentException("Invalid service details.");
        }

        String sql = """
                INSERT INTO Fitness_Services
                (service_name, description, price)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, serviceName);
            statement.setString(2, description);
            statement.setDouble(3, price);
            statement.executeUpdate();

            int serviceId;

            try (PreparedStatement idStatement =
                         connection.prepareStatement("SELECT last_insert_rowid()");
                 ResultSet result = idStatement.executeQuery()) {

                result.next();
                serviceId = result.getInt(1);
            }

            activityLogDao.logAction(
                    adminId,
                    "SERVICE_ADDED",
                    "Administrator added fitness service: " + serviceName
            );

            return serviceId;
        }
    }

    // 2. View all fitness services
    public List<FitnessService> getAllServices() throws SQLException {

        List<FitnessService> services = new ArrayList<>();

        String sql = """
                SELECT * FROM Fitness_Services
                ORDER BY service_id DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                services.add(new FitnessService(
                        result.getInt("service_id"),
                        result.getString("service_name"),
                        result.getString("description"),
                        result.getDouble("price")
                ));
            }
        }

        return services;
    }

    // 3. Display fitness services in organized table format
    public void displayServices() throws SQLException {

        List<FitnessService> services = getAllServices();

        System.out.println();
        System.out.println("==========================================================================");
        System.out.println("                       FITNESS SERVICE BOOKING SYSTEM");
        System.out.println("                         AVAILABLE FITNESS SERVICES");
        System.out.println("==========================================================================");

        System.out.printf(
                "%-6s | %-22s | %-28s | %-10s%n",
                "ID", "SERVICE NAME", "DESCRIPTION", "PRICE"
        );

        System.out.println("--------------------------------------------------------------------------");

        if (services.isEmpty()) {
            System.out.println("                    No fitness services available.");
        } else {

            for (FitnessService service : services) {

                String name = service.serviceName() == null
                        ? ""
                        : service.serviceName();

                String description = service.description() == null
                        ? ""
                        : service.description();

                List<String> nameLines = wrapText(name, 22);
                List<String> descriptionLines = wrapText(description, 28);

                int totalLines = Math.max(
                        nameLines.size(),
                        descriptionLines.size()
                );

                for (int i = 0; i < totalLines; i++) {

                    String serviceName = i < nameLines.size()
                            ? nameLines.get(i)
                            : "";

                    String serviceDescription = i < descriptionLines.size()
                            ? descriptionLines.get(i)
                            : "";

                    if (i == 0) {
                        System.out.printf(
                                "%-6d | %-22s | %-28s | ₱%-9.2f%n",
                                service.serviceId(),
                                serviceName,
                                serviceDescription,
                                service.price()
                        );
                    } else {
                        System.out.printf(
                                "%-6s | %-22s | %-28s | %-10s%n",
                                "",
                                serviceName,
                                serviceDescription,
                                ""
                        );
                    }
                }

                System.out.println("--------------------------------------------------------------------------");
            }
        }

        System.out.println("Total Fitness Services: " + services.size());
        System.out.println("==========================================================================");
    }

    // Helper method for wrapping long text
    private List<String> wrapText(String text, int width) {

        List<String> lines = new ArrayList<>();

        if (text == null || text.isBlank()) {
            lines.add("");
            return lines;
        }

        String[] words = text.trim().split("\\s+");
        StringBuilder line = new StringBuilder();

        for (String word : words) {

            if (line.length() == 0) {
                line.append(word);
            } else if (line.length() + word.length() + 1 <= width) {
                line.append(" ").append(word);
            } else {
                lines.add(line.toString());
                line.setLength(0);
                line.append(word);
            }
        }

        if (line.length() > 0) {
            lines.add(line.toString());
        }

        return lines;
    }

    // 4. Update fitness service
    public boolean updateService(
            int serviceId,
            String serviceName,
            String description,
            double price,
            int adminId
    ) throws SQLException {

        if (serviceId <= 0 || serviceName == null
                || serviceName.isBlank() || price < 0) {
            throw new IllegalArgumentException("Invalid service details.");
        }

        String sql = """
                UPDATE Fitness_Services
                SET service_name = ?, description = ?, price = ?
                WHERE service_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, serviceName);
            statement.setString(2, description);
            statement.setDouble(3, price);
            statement.setInt(4, serviceId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                activityLogDao.logAction(
                        adminId,
                        "SERVICE_UPDATED",
                        "Administrator updated fitness service ID: " + serviceId
                );
                return true;
            }

            return false;
        }
    }

    // 5. Delete fitness service
    public boolean deleteService(
            int serviceId,
            int adminId
    ) throws SQLException {

        if (serviceId <= 0) {
            return false;
        }

        String sql = """
                DELETE FROM Fitness_Services
                WHERE service_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, serviceId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                activityLogDao.logAction(
                        adminId,
                        "SERVICE_DELETED",
                        "Administrator deleted fitness service ID: " + serviceId
                );
                return true;
            }

            return false;
        }
    }
}
