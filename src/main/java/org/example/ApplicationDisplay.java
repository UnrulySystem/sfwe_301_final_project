package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;


import java.io.BufferedReader;
import java.io.PrintWriter;

public class ApplicationDisplay extends ScrollPane {
    private final VBox innerLayout;
    private final Insets padding;
    private BufferedReader serverInput;
    private PrintWriter clientOutput;

    public ApplicationDisplay(BufferedReader serverInput, PrintWriter clientOutput) {
        innerLayout = new VBox();
        padding = new Insets(10,10,10,10);
        innerLayout.setPadding(padding);
        this.serverInput = serverInput;
        this.clientOutput = clientOutput;
        this.setContent(innerLayout);
    }

    public void addApplication(String scholarTitle, String scholarCreator, String studentName) {
        ApplicationIcon curIcon;

        curIcon = new ApplicationIcon(
                this, scholarTitle, scholarCreator, studentName,
                serverInput, clientOutput
        );
        innerLayout.getChildren().add(curIcon);
    }

    public void removeApplication(ApplicationIcon curIcon) {
        innerLayout.getChildren().remove(curIcon);
    }
}
