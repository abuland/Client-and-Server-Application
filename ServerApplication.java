/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package assignment2;

import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 *
 * @author Alyss
 */
public class ServerApplication extends Application{
    


    public static ArrayList<Thread> threads;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        threads = new ArrayList<>();
        primaryStage.setTitle("JavaFX Chat Server");
        primaryStage.setScene(makePortUI(primaryStage));
        primaryStage.show();
    }

    public Scene makePortUI(Stage primaryStage) {
        GridPane rootPane = new GridPane();
        rootPane.setPadding(new Insets(20, 20, 20, 20));
        rootPane.setVgap(10);
        rootPane.setHgap(10);
        rootPane.setAlignment(Pos.CENTER);

        Text portText = new Text("Port Number");
        portText.setFont(Font.font("Tahoma"));

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        TextField portTextField = new TextField();

        Button portApprovalButton = new Button("Done");

        portApprovalButton.setOnAction(event -> {
            try {
                Server server = new Server(Integer.parseInt(portTextField.getText()));
                Thread serverThread = new Thread(server); // FIXED
                serverThread.setName("Server Thread");
                serverThread.setDaemon(true);
                serverThread.start();
                threads.add(serverThread);

                primaryStage.setScene(makeServerUI(server)); // FIXED
            } catch (IllegalArgumentException e) {
                errorLabel.setText("Invalid port number");
            } catch (IOException ex) {
                Logger.getLogger(ServerApplication.class.getName()).log(Level.SEVERE, null, ex);
            }
        });

        rootPane.add(portText, 0, 0);
        rootPane.add(portTextField, 0, 1);
        rootPane.add(portApprovalButton, 0, 2);
        rootPane.add(errorLabel, 0, 3);

        return new Scene(rootPane, 400, 300);
    }

    public Scene makeServerUI(Server server) {
        GridPane rootPane = new GridPane();
        rootPane.setAlignment(Pos.CENTER);
        rootPane.setPadding(new Insets(20));
        rootPane.setHgap(10);
        rootPane.setVgap(10);

        Label logLabel = new Label("Server Log");
        ListView<String> logView = new ListView<>();
        logView.setItems(server.getServerLog()); // FIXED

        Label clientLabel = new Label("Clients Connected");
        ListView<String> clientView = new ListView<>();
        clientView.setItems(server.getClientNames()); // FIXED

        rootPane.add(logLabel, 0, 0);
        rootPane.add(logView, 0, 1);
        rootPane.add(clientLabel, 0, 2);
        rootPane.add(clientView, 0, 3);

        return new Scene(rootPane, 400, 600);
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        for (Thread t : threads) {
            t.interrupt();
        }
    }
}

    
    
    
    

