package com.team122.digitalwallet.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class HomeView extends VBox {

    public HomeView() {

        setPadding(new Insets(30));
        setSpacing(15);
        setAlignment(Pos.TOP_LEFT);

        Label title = new Label("Welcome to Digital Wallet System");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label description = new Label(
                "Manage your wallet, transfer money and track transactions."
        );

        Label status = new Label("System is ready.");

        getChildren().addAll(title, description, status);
    }
}
