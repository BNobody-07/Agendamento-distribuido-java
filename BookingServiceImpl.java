import java.io.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BookingServiceImpl extends UnicastRemoteObject implements BookingService {
    private static final long serialVersionUID = 1L;

    private ChordNode chordNode;
    private Map<String, String> bookings; // slot -> userId
    final private List<String> auditLog;
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String AUDIT_FILE = "audit.txt";

    protected BookingServiceImpl(ChordNode node) throws RemoteException {
        super();
        this.chordNode = node;
        this.bookings = new ConcurrentHashMap<>();
        this.auditLog = Collections.synchronizedList(new ArrayList<>());
        loadPersistence();
    }

    @Override
    public List<String> listSlots(String date) throws RemoteException {
        List<String> availableSlots = new ArrayList<>();
        for (int hour = 8; hour <= 20; hour++) {
            String time = String.format("%02d:00", hour);
            String slotKey = "slot:" + date + ":" + time;
            if (!bookings.containsKey(slotKey)) {
                availableSlots.add(time);
            }
        }
        logAudit("LIST_SLOTS", "system", date);
        return availableSlots;
    }

    @Override
    public synchronized boolean book(String date, String time, String userId) throws RemoteException {
        String slotKey = "slot:" + date + ":" + time;

        // Check if slot is available
        if (bookings.containsKey(slotKey)) {
            logAudit("BOOK_FAILED", userId, slotKey + " - already booked");
            return false;
        }

        // Book the slot
        bookings.put(slotKey, userId);
        saveBookings();
        logAudit("BOOK_SUCCESS", userId, slotKey);
        return true;
    }

    @Override
    public synchronized boolean cancel(String date, String time, String userId) throws RemoteException {
        String slotKey = "slot:" + date + ":" + time;

        // Check if booking exists and belongs to user
        if (!bookings.containsKey(slotKey) || !bookings.get(slotKey).equals(userId)) {
            logAudit("CANCEL_FAILED", userId, slotKey + " - not found or not owned");
            return false;
        }

        // Cancel the booking
        bookings.remove(slotKey);
        saveBookings();
        logAudit("CANCEL_SUCCESS", userId, slotKey);
        return true;
    }

    @Override
    public List<String> listUserBookings(String userId) throws RemoteException {
        List<String> userBookings = new ArrayList<>();
        for (Map.Entry<String, String> entry : bookings.entrySet()) {
            if (entry.getValue().equals(userId)) {
                String slotKey = entry.getKey();
                String[] parts = slotKey.split(":");
                if (parts.length >= 3) {
                    userBookings.add(parts[1] + " " + parts[2]);
                }
            }
        }
        logAudit("LIST_USER_BOOKINGS", userId, "count: " + userBookings.size());
        return userBookings;
    }

    @Override
    public List<String> getAuditLog() throws RemoteException {
        return new ArrayList<>(auditLog);
    }

    @Override
    public synchronized void clearAllData() throws RemoteException {
        // Clear bookings map
        bookings.clear();

        // Clear audit log list
        auditLog.clear();

        // Clear bookings file
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            // Writing nothing to clear the file
        } catch (IOException e) {
            System.err.println("Error clearing bookings file: " + e.getMessage());
        }

        // Clear audit file
        try (PrintWriter writer = new PrintWriter(new FileWriter(AUDIT_FILE))) {
            // Writing nothing to clear the file
        } catch (IOException e) {
            System.err.println("Error clearing audit file: " + e.getMessage());
        }

        logAudit("CLEAR_ALL_DATA", "system", "All data cleared");
    }

    private void logAudit(String action, String userId, String details) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String logEntry = timestamp + " | " + action + " | " + userId + " | " + details;
        auditLog.add(logEntry);
        saveAuditLog();
    }

    private void saveBookings() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Map.Entry<String, String> entry : bookings.entrySet()) {
                writer.println(entry.getKey() + "=" + entry.getValue());
            }
        } catch (IOException e) {
            System.err.println("Error saving bookings: " + e.getMessage());
        }
    }

    private void saveAuditLog() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
            if (!auditLog.isEmpty()) {
                writer.println(auditLog.get(auditLog.size() - 1));
            }
        } catch (IOException e) {
            System.err.println("Error saving audit log: " + e.getMessage());
        }
    }

    private void loadPersistence() {
        // Load bookings
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    bookings.put(parts[0], parts[1]);
                }
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, that's fine
        } catch (IOException e) {
            System.err.println("Error loading bookings: " + e.getMessage());
        }

        // Load audit log
        try (BufferedReader reader = new BufferedReader(new FileReader(AUDIT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                auditLog.add(line);
            }
        } catch (FileNotFoundException e) {
            // File doesn't exist yet, that's fine
        } catch (IOException e) {
            System.err.println("Error loading audit log: " + e.getMessage());
        }
    }
}
