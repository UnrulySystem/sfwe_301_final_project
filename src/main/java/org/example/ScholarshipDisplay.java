/*
 * ScholarshipDisplay
 * Aidan Gonzalez
 * SFWE 301, Fall 2026
 * The purpose of this class is to act as likely the only instance of
 * a custom component for JavaFX in this project. This is because this
 * class represents a list of scholarships that a student can apply to after
 * searching for scholarships
 */
package org.example;

import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.io.BufferedReader;

public class ScholarshipDisplay extends ScrollPane {
    private final VBox innerLayout;

    public ScholarshipDisplay() {
        super();
        innerLayout = new VBox();
        this.setContent(innerLayout);
    }

    public void addScholarship(String scholarTitle, String scholarCreator, String scholarType,
                               String scholarDescript, boolean canApply) {

        ScholarshipIcon curIcon = new ScholarshipIcon(
                this, scholarTitle, scholarCreator,
                scholarType, scholarDescript
        );
        if (canApply) {
            curIcon.enableApply();
        }
        innerLayout.getChildren().add(curIcon);
    }

    public void removeScholarship(ScholarshipIcon curIcon) {
        innerLayout.getChildren().remove(curIcon);
    }

    public void clearScholarships() {
        innerLayout.getChildren().clear();
    }
}
