module org.mati {
    requires javafx.controls;
    requires javafx.fxml;

    // This allows JavaFX internals to read your class to start the window
    exports org.mati.client;
    exports org.mati.server;
}