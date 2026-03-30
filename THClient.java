import java.rmi.Naming;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.Scanner;

public class THClient extends UnicastRemoteObject implements THClientInterface {

    // Constructor - exports the client object for remote access
    protected THClient() throws Exception {
        super();
    }

    // Method called by the server that notifies the client about available seats
    @Override
    public void notifyAvailability(String seatType) {
        System.out.println("Notification: Seats of type " + seatType + " are now available!");
    }

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java THClient <action> <hostname> [<type>] [<number>] [<name>]");
            return;
        }

        try {
            String action = args[0];
            String host = args[1];

            // Creating a server proxy object 
            THInterface server = (THInterface) Naming.lookup("//" + host + "/THService");

            // Creating a local client object for receiving notifications
            THClient client = new THClient();

            switch (action) {
                case "list":
                    // Listing available seats
                    server.listSeats().forEach((type, count) -> 
                        System.out.println(count + " seats of type " + type));
                    break;

                case "guests":
                    // Listing all guests and their bookings
                    server.listGuests().forEach((guest, bookings) -> {
                        System.out.println("Customer: " + guest);
                        bookings.forEach((type, number) -> 
                            System.out.println("  " + number + " seats of type " + type));
                    });
                    break;

                case "book":
                    if (args.length < 5) {
                        System.out.println("Usage: java THClient book <hostname> <type> <number> <name>");
                        return;
                    }
                    String type = args[2];
                    int number = Integer.parseInt(args[3]);
                    String name = args[4];

                    // Booking seats
                    String response = server.bookSeats(type, number, name);
                    System.out.println(response);

                    // If booking failed, offer notification registration
                    if (response.contains("The number of available seats are") || response.contains("No available seats")) {
                        Scanner sc = new Scanner(System.in);
                        System.out.println("Would you like to register for notifications for this seat type? (yes/no)");
                        if (sc.nextLine().equalsIgnoreCase("yes")) {
                            server.registerForNotification(type, client);
                            System.out.println("Registered for notifications!");
                        }
                    }
                    break;

                case "cancel":
                    if (args.length < 5) {
                        System.out.println("Usage: java THClient cancel <hostname> <type> <number> <name>");
                        return;
                    }
                    String cancelType = args[2];
                    int cancelNumber = Integer.parseInt(args[3]);
                    String cancelName = args[4];

                    // Cancelling seats
                    String cancelResponse = server.cancelSeats(cancelType, cancelNumber, cancelName);
                    System.out.println(cancelResponse);
                    break;

                default:
                    System.out.println("Unknown command.");
            }
        } catch (Exception e) {
            System.err.println("THClient exception: " + e);
            e.printStackTrace();
        }
    }
}
