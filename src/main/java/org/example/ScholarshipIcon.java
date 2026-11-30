package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class ScholarshipIcon extends VBox {
    private ScholarshipDisplay parent;
    private String title, creator, type, descript;
    private final Insets padding;

    public ScholarshipIcon(ScholarshipDisplay parent, String title,String creator, String type, String descript) {
        super();
        padding = new Insets(20, 5, 20, 5);
        this.setPadding(padding);

        this.parent = parent;
        this.title = title; this.creator = creator;
        this.type = type; this.descript = descript;

        Label scholarTitle = new Label(title);
        Label scholarType = new Label(type);
        Label scholarDescript = new Label(descript);
        this.getChildren().addAll(scholarTitle, scholarType, scholarDescript);
    }

    public void enableApply() {
        Button applicationButton = new Button("Apply!");
        applicationButton.setOnAction(apply ->{
            Client.applyForScholarship(this.title, this.creator);
            this.parent.removeScholarship(this);
        });
        this.getChildren().add(applicationButton);

    }
}
