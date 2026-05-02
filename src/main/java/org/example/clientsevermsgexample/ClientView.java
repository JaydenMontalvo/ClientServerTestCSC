package org.example.clientsevermsgexample;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.net.URL;
import java.util.ResourceBundle;

public class ClientView implements Initializable {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private DataOutputStream dos;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage());
        new Thread(this::connectToServer).start();
    }

    private void connectToServer() {
        try {
            addMessage("Connecting to User 2...");
            Socket socket = new Socket("localhost", 1234);
            addMessage("Connected! You can now chat.");

            dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            while (true) {
                String msg = dis.readUTF();
                addMessage("User 2: " + msg);
            }
        } catch (IOException e) {
            addMessage("Could not connect. Make sure User 2 (Server) is open first.");
        }
    }

    private void sendMessage() {
        if (dos == null) {
            addMessage("Not connected yet.");
            return;
        }
        String msg = tf_message.getText().trim();
        if (msg.isEmpty()) return;
        try {
            dos.writeUTF(msg);
            addMessage("You: " + msg);
            tf_message.clear();
        } catch (IOException e) {
            addMessage("Error sending message.");
        }
    }

    private void addMessage(String msg) {
        javafx.application.Platform.runLater(() -> {
            Label label = new Label(msg);
            label.setWrapText(true);
            label.setMaxWidth(380);
            label.setStyle("-fx-padding: 4;");
            vbox_messages.getChildren().add(label);
            sp_main.setVvalue(1.0);
        });
    }
}
