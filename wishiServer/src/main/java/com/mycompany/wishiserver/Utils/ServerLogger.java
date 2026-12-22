package com.mycompany.wishiserver.Utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javafx.application.Platform;
import javafx.scene.control.TextArea;

public class ServerLogger {

    // This will create a log file in the user's home directory under ".wishi-server/server.log"
    private static final Path LOG_FILE =
            Paths.get(System.getProperty("user.home"), ".wishi-server", "server.log");
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static TextArea logTextArea;

    private ServerLogger() {
    }

    public static synchronized void log(String source, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String entry = "[" + timestamp + "] [" + source + "] " + message + System.lineSeparator();

        try {
            if (LOG_FILE.getParent() != null) {
                Files.createDirectories(LOG_FILE.getParent());
            }
            Files.writeString(LOG_FILE, entry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            System.err.println("Failed to write log file: " + ex.getMessage());
        }

        System.out.print(entry);

        TextArea target = logTextArea;
        if (target != null) {
            Platform.runLater(() -> {
                target.appendText(entry);
                target.positionCaret(target.getLength());
            });
        }
    }

    public static synchronized void attachLogView(TextArea textArea) {
        logTextArea = textArea;
        String history = readAllLogs();
        Platform.runLater(() -> {
            textArea.setText(history);
            textArea.positionCaret(textArea.getLength());
        });
    }

    public static synchronized String readAllLogs() {
        try {
            if (Files.exists(LOG_FILE)) {
                return Files.readString(LOG_FILE);
            }
        } catch (IOException ex) {
            System.err.println("Failed to read log file: " + ex.getMessage());
        }
        return "";
    }
}
