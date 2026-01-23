package server;

import client.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Class that manages connections and broadcasting.
 *
 * @author mati
 */
public class ServerTCP {

    private static String[] args;

    private static final List<ClientHandler> clientList = new ArrayList<>();

    static void main(String[] args) {

        int puerto = 5000; // default

        // Checking if args exist to prevent crashing
        if (args.length == 0) {
            System.out.println("No arguments provided.");
            return;
        }

        if (args.length > 0) {
            try {
                puerto = Integer.parseInt(args[0]);
            } catch (NumberFormatException nfe) { // validacion numero
                System.err.println("Error: " + args[0] + " is not a valid number.");
                return;
            }
        }

        System.out.println("Starting server on port " + args[0]);


        try (ServerSocket servidor = new ServerSocket(puerto);

        ) {
            while (true) {

                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());

                ClientHandler handler = new ClientHandler(cliente, clientList);

                clientList.add(handler);
                new Thread(handler).start();

            }
        } catch (IOException ioe) {
            System.err.println("Error en el servidor: " + ioe.getLocalizedMessage());
        }


    }

}
