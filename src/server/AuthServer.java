package server;

import service.AuthService;
import shared.RemoteInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * AuthServer - Responsible for starting the RMI registry and binding the AuthService.
 *
 * This class handles all RMI server infrastructure setup:
 *   1. Creates an RMI registry on port 1099
 *   2. Instantiates the AuthService (remote object)
 *   3. Binds the service under the name "AuthService"
 *
 * The client connects to this registry and looks up "AuthService" to call remote methods.
 */
public class AuthServer {

    /** Standard RMI registry port */
    private static final int RMI_PORT = 1099;

    /** The name clients use to look up the service in the registry */
    private static final String SERVICE_NAME = "AuthService";

    /**
     * Starts the RMI server:
     *   - Creates the RMI registry on port 1099
     *   - Creates and binds the AuthService remote object
     *   - Server keeps running until the process is terminated
     */
    public static void startServer() {
        try {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║   Secure Authentication RMI Server       ║");
            System.out.println("╚══════════════════════════════════════════╝");

            // ── Step 1: Test database connectivity ──
            System.out.println("[Server] Connecting to database...");
            DatabaseConnection.getConnection(); // will throw if DB is unreachable

            // ── Step 2: Create the remote service object ──
            // AuthService extends UnicastRemoteObject, so it is automatically exported
            System.out.println("[Server] Initializing AuthService...");
            RemoteInterface service = new AuthService();

            // ── Step 3: Create the RMI registry on port 1099 ──
            // LocateRegistry.createRegistry starts a local registry process
            System.out.println("[Server] Creating RMI registry on port " + RMI_PORT + "...");
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);

            // ── Step 4: Bind the service to a name in the registry ──
            // Clients will look up this exact name: "AuthService"
            registry.rebind(SERVICE_NAME, service);

            System.out.println("[Server] '" + SERVICE_NAME + "' bound in registry.");
            System.out.println("[Server] Server is RUNNING. Waiting for clients...");
            System.out.println("[Server] Press Ctrl+C to stop.");
            System.out.println("──────────────────────────────────────────────");

        } catch (Exception e) {
            System.err.println("[Server] FATAL ERROR: Could not start server.");
            System.err.println("[Server] Cause: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
