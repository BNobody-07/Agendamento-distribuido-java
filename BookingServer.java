import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class BookingServer {
    public static void main(String[] args) {
        try {
            // Create and start RMI registry on port 1099
            LocateRegistry.createRegistry(1099);
            System.out.println("RMI Registry started on port 1099");

            // Create Chord node
            ChordNode chordNode = new ChordNode(1, "localhost", 1099);
            System.out.println("Chord node created: " + chordNode);

            // Create booking service implementation
            BookingServiceImpl bookingService = new BookingServiceImpl(chordNode);
            System.out.println("Booking service created");

            // Bind the service to the registry
            Naming.rebind("rmi://localhost:1099/BookingService", bookingService);
            System.out.println("Booking service bound to RMI registry");

            System.out.println("Server is ready to accept client connections...");
            System.out.println("Press Ctrl+C to stop the server");

            // Keep the server running
            while (true) {
                Thread.sleep(1000);
            }

        } catch (Exception e) {
            System.err.println("Server exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
