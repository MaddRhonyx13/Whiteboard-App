package com.example.demo;

import javafx.application.HostServices;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.MalformedURLException;
import java.util.Optional;

import static com.example.demo.DraggableUtil.makeDraggable;

public class MediaTools {
    public static void addImage(Pane canvasPane, javafx.stage.Stage stage){
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg","*.gif"));
        File file = chooser.showOpenDialog(stage);
        if (file != null){
            try {
                String url = file.toURI().toURL().toString();
                javafx.scene.image.Image img  = new javafx.scene.image.Image(url);
                javafx.scene.image.ImageView iv  = new javafx.scene.image.ImageView(img);
                iv.setPreserveRatio(true);
                iv.setFitWidth(Math.min(400, img.getWidth()));
                iv.setLayoutX(100);
                iv.setLayoutY(100);
                DraggableUtil.makeDraggableResizable(iv);
                canvasPane.getChildren().add(iv);
            }
            catch (MalformedURLException e){
                e.printStackTrace();
            }
        }
    }

    public static void addVideo(Pane canvasPane, javafx.stage.Stage stage){
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Videos", "*.mp4", "*.m4v", "*.mov"));
        File file = chooser.showOpenDialog(stage);
        if (file != null){
            try{
                String url = file.toURI().toURL().toString();
                Media media = new Media(url);
                MediaPlayer player = new MediaPlayer(media);
                MediaView mv = new MediaView(player);
                mv.setFitWidth(320);
                mv.setPreserveRatio(true);
                mv.setLayoutX(120);
                mv.setLayoutY(120);

                HBox controls = new HBox(6);
                Button play = new Button("Play");
                Button pause = new Button("Pause");
                controls.getChildren().addAll(play, pause);
                controls.setLayoutX(120);
                controls.setLayoutY(160 + mv.getFitHeight());

                play.setOnAction(a -> player.play());
                pause.setOnAction(a -> player.pause());

                makeDraggable(mv);
                canvasPane.getChildren().addAll(mv, controls);
            }
            catch (MalformedURLException e){
                e.printStackTrace();
            }
        }
    }
    public static void addAud(Pane canvasPane, javafx.stage.Stage stage){
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a"));
        File file = chooser.showOpenDialog(stage);
        if (file != null){
            try{
                String url = file.toURI().toURL().toString();
                Media media = new Media(url);
                MediaPlayer player = new MediaPlayer(media);

                HBox controls = new HBox(6);
                Button play = new Button("Play");
                Button pause = new Button("Pause");

                play.setOnAction(a -> player.play());
                pause.setOnAction(a -> player.pause());

                controls.getChildren().addAll(play, pause);
                controls.setLayoutX(150);
                controls.setLayoutY(150);

                makeDraggable(controls);
                canvasPane.getChildren().addAll(controls);
            }
            catch (MalformedURLException e){
                e.printStackTrace();
            }
        }
    }
    public static void addDoc(Pane canvasPane, javafx.stage.Stage stage){
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx", "*.txt"));
        File file = chooser.showOpenDialog(stage);
        if (file != null){
            Label docLabel = new Label("Label: " + file.getName());
            docLabel.setLayoutX(200);
            docLabel.setLayoutY(200);
            makeDraggable(docLabel);

            docLabel.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2){
                    hostServices().showDocument(file.toURI().toString());
                }
            });
            canvasPane.getChildren().add(docLabel);
        }
    }

    private static HostServices hostServices() {
        return null;
    }

    public static void addFile(Pane canvasPane, javafx.stage.Stage stage){
        FileChooser chooser = new FileChooser();
        File file = chooser.showOpenDialog(stage);

        if (file != null){
            Label fileLabel = new Label("File: " + file.getName());

            fileLabel.setLayoutX(200);
            fileLabel.setLayoutY(200);
            makeDraggable(fileLabel);

            fileLabel.setOnMouseClicked(ev -> {
                if (ev.getClickCount() == 2){
                    hostServices().showDocument(file.toURI().toString());
                }
            });
            canvasPane.getChildren().add(fileLabel);
        }
    }
    public static void addPoll(Pane canvasPane, javafx.stage.Stage stage){
        TextInputDialog questionDialog = new TextInputDialog();
        questionDialog.setHeaderText("Enter poll questions: ");
        Optional<String> questionResult = questionDialog.showAndWait();

        questionResult.ifPresent(question -> {
            VBox pollBox = new VBox(6);
            pollBox.setStyle("-fx-border-color: gray; -fx-padding: 8; -fx-background-color: #f9f9f9");
            Label qLabel = new Label("Poll: " + question);
            TextField option1 = new TextField("Option 1");
            TextField option2 = new TextField("Option 2");
            Button voteBtn = new Button("Vote");

            pollBox.getChildren().addAll(qLabel, option1, option2, voteBtn);
            pollBox.setLayoutX(250);
            pollBox.setLayoutY(250);

            makeDraggable(pollBox);
            canvasPane.getChildren().add(pollBox);
        });
    }
}
