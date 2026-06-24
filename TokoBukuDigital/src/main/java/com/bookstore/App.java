package com.bookstore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("/com/bookstore/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 700);

        scene.getStylesheets().add(App.class.getResource("/com/bookstore/style.css").toExternalForm());

        stage.setTitle("Toko Buku Digital");
        stage.setScene(scene);
        stage.setMinWidth(1100);
        stage.setMinHeight(650);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}