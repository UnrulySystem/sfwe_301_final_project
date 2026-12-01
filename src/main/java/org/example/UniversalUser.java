package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;

public class UniversalUser {

    public static VBox defineSupportFeatures(BufferedReader serverInput, PrintWriter clientOutput) {
        VBox supportLayout, helpTicketLayout;
        NotificationDisplay notificationDisplay;
        Insets supportPadding;

        supportLayout = new VBox();
        supportPadding = new Insets(10, 5, 10, 5);
        supportLayout.setPadding(supportPadding);

        notificationDisplay = new NotificationDisplay(serverInput, clientOutput);
        helpTicketLayout = defineHelpTicketSupport(serverInput, clientOutput);

        Button logoutButton;

        logoutButton = new Button("Logout");
        logoutButton.setOnAction(logout -> {
            Client.defineLoginPage();
        });

        supportLayout.getChildren().addAll(notificationDisplay, helpTicketLayout, logoutButton);

        return supportLayout;
    }


    /*
     * Defines a simple help ticket group that allows for a user to
     * submit help tickets to a sql database
     */
    private static VBox defineHelpTicketSupport(BufferedReader serverInput, PrintWriter clientOutput) {
        VBox helpTicketLayout;
        Label helpTicketLabel, helpTicketResult;
        TextField helpTicketMessenger;
        Button studentSubmitHelpTicketButton;

        helpTicketLayout = new VBox();
        helpTicketLabel = new Label("Help Ticket Request");
        helpTicketMessenger = new TextField();
        helpTicketResult = new Label("Result: NA");

        studentSubmitHelpTicketButton =  new Button("Submit Ticket");
        studentSubmitHelpTicketButton.setOnAction(ticket ->{
            // No commas are allows to be added to the database
            if (helpTicketMessenger.getText().indexOf(',') != -1) {
                helpTicketResult.setText("Result: Not sent due to commas!");
                return;
            }

            // Required command and expected input
            clientOutput.println(Database.GENERATEHELPTICKET);
            clientOutput.println(Client.getUsername());
            clientOutput.println(helpTicketMessenger.getText());

            try {
                if (Database.getNumericMessage(serverInput) == 1) {
                    helpTicketResult.setText("Result: Ticket Sent!");
                } else {
                    helpTicketResult.setText("Result: Failed to send ticket!");
                }
            } catch (IOException excep) {
                helpTicketResult.setText("Result: Failed to send ticket!");
            }
        });

        helpTicketLayout.getChildren().addAll(
                helpTicketLabel, helpTicketMessenger,
                helpTicketResult, studentSubmitHelpTicketButton
        );

        return helpTicketLayout;
    }
}
