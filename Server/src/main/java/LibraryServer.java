import java.io.*;
import java.net.*;
import java.util.*;

public class LibraryServer {
    private final int port;
    private final Map<String, List<String>> loans = new HashMap<>();

    public LibraryServer(int port) {
        this.port = port;
    }

    public static void main(String[] args) {
        //Setting a default port
        int port = 5000;
        //Starting the server
        new LibraryServer(port).start();
    }

    public void start() {
        System.out.println("Server running on " + port + "...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            //Server starts running continuously
            while (true) {
                //Starting a new socket object every time a new client connects
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket.getRemoteSocketAddress());
                //New thread for the client-server communication
                Thread t = new Thread(new ClientInputManager(clientSocket, loans));
                t.start();
            }
        } catch (IOException e) {
            System.out.println("Server error - " + e.getMessage());
        }
    }
}