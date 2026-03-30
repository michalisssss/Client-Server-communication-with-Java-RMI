import java.rmi.Remote;
import java.rmi.RemoteException;

// Remote Interface implemented by Clients - Used by the Server to send notifications to Clients
public interface THClientInterface extends Remote {
    
    // Method to notify the client that seats have become available
    void notifyAvailability(String seatType) throws RemoteException;
}
