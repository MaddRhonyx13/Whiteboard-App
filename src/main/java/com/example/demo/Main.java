package com.example.demo;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage){
        new WhiteboardApp().start(primaryStage);
    }
    HostServices hostServices = getHostServices();

    public static void main(String[] args){
        launch(args);
    }
}
