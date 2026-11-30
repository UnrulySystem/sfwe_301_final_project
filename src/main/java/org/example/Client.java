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
import javafx.scene.layout.*;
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

        // Generate the required scenes for application
        defineLoginPage();
        defineStudentPage();
        defineProviderPage();
        defineReviewPage();

        // reviewerPage definition
        // providerPage definition

        // Application will always start on the login screen
        window.setTitle("Login");
        window.setScene(loginPage);
        window.show();
    }

    private static void defineLoginPage() {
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
                window.setTitle("Student Portal");
                window.setScene(studentPage);
            } catch (IOException excep) {}

        });

        loginLayout.getChildren().add(usernameLabel);
        loginLayout.getChildren().add(usernameField);
        loginLayout.getChildren().add(passwordLabel);
        loginLayout.getChildren().add(passwordField);
        loginLayout.getChildren().add(loginButton);
        loginPage = new Scene(loginLayout, 800,800);
    }
    private static void defineStudentPage() {
        // studentPage definition
        VBox notificationLayout, scholarshipLayout,
                scholarshipSearchLayout;
        HBox yearFilterOptionLayout;
        TextField scholarshipSearchBar, helpTicketMessenger;
        Label helpTicketLabel, scholarshipSearchLabel;
        Insets loginLayoutPadding;
        RadioButton freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton;

        // Only one instance of the button exist
        Button studentLogoutButton, studentSubmitHelpTicketButton, studentSearchButton;

        Button studentSubmitScholarshipButton; // More than one apply button can exist

        // Setup filter options that the student can search via title
        scholarshipSearchLayout = new VBox();
        scholarshipSearchLabel =  new Label("Search bar");
        scholarshipSearchBar = new TextField();

        // Setup filter options for which years can apply
        yearFilterOptionLayout = new HBox();
        freshmanFilterButton = new RadioButton("Freshman");
        sophomoreFilterButton = new RadioButton("Sophomore");
        juniorFilterButton = new RadioButton("Junior");
        seniorFilterButton = new RadioButton("Senior");
        // Initial request gets every available scholarship so ensure correct initial filters
        freshmanFilterButton.setSelected(true);
        sophomoreFilterButton.setSelected(true);
        juniorFilterButton.setSelected(true);
        seniorFilterButton.setSelected(true);
        yearFilterOptionLayout.getChildren().addAll(
                freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton
        );

        scholarshipSearchLayout.getChildren().addAll(
                scholarshipSearchLabel, scholarshipSearchBar,
                yearFilterOptionLayout
        ); // END setup filter options

        studentLogoutButton = new Button("Logout");
        studentLogoutButton.setOnAction(logout -> {
            // We no longer know who the user might be
            username = "";userrole = "";

            window.setTitle("Login");
            window.setScene(loginPage);
        });

        studentSearchButton = new Button("Search");
        studentSearchButton.setOnAction(search ->{
            // Required command and expected input
            clientOutput.println(Database.REQUESTSCHOLARSHIP);
            clientOutput.println(username);
            clientOutput.println(scholarshipSearchBar.getText());
            clientOutput.println("#"+freshmanFilterButton.isSelected());
        });

        studentSubmitHelpTicketButton =  new Button("Submit Ticket");
        studentSubmitHelpTicketButton.setOnAction(ticket ->{
            // Required command and expected input
            clientOutput.println(Database.GENERATEHELPTICKET);
            clientOutput.println(username);
            clientOutput.println(helpTicketMessenger.getText());

            try {
                serverInput.readLine();
            } catch (IOException excep) {}
        });
    }
    private static void defineProviderPage() {}
    private static void defineReviewPage() {}
}
