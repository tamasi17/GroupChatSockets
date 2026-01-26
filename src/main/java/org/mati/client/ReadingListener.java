package org.mati.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * A separate thread that constantly watches for incoming messages
 */
class ReadingListener implements Runnable {
    private Socket socket;

    public ReadingListener(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String serverMessage;

            // Loop: Read from server -> Print to console
            while ((serverMessage = in.readLine()) != null) {
                System.out.println("\n" + serverMessage);

            }
        } catch (IOException e) {
            System.out.println("Connection to server lost.");
        }
    }
}

