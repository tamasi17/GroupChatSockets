package org.mati.client;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Connects to the server and spawns a background thread to listen for incoming chat messages
 * Main thread is the one that writes
 * @author mati
 */
public class ChatClient {

    static <ServerListener> void main(String[] args) {

        // Default
        String host = "localhost";
        int port = 5000;

        if (args.length > 0) host = args[0];
        if (args.length > 1) port = Integer.parseInt(args[1]);


        try {
            // 1. Connect to the Server
            Socket socket = new Socket(host, port);
            System.out.println("Connected to the Chat Server!");

            // 2. Spawn the "Listener" thread
            // This thread's ONLY job is to read from the server and print to screen
            ReadingListener listener = new ReadingListener(socket);
            new Thread(listener).start();

            // 3. Main Thread handles "Speaking" (Keyboard -> Server)
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            Scanner scanner = new Scanner(System.in);

            while (true) {
                // Wait for user to type something
                String userInput = scanner.nextLine();

                // If not empty, send to server
                if (!"".equalsIgnoreCase(userInput)) {
                    out.println(userInput);
                }

                if ("bye".equalsIgnoreCase(userInput)) {
                    out.println("[Disconnected from chat]");
                    break;
                }
            }

            // Cleanup
            socket.close();
            scanner.close();

        } catch (IOException e) {
            System.err.println("Client Error: " + e.getMessage());
        }

    }

}
