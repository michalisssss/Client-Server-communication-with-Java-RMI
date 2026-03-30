import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;
import java.util.*;

// Server Implementation - Implements the remote methods defined in THInterface
public class THImpl extends UnicastRemoteObject implements THInterface {
    // Available seats per type
	private Map<String, Integer> seats;  
	
	// Prices per seat type
    private Map<String, Integer> prices; 
	
	// Customer bookings
    private Map<String, Map<String, Integer>> bookings; 
	
	// Notification list for each seat type
    private Map<String, List<THClientInterface>> notificationLists; 

    // Constructor
    public THImpl() throws RemoteException {
        super();
        seats = new HashMap<>();
        prices = new HashMap<>();
        bookings = new HashMap<>();
        notificationLists = new HashMap<>();

        // Initializing available seats
        seats.put("ΠΑ", 100);
        seats.put("ΠΒ", 200);
        seats.put("ΠΓ", 300);
        seats.put("ΚΕ", 250);
        seats.put("ΠΘ", 50);

        // Initializing prices
        prices.put("ΠΑ", 50);
        prices.put("ΠΒ", 40);
        prices.put("ΠΓ", 30);
        prices.put("ΚΕ", 35);
        prices.put("ΠΘ", 25);

        // Initializing empty notification lists
        for (String type : seats.keySet()) {
            notificationLists.put(type, new ArrayList<>());
        }
    }

    @Override
    public synchronized Map<String, Integer> listSeats() throws RemoteException {
        // Returning a copy of available seats
        return new HashMap<>(seats);
    }

    @Override
    public synchronized String bookSeats(String type, int number, String name) throws RemoteException { 
		// Booking requested seats if available
        if (!seats.containsKey(type)) {
            return "Invalid seat type!";
        }
		int available = seats.get(type);
        if (available == 0) {
            return "No available seats of type " + type + ".";
        }
        if (available < number) {
            return "The number of available seats are " + available + ".";
        }

        // Updating seats and customer bookings
        seats.put(type, available - number);
        Map<String, Integer> userBookings = bookings.getOrDefault(name, new HashMap<>());
        userBookings.put(type, userBookings.getOrDefault(type, 0) + number);
        bookings.put(name, userBookings);

		// Returning confirmation message
        int totalCost = number * prices.get(type);
        return "Booking successful: " + number + " seats of type " + type + ". Total cost: " + totalCost + " euros.";
    }

    @Override
    public synchronized Map<String, Map<String, Integer>> listGuests() throws RemoteException {      
		// Returning a copy of all bookings
        return new HashMap<>(bookings);
    }

    @Override
    public synchronized String cancelSeats(String type, int number, String name) throws RemoteException {
        // Cancelling reserved seats
        if (!bookings.containsKey(name)) {
            return "There are no reservations under this name.";
        }

        Map<String, Integer> userBookings = bookings.get(name);
        int bookedSeats = userBookings.getOrDefault(type, 0);
        if (bookedSeats < number) {
            return "There are not enough seats booked to cancel.";
        }

        // Updating bookings
        userBookings.put(type, bookedSeats - number);
        if (userBookings.get(type) == 0) {
            userBookings.remove(type);
        }
        if (userBookings.isEmpty()) {
            bookings.remove(name);
        } else {
            bookings.put(name, userBookings);
        }

        // Updating available seats
        seats.put(type, seats.getOrDefault(type, 0) + number);

        // Notifying registered clients
        notifyClients(type);

        return "Successfully canceled " + number + " seats of type " + type + ".";
    }

    @Override
    public synchronized void registerForNotification(String type, THClientInterface client) throws RemoteException {
        // Adding client to notification list
        List<THClientInterface> clients = notificationLists.get(type);
        if (clients != null) {
            clients.add(client);
        }
    }

    private void notifyClients(String type) {
        // Notifying registered clients about availability
        List<THClientInterface> clients = notificationLists.get(type);
        if (clients != null) {
            Iterator<THClientInterface> iterator = clients.iterator();
            while (iterator.hasNext()) {
                THClientInterface client = iterator.next();
                try {
                    client.notifyAvailability(type);
                    iterator.remove(); // Removing client from list after successful notification
                } catch (Exception e) {
                    iterator.remove(); // Removing client from list if he is unreachable
                }
            }
        }
    }
}
