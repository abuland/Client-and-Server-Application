/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package assignment2;

import assignment2.Client;
import assignment2.Server;
import java.io.IOException;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 *
 * @author Alyss
 */

public class ClientApplication extends Application {
    private ArrayList<Thread> threads;

    @Override
    public void start(Stage primaryStage) {
        threads = new ArrayList<>();
        primaryStage.setTitle("Chat Client");
        primaryStage.setScene(scene(primaryStage));
       // primaryStage.setScene(makeChatUI(client));

        primaryStage.show();
    }

    public Scene scene(Stage primaryStage) {
        GridPane rootpane = new GridPane();
        rootpane.setPadding(new Insets(20));
        rootpane.setVgap(10);
        rootpane.setHgap(10);
        rootpane.setAlignment(Pos.CENTER);

        TextField nameField = new TextField();
        TextField hostNameField = new TextField();
        TextField portNumberField = new TextField();

        Label namelabel = new Label("Name");
        Label hostnamelabel = new Label("Host Name");
        Label portnumlabel = new Label("Port Number");
        Label errorlabel = new Label();

        Button submitClientInfoButton = new Button("Done");

        submitClientInfoButton.setOnAction((ActionEvent Event) -> {
            try {
                Client client = new Client(
                    hostNameField.getText(),
                    Integer.parseInt(portNumberField.getText()),
                    nameField.getText()
                );

                Thread clientThread = new Thread(client); // FIXED
                clientThread.setDaemon(true);
                clientThread.start();
                threads.add(clientThread);

                primaryStage.setScene(makeChatUI(client)); // FIXED
            } catch (NumberFormatException e) {
                errorlabel.setTextFill(Color.RED);
                errorlabel.setText("Invalid port number, try again");
            } catch (IOException ex) {
                Logger.getLogger(ClientApplication.class.getName()).log(Level.SEVERE, null, ex);
            }
        });

        rootpane.add(nameField, 0, 0);
        rootpane.add(namelabel, 1, 0);
        rootpane.add(hostNameField, 0, 1);
        rootpane.add(hostnamelabel, 1, 1);
        rootpane.add(portNumberField, 0, 2);
        rootpane.add(portnumlabel, 1, 2);
        rootpane.add(submitClientInfoButton, 0, 3, 2, 1);
        rootpane.add(errorlabel, 0, 4);

        return new Scene(rootpane, 400, 400);
    }

    public Scene makeChatUI(Client client) {
           GridPane rootpane = new GridPane();
    rootpane.setPadding(new Insets(20));
    rootpane.setAlignment(Pos.CENTER);
    rootpane.setHgap(10);
    rootpane.setVgap(10);

    // Chat history area
    TextArea chatArea = new TextArea();
    chatArea.setEditable(true);   // history is read-only
    chatArea.setWrapText(true);
    chatArea.setPrefHeight(300);

    // Update chatArea whenever new messages arrive
   client.getChatLog().addListener((javafx.collections.ListChangeListener<String>) change -> {
    while (change.next()) {
        if (change.wasAdded()) {
            for (String msg : change.getAddedSubList()) {
                chatArea.appendText(msg + "\n");
            }
        }
    }
});

    // Input field for sending messages
    TextField chatTextField = new TextField();
    chatTextField.setOnAction((ActionEvent event) -> {
        client.writeToServer(chatTextField.getText());
        chatTextField.clear();
    });
    
    Button sendButton = new Button("Send");
    sendButton.setOnAction(event -> {
    client.writeToServer(chatArea.getText());
    chatArea.clear();
});



    rootpane.add(chatArea, 0, 0);
    rootpane.add(chatTextField, 0, 1);
    rootpane.add(sendButton, 0, 1);

    return new Scene(rootpane, 400, 400);
}

    @Override
    public void stop() throws Exception {
        super.stop();
        threads.forEach(Thread::interrupt);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
