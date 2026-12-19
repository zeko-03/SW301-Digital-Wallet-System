package com.team122.digitalwallet;

import com.team122.digitalwallet.database.DatabaseInitializer;
import com.team122.digitalwallet.ui.MainLayout;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class Application extends javafx.application.Application {

    @Override
    public void start(Stage stage) throws Exception {

        DatabaseInitializer initializer = new DatabaseInitializer();
        initializer.initialize();

        MainLayout mainLayout = new MainLayout();

        Scene scene = new Scene(mainLayout, 1000, 650);

        stage.setTitle("Digital Wallet System");
        stage.setMinWidth(800);
        stage.setMinHeight(550);
        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
