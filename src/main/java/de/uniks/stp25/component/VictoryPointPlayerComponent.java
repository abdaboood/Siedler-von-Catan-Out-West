package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

@Component(view = "VictoryPointPlayer.fxml")
public class VictoryPointPlayerComponent extends VBox {
    @FXML
    public VBox victoryPointPlayerComponent;
    @FXML
    public ImageView victoryPointAvatarContainer;
    @FXML
    public Label victoryPointPlayerNameLabel;
    @FXML
    public VBox victoryPointOffsetContainer;

    private final int OFFSET_VALUE = 60;
    private int currentOffset = 0;

    public void increaseOffset() {
        currentOffset += OFFSET_VALUE;
        victoryPointOffsetContainer.setPrefHeight(currentOffset);
    }

    public void decreaseOffset() {
        currentOffset -= OFFSET_VALUE;
        victoryPointOffsetContainer.setPrefHeight(currentOffset);
    }
}
