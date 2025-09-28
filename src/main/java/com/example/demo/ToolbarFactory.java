package com.example.demo;

//ToolBarFactory.java
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

public class ToolbarFactory {

    public static HBox createToolbar(
            Consumer<String> toolSetter,
            Consumer<Color> colorSetter,
            Runnable clearAction,
            Runnable saveAction,
            Runnable undoAction,
            Runnable redoAction
    ) {
        ToggleGroup tools = new ToggleGroup();

        ToggleButton drawBtn = new ToggleButton("Draw");
        ToggleButton lineBtn = new ToggleButton("Line");
        ToggleButton rectBtn = new ToggleButton("Rectangle");
        ToggleButton circleBtn = new ToggleButton("Circle");
        ToggleButton textBtn = new ToggleButton("Text");
        ToggleButton eraserBtn = new ToggleButton("Eraser");

        drawBtn.setToggleGroup(tools);
        lineBtn.setToggleGroup(tools);
        rectBtn.setToggleGroup(tools);
        circleBtn.setToggleGroup(tools);
        textBtn.setToggleGroup(tools);
        eraserBtn.setToggleGroup(tools);

        drawBtn.setSelected(true);

        drawBtn.setOnAction(e -> toolSetter.accept("DRAW"));
        lineBtn.setOnAction(e -> toolSetter.accept("LINE"));
        rectBtn.setOnAction(e -> toolSetter.accept("RECTANGLE"));
        circleBtn.setOnAction(e -> toolSetter.accept("CIRCLE"));
        textBtn.setOnAction(e -> toolSetter.accept("TEXT"));
        eraserBtn.setOnAction(e -> toolSetter.accept("ERASER"));

        ColorPicker colorPicker = new ColorPicker(Color.BLACK);
        colorPicker.setOnAction(e -> colorSetter.accept(colorPicker.getValue()));

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> clearAction.run());

        Button saveBtn = new Button("Save PNG");
        saveBtn.setOnAction(e -> saveAction.run());

        Button undoBtn = new Button("Undo");
        undoBtn.setOnAction(e -> undoAction.run());

        Button redoBtn = new Button("Redo");
        redoBtn.setOnAction(e -> redoAction.run());

        HBox toolbar = new HBox(10,
                drawBtn, lineBtn, rectBtn, circleBtn, textBtn, eraserBtn,
                new Separator(),
                new Label("Color:"), colorPicker,
                new Separator(),
                undoBtn, redoBtn, clearBtn, saveBtn
        );
        toolbar.setPadding(new Insets(10));

        return toolbar;
    }
}
