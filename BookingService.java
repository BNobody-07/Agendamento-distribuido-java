import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BookingService extends Remote {
    // List available slots for a specific date
    List<String> listSlots(String date) throws RemoteException;

    // Book a slot for a user
    boolean book(String date, String time, String userId) throws RemoteException;

    // Cancel a booking
    boolean cancel(String date, String time, String userId) throws RemoteException;

    // List bookings for a user
    List<String> listUserBookings(String userId) throws RemoteException;

    // Get audit log
    List<String> getAuditLog() throws RemoteException;

    // Clear all data
    void clearAllData() throws RemoteException;
}
