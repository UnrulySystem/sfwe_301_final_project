package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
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

        // Application will always start on the login screen
        defineLoginPage();
        window.show();
    }

    public static void defineLoginPage() {
        username = ""; userrole = "";

        // loginPage definition
        VBox loginLayout;
        TextField usernameField, passwordField;
        Label usernameLabel, passwordLabel, loginResult;
        Insets loginLayoutPadding;
        Button loginButton;

        loginLayout = new VBox();
        loginLayoutPadding = new Insets(20, 10, 20, 10);
        loginLayout.setPadding(loginLayoutPadding);

        usernameField = new TextField();
        usernameLabel = new Label("Username");
        passwordField = new TextField();
        passwordLabel = new Label("Password");
        loginResult = new Label("Login Status");
        loginButton = new Button("Login");
        loginButton.setOnAction(e -> {
            // Required command and expected input
            clientOutput.println("requestLogin");
            clientOutput.println(usernameField.getText());
            clientOutput.println(passwordField.getText());

            // Must get all output
            try {
                if (Database.getNumericMessage(serverInput) != 1) {
                    username = "";
                    userrole = serverInput.readLine();
                    loginResult.setText("Incorrect Username/Password!");
                    return;
                }
                username = usernameField.getText();
                userrole = serverInput.readLine();
                if (userrole.equals("Student")) {
                    defineStudentPage();
                } else if (userrole.equals("Provider")) {
                    defineProviderPage();
                } else if (userrole.equals("Reviewer")) {
                    defineReviewPage();
                }
                else {
                    loginResult.setText("Unknown User Role!");
                }
            } catch (IOException excep) {}

        });

        loginLayout.getChildren().add(usernameLabel);
        loginLayout.getChildren().add(usernameField);
        loginLayout.getChildren().add(passwordLabel);
        loginLayout.getChildren().add(passwordField);
        loginLayout.getChildren().add(loginResult);
        loginLayout.getChildren().add(loginButton);
        loginPage = new Scene(loginLayout, 800,800);
        window.setTitle("Login");
        window.setScene(loginPage);
    }

    private static void defineStudentPage() {
        // studentPage definition
        VBox scholarshipSearchLayout, supportLayout;
        HBox rootLayout;
        Insets rootPadding;

        rootLayout = new HBox();
        rootPadding = new Insets(10, 10, 10, 10);
        rootLayout.setPadding(rootPadding);

        scholarshipSearchLayout = Student.defineScholarshipInterface(serverInput, clientOutput);
        supportLayout = UniversalUser.defineSupportFeatures(serverInput, clientOutput);

        rootLayout.getChildren().addAll(scholarshipSearchLayout, supportLayout);
        studentPage = new Scene(rootLayout, 800,800);
        window.setTitle("Student Portal");
        window.setScene(studentPage);
    }



    private static void defineProviderPage() {
        VBox supportLayout, scholarshipGenerateLayout;
        HBox rootLayout;
        Insets rootPadding;

        rootLayout = new HBox();
        rootPadding = new Insets(10, 10, 10, 10);
        rootLayout.setPadding(rootPadding);

        scholarshipGenerateLayout = Provider.defineScholarshipGenerate(serverInput, clientOutput);
        supportLayout = UniversalUser.defineSupportFeatures(serverInput, clientOutput);

        rootLayout.getChildren().addAll(scholarshipGenerateLayout, supportLayout);

        providerPage = new Scene(rootLayout, 800,800);
        window.setTitle("Provider Portal");
        window.setScene(providerPage);
    }
    private static void defineReviewPage() {
        VBox supportLayout, scholarshipReviewLayout;
        HBox rootLayout;
        Insets rootPadding;

        rootLayout = new HBox();
        rootPadding = new Insets(10, 10, 10, 10);
        rootLayout.setPadding(rootPadding);

        scholarshipReviewLayout = Reviewer.defineScholarshipReview(serverInput, clientOutput);
        supportLayout = UniversalUser.defineSupportFeatures(serverInput, clientOutput);

        rootLayout.getChildren().addAll(scholarshipReviewLayout, supportLayout);

        providerPage = new Scene(rootLayout, 800,800);
        window.setTitle("Reviewer Portal");
        window.setScene(providerPage);
    }


    public static void applyForScholarship(String scholarTitle,String scholarCreator) {
        // Required command and expected input
        clientOutput.println(Database.SUBMITSCHOLARSHIP);
        clientOutput.println(username);
        clientOutput.println(scholarTitle);
        clientOutput.println(scholarCreator);
    }

    public static String getUsername() {
        return username;
    }
}
