package org.mati.server;

import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Manages the state of a single user on the server side.
 * @author mati
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final List<ClientHandler> clients;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, List<ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {

        try {
            // Setup streams
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Ask for name (Protocol)
            out.println("Welcome! Enter your name:");
            String name = in.readLine();

            System.out.println(name + " has joined the chat.");
            out.println("Welcome "+ name +" !");
            broadcast("Server: " + name + " has joined!", this);

            String message;

            // To keep reading from THIS client until they disconnect
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("bye")){
                    broadcast(name + " disconnected from the server.", this);
                    break;
                }

                // Send this message to all but this client
                broadcast(name + ": " + message, this);
            }

        } catch (IOException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally {
            // Cleanup on disconnect
            closeEverything();
        }
    }

    private void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : clients) {
            // Sends to everyone but this client
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    // Helper to send a message to this specific client
    public void sendMessage(String message) {
        if (out != null) out.println(message);
    }

    /**
     * Method that closes all streams and sockets
     */
    private void closeEverything() {
        try {
            clients.remove(this); // Remove myself from the list
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
