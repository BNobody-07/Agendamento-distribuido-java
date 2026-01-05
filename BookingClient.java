import java.rmi.Naming;
import java.util.List;
import java.util.Scanner;

public class BookingClient {
    public static void main(String[] args) {
        try {
            // Connect to the booking service
            BookingService bookingService = (BookingService) Naming.lookup("rmi://localhost:1099/BookingService");

            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter your user ID: ");
            String userId = scanner.nextLine();

            while (true) {
                System.out.println("\n=== Booking System Menu ===");
                System.out.println("1. List available slots for today");
                System.out.println("2. Book a slot");
                System.out.println("3. Cancel a booking");
                System.out.println("4. List my bookings");
                System.out.println("5. View audit log");
                System.out.println("6. Exit");
                System.out.print("Choose an option: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        listSlots(bookingService);
                        break;
                    case 2:
                        bookSlot(bookingService, scanner, userId);
                        break;
                    case 3:
                        cancelBooking(bookingService, scanner, userId);
                        break;
                    case 4:
                        listUserBookings(bookingService, userId);
                        break;
                    case 5:
                        viewAuditLog(bookingService);
                        break;
                    case 6:
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }

        } catch (Exception e) {
            System.err.println("Client exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void listSlots(BookingService service) {
        try {
            String today = java.time.LocalDate.now().toString();
            List<String> slots = service.listSlots(today);
            System.out.println("Available slots for " + today + ":");
            if (slots.isEmpty()) {
                System.out.println("No slots available.");
            } else {
                for (String slot : slots) {
                    System.out.println("- " + slot);
                }
            }
        } catch (Exception e) {
            System.err.println("Error listing slots: " + e.getMessage());
        }
    }

    private static void bookSlot(BookingService service, Scanner scanner, String userId) {
        try {
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter time (HH:00): ");
            String time = scanner.nextLine();

            boolean success = service.book(date, time, userId);
            if (success) {
                System.out.println("Booking successful!");
            } else {
                System.out.println("Booking failed - slot may already be taken.");
            }
        } catch (Exception e) {
            System.err.println("Error booking slot: " + e.getMessage());
        }
    }

    private static void cancelBooking(BookingService service, Scanner scanner, String userId) {
        try {
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter time (HH:00): ");
            String time = scanner.nextLine();

            boolean success = service.cancel(date, time, userId);
            if (success) {
                System.out.println("Booking cancelled successfully!");
            } else {
                System.out.println("Cancellation failed - booking not found or not owned by you.");
            }
        } catch (Exception e) {
            System.err.println("Error cancelling booking: " + e.getMessage());
        }
    }

    private static void listUserBookings(BookingService service, String userId) {
        try {
            List<String> bookings = service.listUserBookings(userId);
            System.out.println("Your bookings:");
            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
            } else {
                for (String booking : bookings) {
                    System.out.println("- " + booking);
                }
            }
        } catch (Exception e) {
            System.err.println("Error listing bookings: " + e.getMessage());
        }
    }

    private static void viewAuditLog(BookingService service) {
        try {
            List<String> logs = service.getAuditLog();
            System.out.println("Audit Log:");
            for (String log : logs) {
                System.out.println(log);
            }
        } catch (Exception e) {
            System.err.println("Error retrieving audit log: " + e.getMessage());
        }
    }
}

