package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class Provider {

    public static VBox defineScholarshipGenerate(BufferedReader serverInput, PrintWriter clientOutput) {
        VBox scholarshipGenLayout;
        HBox yearFilterOptionLayout;
        Label scholarshipTitleLabel, scholarshipTypeLabel, scholarshipDescriptionLabel;
        Label scholarshipGenerationResult;
        TextField scholarshipTitleField, scholarshipTypeField, scholarshipDescriptionField;
        RadioButton freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton;
        Button generateScholarshipButton;
        Insets padding;

        scholarshipGenLayout = new VBox();
        padding = new Insets(10, 10, 10, 10);
        scholarshipGenLayout.setPadding(padding);

        // Labels to help state functionality/results
        scholarshipGenerationResult = new Label("No Scholarship Generated");
        scholarshipTitleLabel = new Label("Scholarship Title");
        scholarshipTypeLabel = new Label("Scholarship Type");
        scholarshipDescriptionLabel = new Label("Scholarship Description");

        scholarshipTitleField = new TextField();
        scholarshipTypeField = new TextField();
        scholarshipDescriptionField = new TextField();

        // Setup filter options for which years can apply
        yearFilterOptionLayout = new HBox();
        freshmanFilterButton = new RadioButton("Freshman");
        sophomoreFilterButton = new RadioButton("Sophomore");
        juniorFilterButton = new RadioButton("Junior");
        seniorFilterButton = new RadioButton("Senior");

        freshmanFilterButton.setSelected(true);
        sophomoreFilterButton.setSelected(true);
        juniorFilterButton.setSelected(true);
        seniorFilterButton.setSelected(true);
        yearFilterOptionLayout.getChildren().addAll(
                freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton
        );

        generateScholarshipButton = new Button("Generate Scholarship");
        generateScholarshipButton.setOnAction(generate ->{
            // No fields are allowed to be blank
            if (scholarshipTitleField.getText().isBlank() ||
                scholarshipTypeField.getText().isBlank() ||
                scholarshipDescriptionField.getText().isBlank()) {

                scholarshipGenerationResult.setText("All fields must be filled!");
                return;
            }

            // No fields are allowed to have commas
            if (scholarshipTitleField.getText().indexOf(',') != -1 ||
                    scholarshipTypeField.getText().indexOf(',') != -1 ||
                    scholarshipDescriptionField.getText().indexOf(',') != -1) {

                scholarshipGenerationResult.setText("No fields can contain a comma!");
                return;
            }

            // At least one year must be able to apply
            if (!freshmanFilterButton.isSelected() && !sophomoreFilterButton.isSelected()
            && !juniorFilterButton.isSelected() && !seniorFilterButton.isSelected()) {
                scholarshipGenerationResult.setText("At least 1 year must be able to apply!");
                return;
            }

            clientOutput.println(Database.GENERATESCHOLARSHIP);
            clientOutput.println(scholarshipTitleField.getText());
            clientOutput.println(Client.getUsername());
            clientOutput.println(scholarshipTypeField.getText());
            clientOutput.println(scholarshipDescriptionField.getText());
            clientOutput.println("#"+Database.boolToInt(freshmanFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(sophomoreFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(juniorFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(seniorFilterButton.isSelected()));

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
                yearFilterOptionLayout,
                scholarshipGenerationResult, generateScholarshipButton
        );

        return scholarshipGenLayout;
    }
}
