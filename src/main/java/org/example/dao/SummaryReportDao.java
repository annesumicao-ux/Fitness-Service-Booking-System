package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SummaryReportDao {

    public void displaySummaryReport() throws SQLException {

        String sql = """
            SELECT
                (SELECT COUNT(*) FROM Customers) AS total_customers,
                (SELECT COUNT(*) FROM Fitness_Services) AS total_services,
                (SELECT COUNT(*) FROM Bookings) AS total_bookings,
                (SELECT COUNT(*) FROM Bookings
                    WHERE booking_status = 'PENDING') AS pending_bookings,
                (SELECT COUNT(*) FROM Bookings
                    WHERE booking_status = 'APPROVED') AS approved_bookings,
                (SELECT COUNT(*) FROM Bookings
                    WHERE booking_status = 'COMPLETED') AS completed_bookings,
                (SELECT COUNT(*) FROM Bookings
                    WHERE booking_status = 'CANCELLED') AS cancelled_bookings
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {

                System.out.println("\n==================================");
                System.out.println("       SYSTEM SUMMARY REPORT");
                System.out.println("==================================");

                System.out.println("Total Customers: "
                        + result.getInt("total_customers"));

                System.out.println("Total Fitness Services: "
                        + result.getInt("total_services"));

                System.out.println("Total Bookings: "
                        + result.getInt("total_bookings"));

                System.out.println("\n--- BOOKING STATUS SUMMARY ---");

                System.out.println("Pending Bookings: "
                        + result.getInt("pending_bookings"));

                System.out.println("Approved Bookings: "
                        + result.getInt("approved_bookings"));

                System.out.println("Completed Bookings: "
                        + result.getInt("completed_bookings"));

                System.out.println("Cancelled Bookings: "
                        + result.getInt("cancelled_bookings"));

                System.out.println("==================================");
            }
        }
    }
}

