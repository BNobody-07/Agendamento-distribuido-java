import java.rmi.Naming;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConcurrencyDemo {
    public static void main(String[] args) {
        try {
            // Connect to the booking service
            final BookingService bookingService = (BookingService) Naming.lookup("rmi://localhost:1099/BookingService");

            System.out.println("=== Concurrency Demo: Two clients trying to book the same slot ===");

            // Create thread pool for concurrent execution
            ExecutorService executor = Executors.newFixedThreadPool(2);

            // Submit two booking requests for the same slot
            executor.submit(() -> {
                try {
                    System.out.println("Client 1: Attempting to book slot 2024-12-25 10:00");
                    boolean success = bookingService.book("2024-12-25", "10:00", "user1");
                    System.out.println("Client 1: Booking result - " + (success ? "SUCCESS" : "FAILED"));
                } catch (Exception e) {
                    System.err.println("Client 1 error: " + e.getMessage());
                }
            });

            executor.submit(() -> {
                try {
                    // Small delay to ensure concurrent access
                    Thread.sleep(100);
                    System.out.println("Client 2: Attempting to book slot 2024-12-25 10:00");
                    boolean success = bookingService.book("2024-12-25", "10:00", "user2");
                    System.out.println("Client 2: Booking result - " + (success ? "SUCCESS" : "FAILED"));
                } catch (Exception e) {
                    System.err.println("Client 2 error: " + e.getMessage());
                }
            });

            // Wait for both tasks to complete
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);

            // Check final state
            System.out.println("\n=== Final State Check ===");
            var slots = bookingService.listSlots("2024-12-25");
            System.out.println("Available slots for 2024-12-25: " + slots);

            var bookings = bookingService.listUserBookings("user1");
            System.out.println("User1 bookings: " + bookings);

            bookings = bookingService.listUserBookings("user2");
            System.out.println("User2 bookings: " + bookings);

            // Show audit log
            System.out.println("\n=== Audit Log ===");
            var auditLog = bookingService.getAuditLog();
            for (String log : auditLog) {
                if (log.contains("2024-12-25") && log.contains("10:00")) {
                    System.out.println(log);
                }
            }

        } catch (Exception e) {
            System.err.println("Demo exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

