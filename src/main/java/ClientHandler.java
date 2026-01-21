import java.io.*;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

public class ClientHandler implements Runnable {

    private final String host;
    private final int port;
    private final Scanner scanner;


    public ClientHandler(String host, int port) {
        this.host = host;
        this.port = port;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void run() {


        try (Socket socket = new Socket(host, port);
             BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer =
                     new PrintWriter(
                             new BufferedWriter(new OutputStreamWriter(socket.getOutputStream())), true)
        ) {

            String name = socket.getInetAddress().getHostAddress(); // default
            System.out.println("Conectado al servidor.");
            System.out.println("¿Cómo te llamas?");
            name = scanner.nextLine();
            System.out.println("Bienvenidx "+ name +". Para cerrar el chat, escribe: bye ");
            System.out.println("----------------------------------------------");


        } catch (IOException ioe) {
            System.err.println("Error in ClientHandler connecting to Server: " + ioe.getLocalizedMessage());
            return;
        }

    }
}
