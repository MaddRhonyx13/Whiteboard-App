package com.example.demo;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class WhiteboardCanvas extends Canvas {
    private final GraphicsContext gc;

    public WhiteboardCanvas(double width, double height){
        super(width, height);
        gc = getGraphicsContext2D();
        clearCanvas();
    }

    public GraphicsContext getGc(){
        return gc;
    }

    public void clearCanvas(){
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, getWidth(), getHeight());
    }
}
