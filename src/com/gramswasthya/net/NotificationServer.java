package com.gramswasthya.net;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JTextArea;

// Implements Runnable so it can be on its own thread
public class NotificationServer implements Runnable {

    private JTextArea notificationArea;

    // We pass in the JTextArea from the Doctor's GUI
    public NotificationServer(JTextArea notificationArea) {
        this.notificationArea = notificationArea;
    }

    @Override
    public void run() {
        // Use try-with-resources to auto-close the ServerSocket
        try (ServerSocket serverSocket = new ServerSocket(9999)) {
            System.out.println("Notification Server is running on port 9999...");
            
            // Loop forever, listening for connections
            while (true) {
                // This line "blocks" (waits) until a client connects
                try (Socket clientSocket = serverSocket.accept()) {
                    
                    // Read the message from the client
                    DataInputStream in = new DataInputStream(clientSocket.getInputStream());
                    String message = in.readUTF();
                    
                    System.out.println("Received: " + message);
                    
                    // Update the Doctor's GUI
                    // We must use "invokeLater" to safely update the GUI from another thread
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        notificationArea.append(message + "\n");
                    });
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            // Update the GUI with the error
             javax.swing.SwingUtilities.invokeLater(() -> {
                notificationArea.append("SERVER ERROR: " + e.getMessage() + "\n");
            });
        }
    }
}