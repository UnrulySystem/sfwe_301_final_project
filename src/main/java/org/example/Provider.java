package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class Provider {

    public static VBox defineScholarshipGenerate(BufferedReader serverInput, PrintWriter clientOutput) {
        VBox scholarshipGenLayout;
        Label scholarshipTitleLabel, scholarshipTypeLabel, scholarshipDescriptionLabel;
        Label scholarshipGenerationResult;
        TextField scholarshipTitleField, scholarshipTypeField, scholarshipDescriptionField;
        Button generateScholarshipButton;
        Insets padding;

        scholarshipGenLayout = new VBox();
        padding = new Insets(10, 10, 10, 10);
        scholarshipGenLayout.setPadding(padding);

        scholarshipGenerationResult = new Label("No Scholarship Generated");
        scholarshipTitleLabel = new Label("Scholarship Title");
        scholarshipTypeLabel = new Label("Scholarship Type");
        scholarshipDescriptionLabel = new Label("Scholarship Description");

        scholarshipTitleField = new TextField();
        scholarshipTypeField = new TextField();
        scholarshipDescriptionField = new TextField();

        generateScholarshipButton = new Button("Generate Scholarship");
        generateScholarshipButton.setOnAction(generate ->{
            if (scholarshipTitleField.getText().isBlank() ||
                scholarshipTypeField.getText().isBlank() ||
                scholarshipDescriptionField.getText().isBlank()) {

                scholarshipGenerationResult.setText("All fields must be filled!");
            }

            clientOutput.println(Database.GENERATESCHOLARSHIP);
            clientOutput.println(scholarshipTitleField.getText());
            clientOutput.println(Client.getUsername());
            clientOutput.println(scholarshipTypeField.getText());
            clientOutput.println(scholarshipDescriptionField.getText());
            try {
                scholarshipGenerationResult.setText(serverInput.readLine());
            } catch (IOException e) {
                scholarshipGenerationResult.setText("Failure to verify scholarship generation");
            }
        });

        scholarshipGenLayout.getChildren().addAll(
                scholarshipTitleLabel, scholarshipTitleField,
                scholarshipTypeLabel, scholarshipTypeField,
                scholarshipDescriptionLabel, scholarshipDescriptionField,
                scholarshipGenerationResult, generateScholarshipButton
        );

        return scholarshipGenLayout;
    }
}
