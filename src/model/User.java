package model;

import java.io.Serializable;

/**
 * User - Data Transfer Object (DTO) representing a user account.
 *
 * Implements Serializable so it can be sent over the network via RMI.
 * The password field is always stored as AES-encrypted text in the database.
 * When sending from client → server, password is plain-text and gets encrypted server-side.
 */
public class User implements Serializable {

    // Required for Serializable - ensures compatibility across JVM versions
    private static final long serialVersionUID = 1L;

    private int    id;          // Auto-increment primary key from MySQL
    private String username;    // Unique login name
    private String password;    // Plain-text on input; AES-encrypted in database
    private String email;       // User's email address
    private String phone;       // User's phone number (optional)
    private String createdAt;   // Timestamp when account was created (from DB)

    // ─── Constructors ────────────────────────────────────────────────────────

    /** Default no-arg constructor (needed for ORM / blank object creation) */
    public User() {}

    /**
     * Full constructor for creating a new user during registration.
     *
     * @param username  Login name
     * @param password  Plain-text password
     * @param email     Email address
     * @param phone     Phone number
     */
    public User(String username, String password, String email, String phone) {
        this.username = username;
        this.password = password;
        this.email    = email;
        this.phone    = phone;
    }

    // ─── Getters ─────────────────────────────────────────────────────────────

    public int    getId()        { return id; }
    public String getUsername()  { return username; }
    public String getPassword()  { return password; }
    public String getEmail()     { return email; }
    public String getPhone()     { return phone; }
    public String getCreatedAt() { return createdAt; }

    // ─── Setters ─────────────────────────────────────────────────────────────

    public void setId(int id)               { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email)       { this.email = email; }
    public void setPhone(String phone)       { this.phone = phone; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    // ─── toString ────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "User{id=" + id +
               ", username='" + username + '\'' +
               ", email='" + email + '\'' +
               ", phone='" + phone + '\'' +
               ", createdAt='" + createdAt + '\'' + '}';
    }
}
