
package org.example.ui;

import org.example.dao.CustomerDao;
import org.example.dao.BookingDao;
import org.example.dao.FitnessServiceDao;
import org.example.dao.ActivityLogDao;
import org.example.model.Customer;
import org.example.model.FitnessService;
import org.example.model.Booking;
import org.example.model.User;
import org.example.util.InputHelper;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ReceptionistMenu {

    private final CustomerDao customerDao;
    private final BookingDao bookingDao;
    private final FitnessServiceDao fitnessServiceDao;
    private final ActivityLogDao activityLogDao;
    private final Scanner scanner;
    private final User currentUser;

    public ReceptionistMenu(
            CustomerDao customerDao,
            BookingDao bookingDao,
            FitnessServiceDao fitnessServiceDao,
            ActivityLogDao activityLogDao,
            Scanner scanner,
            User currentUser
    ) {
        this.customerDao = customerDao;
        this.bookingDao = bookingDao;
        this.fitnessServiceDao = fitnessServiceDao;
        this.activityLogDao = activityLogDao;
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void start() {

        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("       RECEPTIONIST MENU");
            System.out.println("================================");
            System.out.println("1. Add Customer");
            System.out.println("2. View All Customers");
            System.out.println("3. Search Customer");
            System.out.println("4. Update Customer");
            System.out.println("5. Delete Customer");
            System.out.println("6. View Fitness Services");
            System.out.println("7. Create Booking");
            System.out.println("8. View All Bookings");
            System.out.println("9. Update Booking Status");
            System.out.println("0. Logout");
            System.out.println("================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {
                case 1 -> addCustomer();
                case 2 -> viewCustomers();
                case 3 -> searchCustomer();
                case 4 -> updateCustomer();
                case 5 -> deleteCustomer();
                case 6 -> viewServices();
                case 7 -> createBooking();
                case 8 -> viewBookings();
                case 9 -> updateBookingStatus();

                case 0 -> {
                    System.out.println("Logging out...");
                    running = false;
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Add customer
    private void addCustomer() {

        try {
            System.out.println("\n--- ADD CUSTOMER ---");

            String name = InputHelper.readString(
                    scanner, "Customer Name: "
            );

            String contact = InputHelper.readString(
                    scanner, "Contact Number: "
            );

            String email = InputHelper.readString(
                    scanner, "Email: "
            );

            int id = customerDao.addCustomer(name, contact, email);

            System.out.println("Customer added successfully!");
            System.out.println("Customer ID: " + id);

            logActivity(
                    "CUSTOMER_ADDED",
                    "Added customer: " + name
            );

        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        }
    }

    private void viewCustomers() {

        try {
            List<Customer> customers = customerDao.getAllCustomers();

            System.out.println("\n--- CUSTOMER LIST ---");

            if (customers.isEmpty()) {
                System.out.println("No customers found.");
                return;
            }

            for (Customer customer : customers) {
                System.out.println(
                        "ID: " + customer.customerId()
                                + " | Name: " + customer.customerName()
                                + " | Contact: " + customer.contactNumber()
                                + " | Email: " + customer.email()
                );
            }

        } catch (SQLException e) {
            System.out.println("Error viewing customers: " + e.getMessage());
        }
    }

    private void searchCustomer() {

        try {
            int id = readInt("Enter Customer ID: ");

            Customer customer = customerDao.getCustomerById(id);

            if (customer == null) {
                System.out.println("Customer not found.");
            } else {
                System.out.println("\n--- CUSTOMER DETAILS ---");
                System.out.println("ID: " + customer.customerId());
                System.out.println("Name: " + customer.customerName());
                System.out.println("Contact: " + customer.contactNumber());
                System.out.println("Email: " + customer.email());
            }

        } catch (SQLException e) {
            System.out.println("Error searching customer: " + e.getMessage());
        }
    }

    private void updateCustomer() {

        try {
            int id = readInt("Enter Customer ID: ");

            Customer existing = customerDao.getCustomerById(id);

            if (existing == null) {
                System.out.println("Customer not found.");
                return;
            }

            System.out.println("\n--- UPDATE CUSTOMER ---");

            String name = InputHelper.readString(
                    scanner, "New Customer Name: "
            );

            String contact = InputHelper.readString(
                    scanner, "New Contact Number: "
            );

            String email = InputHelper.readString(
                    scanner, "New Email: "
            );

            boolean updated = customerDao.updateCustomer(
                    id, name, contact, email
            );

            if (updated) {
                System.out.println("Customer updated successfully!");

                logActivity(
                        "CUSTOMER_UPDATED",
                        "Updated customer ID: " + id
                );

            } else {
                System.out.println("Customer update failed.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
        }
    }

    private void deleteCustomer() {

        try {
            int id = readInt("Enter Customer ID: ");

            Customer existing = customerDao.getCustomerById(id);

            if (existing == null) {
                System.out.println("Customer not found.");
                return;
            }

            System.out.println(
                    "Warning: Deleting this customer may also delete related bookings."
            );

            String confirm = InputHelper.readString(
                    scanner, "Are you sure you want to delete? (Y/N): "
            );

            if (!confirm.equalsIgnoreCase("Y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            boolean deleted = customerDao.deleteCustomer(id);

            if (deleted) {
                System.out.println("Customer deleted successfully!");

                logActivity(
                        "CUSTOMER_DELETED",
                        "Deleted customer ID: " + id
                );

            } else {
                System.out.println("Customer deletion failed.");
            }

        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
        }
    }

    private void viewServices() {

        try {
            List<FitnessService> services =
                    fitnessServiceDao.getAllServices();

            System.out.println("\n--- FITNESS SERVICES ---");

            if (services.isEmpty()) {
                System.out.println("No services available.");
                return;
            }

            for (FitnessService service : services) {
                System.out.println(
                        "ID: " + service.serviceId()
                                + " | Service: " + service.serviceName()
                                + " | Description: " + service.description()
                                + " | Price: " + service.price()
                );
            }

        } catch (SQLException e) {
            System.out.println("Error viewing services: " + e.getMessage());
        }
    }

    private void createBooking() {

        try {
            System.out.println("\n--- CREATE BOOKING ---");

            int customerId = readInt("Customer ID: ");

            Customer customer = customerDao.getCustomerById(customerId);

            if (customer == null) {
                System.out.println("Customer not found.");
                return;
            }

            int serviceId = readInt("Fitness Service ID: ");

            List<FitnessService> services =
                    fitnessServiceDao.getAllServices();

            boolean serviceExists = services.stream()
                    .anyMatch(service -> service.serviceId() == serviceId);

            if (!serviceExists) {
                System.out.println("Fitness service not found.");
                return;
            }

            String date = InputHelper.readString(
                    scanner, "Booking Date (YYYY-MM-DD): "
            );

            String time = InputHelper.readString(
                    scanner, "Booking Time (HH:MM): "
            );

            try {
                LocalDate.parse(date);
                LocalTime.parse(time);

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date or time. Use YYYY-MM-DD and HH:MM."
                );
                return;
            }

            int bookingId = bookingDao.createBooking(
                    customerId,
                    serviceId,
                    currentUser.id(),
                    date,
                    time
            );

            System.out.println("Booking created successfully!");
            System.out.println("Booking ID: " + bookingId);

        } catch (SQLException e) {
            System.out.println("Error creating booking: " + e.getMessage());
        }
    }

    // View bookings
    private void viewBookings() {

        try {
            List<Booking> bookings = bookingDao.getAllBookings();

            System.out.println("\n--- BOOKING LIST ---");

            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            for (Booking booking : bookings) {
                System.out.println(
                        "Booking ID: " + booking.bookingId()
                                + " | Customer ID: " + booking.customerId()
                                + " | Service ID: " + booking.serviceId()
                                + " | User ID: " + booking.userId()
                                + " | Date: " + booking.bookingDate()
                                + " | Time: " + booking.bookingTime()
                                + " | Status: " + booking.bookingStatus()
                );
            }

        } catch (SQLException e) {
            System.out.println("Error viewing bookings: " + e.getMessage());
        }
    }

    // Update booking status
    private void updateBookingStatus() {

        try {
            int bookingId = readInt("Enter Booking ID: ");

            String status = InputHelper.readString(
                    scanner,
                    "New Status (PENDING/CONFIRMED/CANCELLED/COMPLETED): "
            ).toUpperCase();

            if (!List.of(
                    "PENDING",
                    "CONFIRMED",
                    "CANCELLED",
                    "COMPLETED"
            ).contains(status)) {

                System.out.println("Invalid booking status.");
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
                System.out.println("Booking not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating booking: " + e.getMessage());
        }
    }

    // Record customer activity
    private void logActivity(String action, String description) {

        try {
            activityLogDao.logAction(
                    currentUser.id(),
                    action,
                    description
            );

        } catch (SQLException e) {
            System.out.println("Activity log error: " + e.getMessage());
        }
    }

    // Read integer using InputHelper
    private int readInt(String prompt) {
        return InputHelper.readInt(scanner, prompt);
    }
}
