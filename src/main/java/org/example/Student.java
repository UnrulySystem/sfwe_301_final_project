package org.example;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class Student {
    public static VBox defineScholarshipInterface(BufferedReader serverInput, PrintWriter clientOutput) {
        ScholarshipDisplay scholarshipPortal;
        VBox scholarshipSearchLayout; HBox yearFilterOptionLayout;
        TextField scholarshipSearchBar;
        RadioButton freshmanFilterButton, sophomoreFilterButton,
                juniorFilterButton, seniorFilterButton;
        Label scholarshipSearchLabel;
        Button studentSearchButton;

        scholarshipPortal = new ScholarshipDisplay();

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

        studentSearchButton = new Button("Search");
        studentSearchButton.setOnAction(search ->{
            // Required command and expected input
            clientOutput.println(Database.REQUESTSCHOLARSHIP);
            clientOutput.println(Client.getUsername());
            clientOutput.println(scholarshipSearchBar.getText());
            clientOutput.println("#"+Database.boolToInt(freshmanFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(sophomoreFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(juniorFilterButton.isSelected()));
            clientOutput.println("#"+Database.boolToInt(seniorFilterButton.isSelected()));

            // Remove all scholarships for fresh search
            scholarshipPortal.clearScholarships();
            try {
                while (Database.getNumericMessage(serverInput) == 1) {
                    scholarshipPortal.addScholarship(
                            serverInput.readLine(), serverInput.readLine(),
                            serverInput.readLine(), serverInput.readLine(),
                            Database.getNumericMessage(serverInput) == 1
                    );
                }
            } catch (IOException e) {}
        });

        scholarshipSearchLayout.getChildren().addAll(
                scholarshipSearchLabel, scholarshipSearchBar,
                yearFilterOptionLayout, studentSearchButton,
                scholarshipPortal
        );

        return scholarshipSearchLayout;
    }
}
