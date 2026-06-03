package client;

import model.User;
import shared.RemoteInterface;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

/**
 * Client - Console-based RMI client for the Secure Authentication System.
 *
 * This class:
 *   1. Connects to the RMI registry on localhost:1099
 *   2. Looks up the "AuthService" remote object
 *   3. Presents a menu to the user
 *   4. Calls remote methods based on user input
 *
 * HOW TO RUN (AFTER the server is already running):
 *   In VS Code: Open this file → click the ▷ Run button
 *   In terminal:
 *     java -cp "bin;lib/*" client.Client
 *
 * NOTE: Start ServerMain FIRST, then run Client.
 */
public class Client {

    /** Reference to the remote service (looks like a local object to us) */
    private static RemoteInterface service;

    /** Tracks the currently logged-in user's username (null if not logged in) */
    private static String loggedInUser = null;

    /** Shared scanner for all console input */
    private static final Scanner scanner = new Scanner(System.in);

    // ─── Main Entry Point ─────────────────────────────────────────────────────

    public static void main(String[] args) {
        try {
            // ── Connect to the RMI registry ──
            System.out.println("[Client] Connecting to Authentication Server...");
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);

            // ── Look up the AuthService stub ──
            // This stub acts as a proxy — method calls on it go to the server
            service = (RemoteInterface) registry.lookup("AuthService");
            System.out.println("[Client] Connected successfully!\n");

            // ── Main application loop ──
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1": register();          break;
                    case "2": login();             break;
                    case "3": updateInformation(); break;
                    case "4": viewProfile();       break;
                    case "5": changePassword();    break;
                    case "6": deleteAccount();     break;
                    case "7": logout();            break;
                    case "0":
                        // If user is still logged in, log them out first
                        if (loggedInUser != null) {
                            try { service.logout(loggedInUser); } catch (Exception ignored) {}
                        }
                        System.out.println("\nExiting... Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 0–7.");
                }
            }

        } catch (Exception e) {
            System.err.println("[Client] Could not connect to server: " + e.getMessage());
            System.err.println("[Client] Make sure the server is running on localhost:1099");
        } finally {
            scanner.close();
        }
    }

    // ─── Menu Display ─────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║     Secure Authentication System         ║");
        System.out.println("╠══════════════════════════════════════════╣");
        if (loggedInUser != null) {
            System.out.printf( "║  Logged in as : %-25s║%n", loggedInUser);
            System.out.println("╠══════════════════════════════════════════╣");
        }
        System.out.println("║  1. Register                             ║");
        System.out.println("║  2. Login                                ║");
        System.out.println("║  3. Update Information                   ║");
        System.out.println("║  4. View Profile                         ║");
        System.out.println("║  5. Change Password                      ║");
        System.out.println("║  6. Delete Account                       ║");
        System.out.println("║  7. Logout                               ║");
        System.out.println("║  0. Exit                                 ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print("Choose option: ");
    }

    // ─── 1. Register ─────────────────────────────────────────────────────────

    private static void register() {
        System.out.println("\n─── Register New Account ───");

        System.out.print("Username   : ");
        String username = scanner.nextLine().trim();

        System.out.print("Password   : ");
        String password = scanner.nextLine().trim();

        System.out.print("Email      : ");
        String email = scanner.nextLine().trim();

        System.out.print("Phone (optional, press Enter to skip): ");
        String phone = scanner.nextLine().trim();

        try {
            User user = new User(username, password, email, phone);
            String result = service.register(user);
            System.out.println("\n" + result);
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 2. Login ────────────────────────────────────────────────────────────

    private static void login() {
        // Prevent duplicate login on the client side
        if (loggedInUser != null) {
            System.out.println("\nYou are already logged in as: " + loggedInUser);
            System.out.println("Please logout first before logging in with another account.");
            return;
        }

        System.out.println("\n─── Login ───");

        System.out.print("Username : ");
        String username = scanner.nextLine().trim();

        System.out.print("Password : ");
        String password = scanner.nextLine().trim();

        try {
            String result = service.login(username, password);
            System.out.println("\n" + result);

            // If login was successful, set the session on the client side
            if (result.startsWith("SUCCESS")) {
                loggedInUser = username;
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 3. Update Information ───────────────────────────────────────────────

    private static void updateInformation() {
        if (loggedInUser == null) {
            System.out.println("\nERROR: You must be logged in first. Choose option 2.");
            return;
        }

        System.out.println("\n─── Update Information (for: " + loggedInUser + ") ───");

        System.out.print("New Email : ");
        String email = scanner.nextLine().trim();

        System.out.print("New Phone : ");
        String phone = scanner.nextLine().trim();

        try {
            User user = new User();
            user.setUsername(loggedInUser);
            user.setEmail(email);
            user.setPhone(phone);

            String result = service.updateInformation(user);
            System.out.println("\n" + result);
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 4. View Profile ─────────────────────────────────────────────────────

    private static void viewProfile() {
        if (loggedInUser == null) {
            System.out.println("\nERROR: You must be logged in first. Choose option 2.");
            return;
        }

        try {
            User user = service.viewProfile(loggedInUser);

            if (user != null) {
                System.out.println("\n─── Your Profile ───────────────────────────");
                System.out.println("  ID        : " + user.getId());
                System.out.println("  Username  : " + user.getUsername());
                System.out.println("  Email     : " + user.getEmail());
                System.out.println("  Phone     : " + (user.getPhone() != null && !user.getPhone().isEmpty()
                                                        ? user.getPhone() : "(not provided)"));
                System.out.println("  Member Since : " + user.getCreatedAt());
                System.out.println("────────────────────────────────────────────");
            } else {
                System.out.println("\nERROR: Could not retrieve profile. Please make sure you are logged in.");
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 5. Change Password ──────────────────────────────────────────────────

    private static void changePassword() {
        if (loggedInUser == null) {
            System.out.println("\nERROR: You must be logged in first. Choose option 2.");
            return;
        }

        System.out.println("\n─── Change Password (for: " + loggedInUser + ") ───");

        System.out.print("Current Password    : ");
        String oldPass = scanner.nextLine().trim();

        System.out.print("New Password        : ");
        String newPass = scanner.nextLine().trim();

        System.out.print("Confirm New Password: ");
        String confirmPass = scanner.nextLine().trim();

        // Client-side check: confirm passwords match before sending to server
        if (!newPass.equals(confirmPass)) {
            System.out.println("\nERROR: New passwords do not match. Please try again.");
            return;
        }

        try {
            String result = service.changePassword(loggedInUser, oldPass, newPass);
            System.out.println("\n" + result);
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 6. Delete Account ───────────────────────────────────────────────────

    private static void deleteAccount() {
        if (loggedInUser == null) {
            System.out.println("\nERROR: You must be logged in first. Choose option 2.");
            return;
        }

        System.out.println("\n─── Delete Account ───");
        System.out.println("WARNING: This action is permanent and cannot be undone!");
        System.out.print("Type 'DELETE' to confirm account deletion: ");
        String confirm = scanner.nextLine().trim();

        // Require exact "DELETE" confirmation to prevent accidental deletion
        if (!confirm.equals("DELETE")) {
            System.out.println("\nAccount deletion cancelled. (You typed: '" + confirm + "')");
            return;
        }

        try {
            String result = service.deleteAccount(loggedInUser);
            System.out.println("\n" + result);

            // Clear local session if deletion was successful
            if (result.startsWith("SUCCESS")) {
                loggedInUser = null;
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }

    // ─── 7. Logout ───────────────────────────────────────────────────────────

    private static void logout() {
        if (loggedInUser == null) {
            System.out.println("\nERROR: You are not currently logged in.");
            return;
        }

        try {
            String result = service.logout(loggedInUser);
            System.out.println("\n" + result);

            // Clear local session regardless of server response
            if (result.startsWith("SUCCESS")) {
                loggedInUser = null;
            }
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
        }
    }
}
