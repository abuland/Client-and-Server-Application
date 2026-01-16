/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package assignment2;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


/**
 *
 * @author Alyss
 */
public class Server implements Runnable {

    private final int portNumber;
    private final ServerSocket socket;
    private final ArrayList<Socket> clients;
    private final ArrayList<ClientThread> clientThreads;
    private final ObservableList<String> serverlog;
    final ObservableList<String> clientNames;

    public Server(int portNumber) throws IOException {
        this.portNumber = portNumber;
        this.serverlog = FXCollections.observableArrayList();
        this.clientNames = FXCollections.observableArrayList();
        this.clients = new ArrayList<>();
        this.clientThreads = new ArrayList<>();
        this.socket = new ServerSocket(portNumber);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Platform.runLater(() -> serverlog.add("Listening for client..."));
                final Socket clientSocket = socket.accept();
                clients.add(clientSocket);

                Platform.runLater(() -> {
                    serverlog.add("Client " + clientSocket.getRemoteSocketAddress() + " connected");
                    clientNames.add(clientSocket.getRemoteSocketAddress().toString());
                });

                ClientThread clientThreadHolder = new ClientThread(clientSocket, this);
                Thread clientThread = new Thread(clientThreadHolder);
                clientThreads.add(clientThreadHolder);
                clientThread.setDaemon(true);
                clientThread.start();
                ServerApplication.threads.add(clientThread);
            }
        } catch (IOException e) {
            Platform.runLater(() -> serverlog.add("Server stopped: " + e.getMessage()));
        }
    }

    public void clientDisconnected(ClientThread client) {
        Platform.runLater(() -> {
            serverlog.add("Client " + client.getClientSocket().getRemoteSocketAddress() + " disconnected");
            clients.remove(client.getClientSocket());
            clientNames.remove(client.getClientSocket().getRemoteSocketAddress().toString());
            clientThreads.remove(client);
        });
    }

    public void writeToAllSockets(String input) {
        for (ClientThread clientThread : clientThreads) {
            clientThread.writeToServer(input);
        }
    }

    public ObservableList<String> getClientNames() {
        return clientNames;
    }

    public ObservableList<String> getServerLog() {
        return serverlog;
    }
}
