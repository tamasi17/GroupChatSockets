import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Clase que abre un servidor en el puerto indicado por parametro
 *
 * @author mati
 */
public class ServerTCP {

    private static String[] args;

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

        while(true){

            try (ServerSocket servidor = new ServerSocket(puerto);

                 Socket cliente = servidor.accept();

            ){
                 System.out.println("Cliente conectado desde " + cliente.getInetAddress().getHostAddress());

                 ClientHandler handler = new ClientHandler(cliente.getInetAddress().getHostAddress(), puerto);

            } catch (IOException ioe){
                System.err.println("Error en el servidor: "+ ioe.getLocalizedMessage());
            }


        }





    }

}
