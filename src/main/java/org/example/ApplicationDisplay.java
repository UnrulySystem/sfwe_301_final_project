package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;


import java.io.BufferedReader;
import java.io.PrintWriter;

public class ApplicationDisplay extends ScrollPane {
    private final VBox innerLayout;
    private final BufferedReader serverInput;
    private final PrintWriter clientOutput;

    public ApplicationDisplay(BufferedReader serverInput, PrintWriter clientOutput) {
        innerLayout = new VBox();
        Insets padding = new Insets(10,10,10,10);
        innerLayout.setPadding(padding);
        this.serverInput = serverInput;
        this.clientOutput = clientOutput;
        this.setContent(innerLayout);
    }

    public void addApplication(String studentName, String scholarTitle, String scholarCreator) {
        ApplicationIcon curIcon;

        curIcon = new ApplicationIcon(
                this, studentName, scholarTitle, scholarCreator,
                serverInput, clientOutput
        );
        innerLayout.getChildren().add(curIcon);
    }

    public void removeApplication(ApplicationIcon curIcon) {
        innerLayout.getChildren().remove(curIcon);
    }
}
