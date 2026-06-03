package server;

/**
 * ServerMain - Entry point for the RMI Authentication Server.
 *
 * Run this class to start the server.
 *
 * What happens when you run this:
 *   1. Connects to MySQL database
 *   2. Creates an RMI registry on port 1099
 *   3. Binds AuthService to the registry under the name "AuthService"
 *   4. Server stays running and waits for client connections
 *
 * HOW TO RUN:
 *   In VS Code: Open this file → click the ▷ Run button (top right)
 *   In terminal:
 *     javac -cp "lib/*" -d bin src/**\*.java
 *     java  -cp "bin;lib/*" server.ServerMain
 *
 * PREREQUISITE:
 *   - MySQL must be running with database 'auth_system' created
 *   - mysql-connector-j-*.jar must be in the /lib folder
 */
public class ServerMain {

    public static void main(String[] args) {
        // Delegate all startup logic to AuthServer
        AuthServer.startServer();
    }
}
