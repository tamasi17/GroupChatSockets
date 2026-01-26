package org.mati.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.*;
import java.net.Socket;
import java.util.List;

/**
 * Class that connects the client logic to JavaFx in order to create a GUI
 * @author mati
 */
public class ChatClientFX extends Application {

    private PrintWriter out;
    private TextArea messageArea = new TextArea();
    private TextField inputField = new TextField();

    // Defaults
    private String host = "localhost";
    private int port = 5000;

    public static void main(String[] args) {
        launch(args); // Internal JavaFX method to start the UI
    }

    @Override
    public void start(Stage primaryStage) {
        // --- NEW: Handle Command Line Arguments ---
        // JavaFX stores the args passed to main() in the Parameters object
        List<String> args = getParameters().getRaw();

        if (!args.isEmpty()) {
            // Logic: java ChatClientFX [host] [port]
            try {
                // If 1 arg provided, assume it's the host (e.g. 192.168.1.5)
                if (args.size() >= 1) {
                    host = args.get(0);
                }
                // If 2 args provided, the second is the port
                if (args.size() >= 2) {
                    port = Integer.parseInt(args.get(1));
                }
            } catch (NumberFormatException e) {
                System.err.println("Invalid port format. Using default: " + port);
            }
        }

        System.out.println("Connecting to " + host + ":" + port);
        // ------------------------------------------

        // 1. Setup the UI Layout
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Text Area (Chat History)
        messageArea.setEditable(false);
        messageArea.setWrapText(true);
        root.setCenter(messageArea);

        // Input Field
        inputField.setPromptText("Type a message...");
        inputField.setOnAction(event -> sendMessage()); // Hit Enter to send

        // Bottom container
        VBox bottomBox = new VBox(5, inputField);
        bottomBox.setPadding(new Insets(10, 0, 0, 0));
        root.setBottom(bottomBox);

        // 2. Create Scene and Show Stage
        Scene scene = new Scene(root, 400, 500);
        primaryStage.setTitle("JavaFX Chat Client (" + host + ":" + port + ")"); // Updated Title
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });
        primaryStage.show();

        // 3. Connect to Server in a background thread
        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);

            // Listen for messages
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String message;

            while ((message = in.readLine()) != null) {
                String finalMessage = message;

                // CRITICAL: Update UI on the JavaFX Thread
                Platform.runLater(() -> messageArea.appendText(finalMessage + "\n"));
            }
        } catch (IOException e) {
            Platform.runLater(() -> messageArea.appendText("Error: Could not connect to server at " + host + ":" + port + "\n"));
        }
    }

    private void sendMessage() {
        String msg = inputField.getText();
        if (!msg.isEmpty() && out != null) {
            out.println(msg);
            messageArea.appendText("Me: " + msg + "\n");
            inputField.clear();
        }
    }
}
