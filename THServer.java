import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.ExportException;


// Server Main class - Starts the RMI registry and binds the service
public class THServer {
    public static void main(String[] args) {
        try {
            // Start RMI Registry on default port 1099
			try {
				LocateRegistry.createRegistry(1099);
				System.out.println("Registry created on port 1099");
			} catch (ExportException e) {
				System.out.println("Registry already exists.");
			}

            // Create server instance and bind it
            THImpl server = new THImpl();
            Naming.rebind("THService", server);

            System.out.println("Server is ready.");
        } catch (Exception e) {
            System.err.println("Server exception: " + e.toString());
            e.printStackTrace();
        }
    }
}
