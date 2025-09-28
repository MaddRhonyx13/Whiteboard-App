package com.example.demo;

import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;

class DraggableUtil {
    private static class Delta {
        double x, y;
    }

    public static void makeDraggable(Node node){
        final Delta dragDelta = new Delta();
        node.setOnMousePressed(e -> {
            dragDelta.x = node.getLayoutX() - e.getSceneX();
            dragDelta.y = node.getLayoutY() - e.getSceneY();
            node.toFront();
        });
        node.setOnMouseDragged(e -> {
            node.setLayoutX(e.getSceneX() + dragDelta.x);
            node.setLayoutY(e.getSceneY() + dragDelta.y);
        });
    }

    public static void makeDraggableResizable(ImageView iv){
        makeDraggable(iv);

        iv.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2){
                iv.setFitWidth(iv.getFitWidth() * 1.25);
            }
            if (e.getButton() == MouseButton.SECONDARY){
                ((Pane) iv.getParent()).getChildren().remove(iv);
            }
        });
    }
}
