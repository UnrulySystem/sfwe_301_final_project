package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class ApplicationIcon extends VBox {

    public ApplicationIcon(ApplicationDisplay parent, String studentName,
                           String scholarTitle,
                           String scholarCreator,  BufferedReader serverInput,
                           PrintWriter clientOutput) {
        Label applicationLabel, scholarshipDetails;
        Slider ratingScale; Button rateButton;

        super();

        Insets padding = new Insets(10,10,10,10);
        this.setPadding(padding);

        applicationLabel = new Label("Applicant: " + studentName);
        scholarshipDetails = new Label(scholarTitle + " by " + scholarCreator);
        ratingScale = new Slider(0, 5, 3);
        ratingScale.setMajorTickUnit(1);
        ratingScale.setMinorTickCount(0);
        ratingScale.setShowTickLabels(true);
        ratingScale.setShowTickMarks(true);
        ratingScale.setSnapToTicks(true);

        rateButton = new Button("Submit Rating");
        rateButton.setOnAction(_-> {
            clientOutput.println(Database.REVIEWAPPLICATION);
            clientOutput.println(studentName);
            clientOutput.println(scholarTitle);
            clientOutput.println(scholarCreator);
            clientOutput.println("#"+(int) ratingScale.getValue());

            try {
                if (Database.getNumericMessage(serverInput) == 1) {
                    parent.removeApplication(this);
                }
            } catch (IOException e) {}
        });

        this.getChildren().addAll(
                applicationLabel, scholarshipDetails,
                ratingScale, rateButton
        );
    }
}
