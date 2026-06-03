package service;

import encryption.AESUtil;
import model.User;
import server.DatabaseConnection;
import shared.RemoteInterface;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

/**
 * AuthService - The server-side implementation of all remote authentication operations.
 *
 * Extends UnicastRemoteObject  → makes this object remotely accessible via RMI.
 * Implements RemoteInterface   → fulfills the contract declared in the shared interface.
 *
 * Responsibilities:
 *   - Handle all business logic for authentication
 *   - Communicate with MySQL via JDBC (PreparedStatements)
 *   - Encrypt/decrypt passwords using AESUtil
 *   - Track active sessions using an in-memory Set
 *   - Validate all inputs before processing
 */
public class AuthService extends UnicastRemoteObject implements RemoteInterface {

    private static final long serialVersionUID = 1L;

    /**
     * In-memory session store.
     * Tracks which users are currently logged in by username.
     * In a production system, this would use a distributed cache (e.g., Redis).
     */
    private final Set<String> loggedInUsers = new HashSet<>();

    // ─── Constructor ─────────────────────────────────────────────────────────

    /**
     * Constructor must throw RemoteException (required by UnicastRemoteObject).
     */
    public AuthService() throws RemoteException {
        super(); // exports this object so it can receive remote calls
    }

    // ─── 1. Register ─────────────────────────────────────────────────────────

    /**
     * Creates a new user account in the database.
     *
     * Flow:
     *  1. Validate username, password, email are not empty
     *  2. Check if username already exists (UNIQUE constraint)
     *  3. Encrypt password with AES
     *  4. INSERT new record into users table
     */
    @Override
    public String register(User user) throws RemoteException {

        // ── Input validation ──
        if (isBlank(user.getUsername())) return "ERROR: Username cannot be empty.";
        if (isBlank(user.getPassword())) return "ERROR: Password cannot be empty.";
        if (isBlank(user.getEmail()))    return "ERROR: Email cannot be empty.";
        if (user.getUsername().length() < 3)
            return "ERROR: Username must be at least 3 characters.";
        if (user.getPassword().length() < 6)
            return "ERROR: Password must be at least 6 characters.";

        try {
            Connection conn = DatabaseConnection.getConnection();

            // ── Check for duplicate username ──
            String checkSQL = "SELECT id FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSQL);
            checkStmt.setString(1, user.getUsername().trim());
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                return "ERROR: Username '" + user.getUsername() + "' is already taken.";
            }

            // ── Encrypt password before storing ──
            String encryptedPassword = AESUtil.encrypt(user.getPassword());

            // ── Insert new user into database ──
            String insertSQL = "INSERT INTO users (username, password, email, phone) VALUES (?, ?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSQL);
            insertStmt.setString(1, user.getUsername().trim());
            insertStmt.setString(2, encryptedPassword);
            insertStmt.setString(3, user.getEmail().trim());
            insertStmt.setString(4, user.getPhone() != null ? user.getPhone().trim() : "");
            insertStmt.executeUpdate();

            System.out.println("[Server] New user registered: " + user.getUsername());
            return "SUCCESS: Account created successfully! Welcome, " + user.getUsername() + ".";

        } catch (Exception e) {
            System.err.println("[Server] Register error: " + e.getMessage());
            return "ERROR: Registration failed — " + e.getMessage();
        }
    }

    // ─── 2. Login ────────────────────────────────────────────────────────────

    /**
     * Authenticates a user and starts a session.
     *
     * Flow:
     *  1. Validate inputs
     *  2. Check if user is already logged in
     *  3. Query database for user record
     *  4. Encrypt input password and compare with stored encrypted password
     *  5. Add username to session set on success
     */
    @Override
    public String login(String username, String password) throws RemoteException {

        // ── Input validation ──
        if (isBlank(username)) return "ERROR: Username cannot be empty.";
        if (isBlank(password)) return "ERROR: Password cannot be empty.";

        // ── Check for duplicate login ──
        if (loggedInUsers.contains(username.trim())) {
            return "ERROR: User '" + username + "' is already logged in on another session.";
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

            // ── Fetch stored encrypted password ──
            String sql = "SELECT password FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username.trim());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return "ERROR: Username not found. Please register first.";
            }

            String storedEncryptedPassword = rs.getString("password");

            // ── Encrypt input password and compare ──
            String encryptedInput = AESUtil.encrypt(password);
            if (!storedEncryptedPassword.equals(encryptedInput)) {
                return "ERROR: Incorrect password. Please try again.";
            }

            // ── Start session ──
            loggedInUsers.add(username.trim());
            System.out.println("[Server] User logged in: " + username);
            return "SUCCESS: Welcome back, " + username + "! You are now logged in.";

        } catch (Exception e) {
            System.err.println("[Server] Login error: " + e.getMessage());
            return "ERROR: Login failed — " + e.getMessage();
        }
    }

    // ─── 3. Update Information ───────────────────────────────────────────────

    /**
     * Updates the email and phone of a logged-in user.
     *
     * Session check: user must be logged in to update info.
     */
    @Override
    public String updateInformation(User user) throws RemoteException {

        // ── Session check ──
        if (!isLoggedIn(user.getUsername())) {
            return "ERROR: You must be logged in to update your information.";
        }

        // ── Input validation ──
        if (isBlank(user.getEmail())) return "ERROR: Email cannot be empty.";

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = "UPDATE users SET email = ?, phone = ? WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getEmail().trim());
            stmt.setString(2, user.getPhone() != null ? user.getPhone().trim() : "");
            stmt.setString(3, user.getUsername().trim());
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("[Server] Profile updated for: " + user.getUsername());
                return "SUCCESS: Your information has been updated successfully.";
            } else {
                return "ERROR: User not found in database.";
            }

        } catch (Exception e) {
            System.err.println("[Server] Update error: " + e.getMessage());
            return "ERROR: Update failed — " + e.getMessage();
        }
    }

    // ─── 4. View Profile ─────────────────────────────────────────────────────

    /**
     * Retrieves the full profile of a logged-in user.
     * Password is intentionally excluded from the returned User object for security.
     *
     * @return User object (no password), or null if not logged in / not found
     */
    @Override
    public User viewProfile(String username) throws RemoteException {

        // ── Session check ──
        if (!isLoggedIn(username)) {
            System.out.println("[Server] viewProfile denied — not logged in: " + username);
            return null;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

            // ── Fetch user profile (excluding password column) ──
            String sql = "SELECT id, username, email, phone, created_at FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username.trim());
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setPhone(rs.getString("phone"));
                user.setCreatedAt(rs.getString("created_at"));
                // NOTE: password is NOT set on purpose — never return passwords to client
                return user;
            }

            return null; // User not found

        } catch (Exception e) {
            System.err.println("[Server] ViewProfile error: " + e.getMessage());
            return null;
        }
    }

    // ─── 5. Change Password ──────────────────────────────────────────────────

    /**
     * Changes the password of a logged-in user.
     *
     * Flow:
     *  1. Session check
     *  2. Validate new password
     *  3. Encrypt old password and verify against stored value
     *  4. Encrypt new password and update database
     */
    @Override
    public String changePassword(String username, String oldPass, String newPass) throws RemoteException {

        // ── Session check ──
        if (!isLoggedIn(username)) {
            return "ERROR: You must be logged in to change your password.";
        }

        // ── Input validation ──
        if (isBlank(newPass))         return "ERROR: New password cannot be empty.";
        if (newPass.length() < 6)     return "ERROR: New password must be at least 6 characters.";
        if (newPass.equals(oldPass))  return "ERROR: New password must be different from the current password.";

        try {
            Connection conn = DatabaseConnection.getConnection();

            // ── Verify current password ──
            String selectSQL = "SELECT password FROM users WHERE username = ?";
            PreparedStatement selectStmt = conn.prepareStatement(selectSQL);
            selectStmt.setString(1, username.trim());
            ResultSet rs = selectStmt.executeQuery();

            if (!rs.next()) {
                return "ERROR: User not found.";
            }

            String storedPassword   = rs.getString("password");
            String encryptedOldPass = AESUtil.encrypt(oldPass);

            if (!storedPassword.equals(encryptedOldPass)) {
                return "ERROR: Current password is incorrect.";
            }

            // ── Encrypt new password and update ──
            String encryptedNewPass = AESUtil.encrypt(newPass);
            String updateSQL = "UPDATE users SET password = ? WHERE username = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateSQL);
            updateStmt.setString(1, encryptedNewPass);
            updateStmt.setString(2, username.trim());
            updateStmt.executeUpdate();

            System.out.println("[Server] Password changed for: " + username);
            return "SUCCESS: Password changed successfully.";

        } catch (Exception e) {
            System.err.println("[Server] ChangePassword error: " + e.getMessage());
            return "ERROR: Password change failed — " + e.getMessage();
        }
    }

    // ─── 6. Delete Account ───────────────────────────────────────────────────

    /**
     * Permanently deletes the account of a logged-in user from the database.
     * Also removes the user from the active session set.
     */
    @Override
    public String deleteAccount(String username) throws RemoteException {

        // ── Session check ──
        if (!isLoggedIn(username)) {
            return "ERROR: You must be logged in to delete your account.";
        }

        try {
            Connection conn = DatabaseConnection.getConnection();

            String sql = "DELETE FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username.trim());
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                loggedInUsers.remove(username.trim()); // End session
                System.out.println("[Server] Account deleted: " + username);
                return "SUCCESS: Account '" + username + "' has been permanently deleted.";
            } else {
                return "ERROR: User not found in database.";
            }

        } catch (Exception e) {
            System.err.println("[Server] DeleteAccount error: " + e.getMessage());
            return "ERROR: Account deletion failed — " + e.getMessage();
        }
    }

    // ─── 7. Logout ───────────────────────────────────────────────────────────

    /**
     * Ends the session for a logged-in user.
     * Removes the username from the active sessions set.
     */
    @Override
    public String logout(String username) throws RemoteException {

        // ── Session check ──
        if (!isLoggedIn(username)) {
            return "ERROR: You are not currently logged in.";
        }

        loggedInUsers.remove(username.trim());
        System.out.println("[Server] User logged out: " + username);
        return "SUCCESS: You have been logged out successfully. Goodbye, " + username + "!";
    }

    // ─── Private Helper Methods ───────────────────────────────────────────────

    /**
     * Checks if a user is currently in an active session.
     *
     * @param username  Username to check
     * @return          true if logged in, false otherwise
     */
    private boolean isLoggedIn(String username) {
        return username != null && loggedInUsers.contains(username.trim());
    }

    /**
     * Returns true if the string is null or contains only whitespace.
     *
     * @param value  String to check
     * @return       true if blank, false otherwise
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
