package com.example.demo;

import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Point2D;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.Cursor;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Stack;
import java.awt.Desktop;

public class WhiteboardApp extends Application {

    private GraphicsContext gc;
    private String currentTool = "DRAW";
    private Color currentColor = Color.BLACK;

    private final Stack<Image> undoStack = new Stack<>();
    private final Stack<Image> redoStack = new Stack<>();

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        Canvas canvas = new Canvas(900, 600);
        gc = canvas.getGraphicsContext2D();
        gc.setLineWidth(2);
        gc.setStroke(currentColor);

        Pane whiteboardArea = new Pane(canvas);
        whiteboardArea.setBackground(new Background(new BackgroundFill(Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
        whiteboardArea.setStyle("-fx-background-color: white; -fx-border-color: black;");
        root.setCenter(whiteboardArea);

        VBox leftTools = setupLeftPanel(canvas, whiteboardArea);
        VBox rightTools = setupRightPanel(primaryStage, whiteboardArea);

        root.setLeft(leftTools);
        root.setRight(rightTools);

        setupCanvasHandlers(canvas);

        HBox topBar = new HBox(15);
        topBar.getStyleClass().add("top-bar");

        Label title = new Label("🎨 Whiteboard App");

        Button boldBtn = new Button("B");
        boldBtn.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Button italicBtn = new Button("I");
        italicBtn.setStyle("-fx-font-style: italic; -fx-font-size: 14px;");
        Button underlineBtn = new Button("U");
        underlineBtn.setStyle("-fx-underline: true; -fx-font-size: 14px;");

        ToggleButton dragBtn = new ToggleButton("Drag");
        ToggleButton resizeBtn = new ToggleButton("Resize");

        ToggleGroup actionTools = new ToggleGroup();
        dragBtn.setToggleGroup(actionTools);
        resizeBtn.setToggleGroup(actionTools);

        ComboBox<Integer> fontSizeBox = new ComboBox<>();
        fontSizeBox.getItems().addAll(10, 12, 14, 16, 18, 24, 32);
        fontSizeBox.setValue(14);

        boldBtn.setOnAction(e -> System.out.println("Bold clicked"));
        italicBtn.setOnAction(e -> System.out.println("Italic clicked"));
        underlineBtn.setOnAction(e -> System.out.println("Underline clicked"));
        fontSizeBox.setOnAction(e -> System.out.println("Font size: " + fontSizeBox.getValue()));

        Button exportBtn = new Button("Export");
        Button aboutBtn = new Button("About");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(title, boldBtn, italicBtn, underlineBtn, fontSizeBox, dragBtn, resizeBtn, spacer, exportBtn, aboutBtn);
        root.setTop(topBar);


        enableDragAndResize(dragBtn, resizeBtn);
        Scene scene = new Scene(root, 1300, 700);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        primaryStage.setTitle("Whiteboard App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox setupLeftPanel(Canvas canvas, Pane whiteboardArea) {
        ToggleGroup toolsGroup = new ToggleGroup();

        RadioButton drawBtn = new RadioButton("Pen");
        RadioButton eraseBtn = new RadioButton("Eraser");
        RadioButton lineBtn = new RadioButton("Line");
        RadioButton rectBtn = new RadioButton("Rectangle");
        RadioButton circleBtn = new RadioButton("Circle");
        RadioButton textBtn = new RadioButton("Text");

        drawBtn.setToggleGroup(toolsGroup);
        eraseBtn.setToggleGroup(toolsGroup);
        lineBtn.setToggleGroup(toolsGroup);
        rectBtn.setToggleGroup(toolsGroup);
        circleBtn.setToggleGroup(toolsGroup);
        textBtn.setToggleGroup(toolsGroup);

        drawBtn.setSelected(true);

        toolsGroup.selectedToggleProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                currentTool = ((RadioButton) selected).getText().toUpperCase();
            }
        });

        ColorPicker colorPicker = new ColorPicker(Color.BLACK);
        colorPicker.setOnAction(e -> currentColor = colorPicker.getValue());

        ColorPicker bgPicker = new ColorPicker(Color.WHITE);
        bgPicker.setOnAction(e -> {
            whiteboardArea.setBackground(new Background(new BackgroundFill(bgPicker.getValue(), CornerRadii.EMPTY, Insets.EMPTY)));
        });

        Button undoBtn = new Button("Undo");
        undoBtn.setOnAction(e -> undo(canvas));

        Button redoBtn = new Button("Redo");
        redoBtn.setOnAction(e -> redo(canvas));

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> {
            gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
            saveState(canvas);
            whiteboardArea.getChildren().setAll(canvas);
        });

        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> saveCanvas(canvas, whiteboardArea));

        VBox leftPanel = new VBox(10, drawBtn, eraseBtn, lineBtn, rectBtn, circleBtn, textBtn,
                new Label("Pen Color:"), colorPicker,
                new Label("Background:"), bgPicker,
                undoBtn, redoBtn, clearBtn, saveBtn);
        leftPanel.setPadding(new Insets(10));
        leftPanel.getStyleClass().add("left-panel");
        leftPanel.setAlignment(Pos.TOP_LEFT);

        return leftPanel;
    }

    private VBox setupRightPanel(Stage stage, Pane whiteboardArea) {
        Button addImgBtn = new Button("Add Image");
        Button addVidBtn = new Button("Add Video");
        Button addAudioBtn = new Button("Add Audio");
        Button addDocBtn = new Button("Add Document");
        Button addFileBtn = new Button("Add File");
        Button addPollBtn = new Button("Add Poll");

        addImgBtn.setOnAction(e -> addImage(stage, whiteboardArea));
        addVidBtn.setOnAction(e -> addVideo(stage, whiteboardArea));
        addAudioBtn.setOnAction(e -> addAudio(stage, whiteboardArea));
        addDocBtn.setOnAction(e -> addDocument(stage, whiteboardArea));
        addFileBtn.setOnAction(e -> addFile(stage, whiteboardArea));
        addPollBtn.setOnAction(e -> addPoll(whiteboardArea));

        VBox rightPanel = new VBox(10, addImgBtn, addVidBtn, addAudioBtn, addDocBtn, addFileBtn, addPollBtn);
        rightPanel.setPadding(new Insets(10));
        rightPanel.getStyleClass().add("right-panel");
        rightPanel.setAlignment(Pos.TOP_RIGHT);

        rightPanel.getChildren().forEach(node -> {
            if (node instanceof Button btn){
                VBox.setVgrow(btn, Priority.ALWAYS);
            }
        });

        return rightPanel;
    }

    private void setupCanvasHandlers(Canvas canvas) {
        final double[] startX = new double[1];
        final double[] startY = new double[1];

        canvas.setOnMousePressed(e -> {
            if (currentTool.equals("PEN") || currentTool.equals("ERASER")) {
                gc.beginPath();
                gc.moveTo(e.getX(), e.getY());
                gc.stroke();
            } else if (currentTool.equals("TEXT")) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setHeaderText("Enter text:");
                dialog.showAndWait().ifPresent(text -> {
                    gc.setFill(currentColor);
                    gc.fillText(text, e.getX(), e.getY());
                    saveState(canvas);
                });
            } else {
                startX[0] = e.getX();
                startY[0] = e.getY();
            }
        });

        canvas.setOnMouseDragged(e -> {
            if (currentTool.equals("PEN")) {
                gc.setStroke(currentColor);
                gc.setLineWidth(2);
                gc.lineTo(e.getX(), e.getY());
                gc.stroke();
            } else if (currentTool.equals("ERASER")) {
                gc.clearRect(e.getX() - 10, e.getY() - 10, 20, 20);
            }
        });

        canvas.setOnMouseReleased(e -> {
            if (currentTool.equals("LINE")) {
                gc.setStroke(currentColor);
                gc.strokeLine(startX[0], startY[0], e.getX(), e.getY());
                saveState(canvas);
            } else if (currentTool.equals("RECTANGLE")) {
                gc.setStroke(currentColor);
                gc.strokeRect(Math.min(startX[0], e.getX()), Math.min(startY[0], e.getY()),
                        Math.abs(e.getX() - startX[0]), Math.abs(e.getY() - startY[0]));
                saveState(canvas);
            } else if (currentTool.equals("CIRCLE")) {
                double radius = Math.sqrt(Math.pow(e.getX() - startX[0], 2) + Math.pow(e.getY() - startY[0], 2));
                gc.setStroke(currentColor);
                gc.strokeOval(startX[0] - radius, startY[0] - radius, radius * 2, radius * 2);
                saveState(canvas);
            }
        });
    }

    private void saveState(Canvas canvas) {
        WritableImage snapshot = new WritableImage((int) canvas.getWidth(), (int) canvas.getHeight());
        canvas.snapshot(new SnapshotParameters(), snapshot);
        undoStack.push(snapshot);
        redoStack.clear();
    }

    private void undo(Canvas canvas) {
        if (!undoStack.isEmpty()) {
            Image last = undoStack.pop();
            redoStack.push(last);
            if (!undoStack.isEmpty()) {
                gc.drawImage(undoStack.peek(), 0, 0);
            }
        }
    }

    private void redo(Canvas canvas) {
        if (!redoStack.isEmpty()) {
            Image redoImg = redoStack.pop();
            gc.drawImage(redoImg, 0, 0);
            undoStack.push(redoImg);
        }
    }

    private void saveCanvas(Canvas canvas, Pane whiteboardArea) {
        WritableImage snapshot = whiteboardArea.snapshot(new SnapshotParameters(), null);
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image", "*.png"));
        File out = fc.showSaveDialog(null);
        if (out != null) {
            try {
                ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", out);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean dragMode = false;
    private boolean resizeMode = false;

    private void enableDragAndResize(ToggleButton dragBtn, ToggleButton resizeBtn){
        dragBtn.setOnAction(e -> {
            dragMode = dragBtn.isSelected();
            resizeMode = false;
            resizeBtn.setSelected(false);
        });
        resizeBtn.setOnAction(e -> {
            resizeMode = resizeBtn.isSelected();
            dragMode = false;
            dragBtn.setSelected(false);
        });
    }

    private void makeDraggable(Node node) {
        final double[] offsetX = new double[1];
        final double[] offsetY = new double[1];

        node.setOnMousePressed(e -> {
            Parent parent = node.getParent();
            if (parent != null) {
                Point2D local = parent.sceneToLocal(e.getSceneX(), e.getSceneY());
                offsetX[0] = local.getX() - node.getLayoutX();
                offsetY[0] = local.getY() - node.getLayoutY();
            } else {
                offsetX[0] = e.getX();
                offsetY[0] = e.getY();
            }

            if (dragMode) node.setCursor(Cursor.MOVE);
            else if (resizeMode) node.setCursor(Cursor.SE_RESIZE);
            else node.setCursor(Cursor.HAND);

            e.consume();
        });

        node.setOnMouseDragged(e -> {
            Parent parent = node.getParent();
            if (parent == null) return;

            Point2D local = parent.sceneToLocal(e.getSceneX(), e.getSceneY());
            double localX = local.getX();
            double localY = local.getY();

            if (dragMode) {
                node.setLayoutX(localX - offsetX[0]);
                node.setLayoutY(localY - offsetY[0]);
            } else if (resizeMode) {
                if (node instanceof ImageView iv) {
                    double newWidth = Math.max(50, localX - node.getLayoutX());
                    iv.setFitWidth(newWidth);
                } else if (node instanceof MediaView mv) {
                    double newWidth = Math.max(100, localX - node.getLayoutX());
                    mv.setFitWidth(newWidth);
                } else if (node instanceof Label lbl) {
                    double newScaleX = Math.max(0.5, (localX - node.getLayoutX()) / 100.0);
                    double newScaleY = Math.max(0.5, (localY - node.getLayoutY()) / 30.0);
                    lbl.setScaleX(newScaleX);
                    lbl.setScaleY(newScaleY);
                } else {
                    node.setLayoutX(localX - offsetX[0]);
                    node.setLayoutY(localY - offsetY[0]);
                }
            }

            e.consume();
        });

        node.setOnMouseReleased(e -> {
            node.setCursor(Cursor.DEFAULT);
        });

        node.setOnMouseEntered(e -> {
            if (dragMode) node.setCursor(Cursor.MOVE);
            else if (resizeMode) node.setCursor(Cursor.SE_RESIZE);
            else node.setCursor(Cursor.HAND);
        });

        node.setOnMouseExited(e -> node.setCursor(Cursor.DEFAULT));
    }

    private void addImage(Stage stage, Pane whiteboardArea) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            try {
                Image img = new Image(file.toURI().toURL().toString());
                ImageView iv = new ImageView(img);
                iv.setFitWidth(300);
                iv.setPreserveRatio(true);
                iv.setLayoutX(100);
                iv.setLayoutY(100);
                makeDraggable(iv);
                whiteboardArea.getChildren().add(iv);
            } catch (MalformedURLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void addVideo(Stage stage, Pane whiteboardArea) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Video Files", "*.mp4", "*.m4v", "*.mov"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            try {
                Media media = new Media(file.toURI().toURL().toString());
                MediaPlayer player = new MediaPlayer(media);
                MediaView mv = new MediaView(player);
                mv.setFitWidth(400);
                mv.setPreserveRatio(true);
                mv.setLayoutX(120);
                mv.setLayoutY(120);

                Button playBtn = new Button("▶");
                Button pauseBtn = new Button("⏸");
                playBtn.setOnAction(ev -> player.play());
                pauseBtn.setOnAction(ev -> player.pause());

                Slider volumeSlider = new Slider(0, 1, .5);
                volumeSlider.setPrefWidth(100);
                player.setVolume(.5);
                volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> player.setVolume(newVal.doubleValue()));


                Slider progressSlider = new Slider();
                progressSlider.setPrefWidth(300);

                player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                    if (!progressSlider.isValueChanging()){
                        progressSlider.setValue(newTime.toSeconds());
                    }
                });
                player.setOnReady(() -> {
                    progressSlider.setMax(player.getTotalDuration().toSeconds());
                });
                progressSlider.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
                    if (!isChanging){
                        player.seek(javafx.util.Duration.seconds(progressSlider.getValue()));
                    }
                });
                player.seek(javafx.util.Duration.seconds(progressSlider.getValue()));

                VBox videoBox = new VBox(5, mv, progressSlider, new HBox(10, playBtn, pauseBtn, new Label("Vol:"), volumeSlider));
                videoBox.setLayoutX(120);
                videoBox.setLayoutY(120);
                makeDraggable(videoBox);

                whiteboardArea.getChildren().add(videoBox);
            } catch (MalformedURLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void addAudio(Stage stage, Pane whiteboardArea) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            try {
                Media media = new Media(file.toURI().toURL().toString());
                MediaPlayer player = new MediaPlayer(media);

                Label audioLabel = new Label("🎵 " + file.getName());
                Button playBtn = new Button("▶");
                Button pauseBtn = new Button("⏸");
                playBtn.setOnAction(ev -> player.play());
                pauseBtn.setOnAction(ev -> player.pause());

                Slider volumeSlider = new Slider(0, 1, .5);
                volumeSlider.setPrefWidth(100);
                player.setVolume(.5);
                volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> player.setVolume(newVal.doubleValue()));

                Slider progressSlider = new Slider();
                progressSlider.setPrefWidth(300);

                player.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                    if (!progressSlider.isValueChanging()){
                        progressSlider.setValue(newTime.toSeconds());
                    }
                });
                player.setOnReady(() -> {
                    progressSlider.setMax(player.getTotalDuration().toSeconds());
                });
                progressSlider.valueChangingProperty().addListener((obs, wasChanging, isChanging) -> {
                    if (!isChanging){
                        player.seek(javafx.util.Duration.seconds(progressSlider.getValue()));
                    }
                });
                player.seek(javafx.util.Duration.seconds(progressSlider.getValue()));

                VBox audioBox = new VBox(10, audioLabel, progressSlider, new HBox(10, playBtn, pauseBtn,new Label("Vol:"), volumeSlider));
                audioBox.setLayoutX(150);
                audioBox.setLayoutY(150);
                makeDraggable(audioBox);

                whiteboardArea.getChildren().add(audioBox);
            } catch (MalformedURLException ex) {
                ex.printStackTrace();
            }
        }
    }

    private void addDocument(Stage stage, Pane whiteboardArea) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.docx", "*.txt"));
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            Label docLabel = new Label("📄 " + file.getName());
            docLabel.setLayoutX(200);
            docLabel.setLayoutY(200);
            makeDraggable(docLabel);

            docLabel.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2){
                    try {
                        if (Desktop.isDesktopSupported()){
                            Desktop.getDesktop().open(file);
                        }
                    }catch (IOException ex){
                        ex.printStackTrace();
                    }
                }
            });

            whiteboardArea.getChildren().add(docLabel);
        }
    }

    private void addFile(Stage stage, Pane whiteboardArea) {
        FileChooser fc = new FileChooser();
        File file = fc.showOpenDialog(stage);
        if (file != null) {
            Label fileLabel = new Label("📁 " + file.getName());
            fileLabel.setLayoutX(220);
            fileLabel.setLayoutY(220);
            makeDraggable(fileLabel);

            fileLabel.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2){
                    try {
                        if (Desktop.isDesktopSupported()){
                            Desktop.getDesktop().open(file);
                        }
                    }catch (IOException ex){
                        ex.printStackTrace();
                    }
                }
            });

            whiteboardArea.getChildren().add(fileLabel);
        }
    }

    private void addPoll(Pane whiteboardArea) {
        TextInputDialog pollDialog = new TextInputDialog();
        pollDialog.setHeaderText("Enter your poll question:");
        pollDialog.showAndWait().ifPresent(question -> {
            Label pollLabel = new Label("📊 Poll: " + question);
            pollLabel.setLayoutX(250);
            pollLabel.setLayoutY(250);
            makeDraggable(pollLabel);
            whiteboardArea.getChildren().add(pollLabel);
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}