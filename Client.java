/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package assignment2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 *
 * @author Alyss
 */
public class Client implements Runnable {
    private Socket clientSocket;
    private BufferedReader serverToClientReader;
    private PrintWriter clientToServerWriter;
    private String name;
    private ObservableList<String> chatlog;

    public Client(String hostname, int portnum, String name) throws IOException {
        // Establish connection to the server
        clientSocket = new Socket(hostname, portnum);

        // Set up reader and writer
        serverToClientReader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
        clientToServerWriter = new PrintWriter(clientSocket.getOutputStream(), true);

        chatlog = FXCollections.observableArrayList();

        // Send client name to server
        this.name = name;
        clientToServerWriter.println(name);
    }

    /** Send a message to the server with the client name prepended */
    public void writeToServerWriter(String input) {
        clientToServerWriter.println(name + ": " + input);
    }

    @Override
    public void run() {
        // Keep reading messages from the server
        while (true) {
            try {
                final String inputFromServer = serverToClientReader.readLine();
                if (inputFromServer == null) {
                    // Server closed connection
                    Platform.runLater(() -> chatlog.add("Disconnected from server"));
                    break;
                }
                Platform.runLater(() -> chatlog.add(inputFromServer));
            } catch (SocketException e) {
                Platform.runLater(() -> chatlog.add("Connection error: " + e.getMessage()));
                break;
            } catch (IOException e) {
                Platform.runLater(() -> chatlog.add("I/O error: " + e.getMessage()));
                break;
            }
        }
    }

    /** Public method used by UI to send text to server */
    public void writeToServer(String text) {
        writeToServerWriter(text);
    }

    /** Getter for chat log so UI can bind to it */
    public ObservableList<String> getChatLog() {
        return chatlog;
    }
}
