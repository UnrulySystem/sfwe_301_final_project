package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Client extends Application {
    // Connection support to database
    private static final int PORT = 5000;
    private static final String LOCALIP = "127.0.0.1";
    private static Socket socket;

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
        clientOutput.println("requestLogin");
        clientOutput.println("Aidan");
        clientOutput.println("cscM");

        System.out.println(serverInput.readLine());
        System.out.println(serverInput.readLine());
        // The connection was made, launch the application
        launch(args);
    }

    public void start(Stage mainStage) {
        window = new Stage();
        window.setTitle("Team 5 Front End Scholarship Application");

        // loginPage definition
        // studentPage definition
        // reviewerPage definition
        // providerPage definition

        window.show();
    }
}
