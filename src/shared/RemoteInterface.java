package shared;

import model.User;
import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * RemoteInterface - The contract between Client and Server.
 *
 * This interface declares all services available remotely via Java RMI.
 * The client calls these methods as if they were local, but they execute on the server.
 *
 * Rules:
 *  - Must extend java.rmi.Remote
 *  - Every method must throw RemoteException
 *  - All parameter/return types must be Serializable
 */
public interface RemoteInterface extends Remote {

    /**
     * Register a new user account.
     *
     * @param user  User object containing username, password, email, phone
     * @return      "SUCCESS: ..." or "ERROR: ..." message
     */
    String register(User user) throws RemoteException;

    /**
     * Authenticate a user and start a session.
     *
     * @param username  The user's username
     * @param password  The user's plain-text password (encrypted on server before comparison)
     * @return          "SUCCESS: ..." or "ERROR: ..." message
     */
    String login(String username, String password) throws RemoteException;

    /**
     * Update the email and phone of a logged-in user.
     *
     * @param user  User object containing username, new email, new phone
     * @return      "SUCCESS: ..." or "ERROR: ..." message
     */
    String updateInformation(User user) throws RemoteException;

    /**
     * Retrieve the profile of a logged-in user.
     *
     * @param username  The logged-in user's username
     * @return          User object (without password) or null if not logged in / not found
     */
    User viewProfile(String username) throws RemoteException;

    /**
     * Change the password of a logged-in user.
     *
     * @param username  The logged-in user's username
     * @param oldPass   Current plain-text password for verification
     * @param newPass   New plain-text password to set
     * @return          "SUCCESS: ..." or "ERROR: ..." message
     */
    String changePassword(String username, String oldPass, String newPass) throws RemoteException;

    /**
     * Permanently delete a logged-in user's account from the database.
     *
     * @param username  The logged-in user's username
     * @return          "SUCCESS: ..." or "ERROR: ..." message
     */
    String deleteAccount(String username) throws RemoteException;

    /**
     * End the session for a logged-in user.
     *
     * @param username  The logged-in user's username
     * @return          "SUCCESS: ..." or "ERROR: ..." message
     */
    String logout(String username) throws RemoteException;
}
