
package org.example.ui;

import org.example.dao.BookingDao;
import org.example.dao.FitnessServiceDao;
import org.example.dao.ActivityLogDao;
import org.example.model.Booking;
import org.example.model.FitnessService;
import org.example.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class StaffMenu {

    private final BookingDao bookingDao;
    private final FitnessServiceDao fitnessServiceDao;
    private final Scanner scanner;
    private final User currentUser;

    public StaffMenu(
            BookingDao bookingDao,
            FitnessServiceDao fitnessServiceDao,
            ActivityLogDao activityLogDao,
            Scanner scanner,
            User currentUser
    ) {
        this.bookingDao = bookingDao;
        this.fitnessServiceDao = fitnessServiceDao;
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("             STAFF MENU");
            System.out.println("==================================");
            System.out.println("1. View All Bookings");
            System.out.println("2. Update Booking Status");
            System.out.println("3. View Fitness Services");
            System.out.println("0. Logout");
            System.out.println("==================================");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {

                    case "1" -> viewBookings();

                    case "2" -> updateBookingStatus();

                    case "3" -> viewFitnessServices();

                    case "0" -> {
                        running = false;
                        System.out.println("Logged out successfully.");
                    }

                    default -> System.out.println("Invalid choice.");
                }

            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    // View all bookings
    private void viewBookings() throws SQLException {

        System.out.println("\n--- ALL BOOKINGS ---");

        List<Booking> bookings = bookingDao.getAllBookings();

        if (bookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        for (Booking booking : bookings) {

            System.out.println("----------------------------------");
            System.out.println("Booking ID: " + booking.bookingId());
            System.out.println("Customer ID: " + booking.customerId());
            System.out.println("Service ID: " + booking.serviceId());
            System.out.println("User ID: " + booking.userId());
            System.out.println("Date: " + booking.bookingDate());
            System.out.println("Time: " + booking.bookingTime());
            System.out.println("Status: " + booking.bookingStatus());
        }
    }

    // Update booking status
    private void updateBookingStatus() throws SQLException {

        System.out.println("\n--- UPDATE BOOKING STATUS ---");

        List<Booking> bookings = bookingDao.getAllBookings();

        if (bookings.isEmpty()) {
            System.out.println("No bookings available to update.");
            return;
        }

        for (Booking booking : bookings) {
            System.out.println(
                    "Booking ID: " + booking.bookingId()
                            + " | Status: " + booking.bookingStatus()
            );
        }

        System.out.print("\nEnter Booking ID: ");
        int bookingId = readInt();

        if (bookingId <= 0) {
            System.out.println("Invalid Booking ID.");
            return;
        }

        boolean bookingExists = bookings.stream()
                .anyMatch(booking -> booking.bookingId() == bookingId);

        if (!bookingExists) {
            System.out.println("Booking ID not found.");
            return;
        }

        System.out.println("\n1. PENDING");
        System.out.println("2. CONFIRMED");
        System.out.println("3. COMPLETED");
        System.out.println("4. CANCELLED");
        System.out.print("Choose new status: ");

        String choice = scanner.nextLine().trim();

        String status = switch (choice) {
            case "1" -> "PENDING";
            case "2" -> "CONFIRMED";
            case "3" -> "COMPLETED";
            case "4" -> "CANCELLED";
            default -> null;
        };

        if (status == null) {
            System.out.println("Invalid status.");
            return;
        }

        boolean updated = bookingDao.updateBookingStatus(
                bookingId,
                status,
                currentUser.id()
        );

        if (updated) {
            System.out.println("Booking status updated successfully!");
        } else {
            System.out.println("Booking update failed.");
        }
    }

    // View fitness services
    private void viewFitnessServices() throws SQLException {

        System.out.println("\n--- FITNESS SERVICES ---");

        List<FitnessService> services =
                fitnessServiceDao.getAllServices();

        if (services.isEmpty()) {
            System.out.println("No fitness services available.");
            return;
        }

        for (FitnessService service : services) {

            System.out.println("----------------------------------");
            System.out.println("Service ID: " + service.serviceId());
            System.out.println("Name: " + service.serviceName());
            System.out.println("Description: " + service.description());
            System.out.println("Price: " + service.price());
        }
    }

    // Read integer safely
    private int readInt() {

        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }
}
