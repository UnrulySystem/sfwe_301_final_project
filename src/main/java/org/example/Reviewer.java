package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class Reviewer {

    public static VBox defineScholarshipReview(BufferedReader serverInput, PrintWriter clientOutput) {
        VBox reviewLayout;
        ApplicationDisplay applicationDisplay;
        Insets padding;

        reviewLayout = new VBox();
        padding = new Insets(10,10,10,10);
        reviewLayout.setPadding(padding);
        applicationDisplay = new ApplicationDisplay(serverInput, clientOutput);
        try {
            clientOutput.println(Database.REQUESTAPPLICATIONS);

            while (Database.getNumericMessage(serverInput) == 1) {
                applicationDisplay.addApplication(
                        serverInput.readLine(), serverInput.readLine(),
                        serverInput.readLine()
                );
            }
        } catch (IOException e) {}

        reviewLayout.getChildren().add(applicationDisplay);
        return reviewLayout;
    }
}
