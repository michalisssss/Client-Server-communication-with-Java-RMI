import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

// Remote Interface for Reservation System - Declares all remote methods that can be called by clients
public interface THInterface extends Remote {

    // Returns a list of available seats by type
    Map<String, Integer> listSeats() throws RemoteException;

    // Books a specified number of seats of a given type for a customer
    String bookSeats(String type, int number, String name) throws RemoteException;

    // Lists all guests and their bookings
    Map<String, Map<String, Integer>> listGuests() throws RemoteException;

    // Cancels a specified number of seats booked by a customer
    String cancelSeats(String type, int number, String name) throws RemoteException;

    // Registers a client to be notified if seats of a specific type become available
    void registerForNotification(String type, THClientInterface client) throws RemoteException;
}
