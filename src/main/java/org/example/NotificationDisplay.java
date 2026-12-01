package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;


import java.io.BufferedReader;
import java.io.PrintWriter;

public class NotificationDisplay extends ScrollPane {
    private static VBox innerlayer;
    public NotificationDisplay(BufferedReader serverInput, PrintWriter clientOutput) {
        super();
        innerlayer = new VBox();
        this.setHbarPolicy(ScrollBarPolicy.NEVER);
        this.setVbarPolicy(ScrollBarPolicy.AS_NEEDED);

        Insets padding;
        Label message;

        padding = new Insets(5, 5, 5, 5);
        innerlayer.setPadding(padding);

        try {
            clientOutput.println(Database.REQUESTNOTIFICATIONS);
            clientOutput.println(Client.getUsername());
            while (Database.getNumericMessage(serverInput) == 1) {
                message = new Label(serverInput.readLine());
                innerlayer.getChildren().add(message);
            }
        } catch (Exception e) {}
        this.setContent(innerlayer);
    }
}
