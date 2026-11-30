package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Client extends Application {
    // Connection support to database
    private static final int PORT = 5000;
    private static final String LOCALIP = "127.0.0.1";
    private static Socket socket;

    // Information about the user
    private static String username;
    private static String userrole;

    // I/O for client
    private static BufferedReader serverInput;
    private static PrintWriter clientOutput;

    private static Stage window;
    private static Scene loginPage, studentPage, reviewerPage, providerPage;

    // These can change depending on which scholarship is pressed
    private static Scene applicationPage, reviewPage;

    public static void main(String[] args) throws IOException {
        // The Client has to connect to the database to be able to fully utilize the application
        socket = new Socket(LOCALIP, PORT);
        serverInput = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        clientOutput = new PrintWriter(socket.getOutputStream(), true);

        System.out.println("Successfully connected to client!");

        // The connection was made, launch the application
        launch(args);
    }

    public void start(Stage mainStage) {

        window = new Stage();

        // loginPage definition
        VBox loginLayout;
        TextField usernameField, passwordField;
        Label usernameLabel, passwordLabel;
        Insets loginLayoutPadding;
        Button loginButton;

        loginLayout = new VBox();
        loginLayoutPadding = new Insets(20, 10, 20, 10);
        loginLayout.setPadding(loginLayoutPadding);

        usernameField = new TextField();
        usernameLabel = new Label("Username");
        passwordField = new TextField();
        passwordLabel = new Label("Password");
        loginButton = new Button("Login");
        loginButton.setOnAction(e -> {
            // Required command and expected input
            clientOutput.println("requestLogin");
            clientOutput.println(usernameField.getText());
            clientOutput.println(passwordField.getText());

            // Must get all output
            try {
                if (Database.getNumericMessage(serverInput) == 1) {
                    username = usernameField.getText();
                }
                userrole = serverInput.readLine();
            } catch (IOException excep) {}

        });

        loginLayout.getChildren().add(usernameLabel);
        loginLayout.getChildren().add(usernameField);
        loginLayout.getChildren().add(passwordLabel);
        loginLayout.getChildren().add(passwordField);
        loginLayout.getChildren().add(loginButton);
        loginPage = new Scene(loginLayout, 800,800);
        window.setScene(loginPage);

        // studentPage definition
        VBox notificationLayout;
        TextField scholarshipSearchBar, helpTicketMessenger;
        Label helpTicketLabel, passwordLabel;
        Insets loginLayoutPadding;
        RadioButton freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton;
        Button studentLogout, studentSubmitHelpTicketButton;
        // reviewerPage definition
        // providerPage definition

        // Application will always start on the login screen
        window.setTitle("Login");
        window.setScene(loginPage);
        window.show();
    }
}
