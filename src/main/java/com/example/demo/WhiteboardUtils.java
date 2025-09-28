package com.example.demo;

//WhiteboardUtils.java
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public class WhiteboardUtils {

    public static void clearCanvas(GraphicsContext gc, double width, double height) {
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);
    }

    public static void drawSnapshot(Canvas canvas, WritableImage snapshot) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        clearCanvas(gc, canvas.getWidth(), canvas.getHeight());
        gc.drawImage(snapshot, 0, 0);
    }
}

