package com.team122.digitalwallet.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainLayout extends BorderPane {

    private final VBox navigation;
    private final StackPane contentArea;

    public MainLayout() {

        setPrefSize(1000, 650);

        Label title = new Label("Digital Wallet System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15));

        navigation = new VBox(10);
        navigation.setPadding(new Insets(15));
        navigation.setPrefWidth(190);
        navigation.setStyle("-fx-background-color: #eeeeee;");

        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));

        setTop(header);
        setLeft(navigation);
        setCenter(contentArea);

        addPage("Home", new HomeView());
    }

    public void addPage(String pageName, Node pageContent) {

        Button button = new Button(pageName);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(event -> showPage(pageContent));

        navigation.getChildren().add(button);

        if (contentArea.getChildren().isEmpty()) {
            showPage(pageContent);
        }
    }

    public void showPage(Node pageContent) {

        contentArea.getChildren().setAll(pageContent);
    }
}
