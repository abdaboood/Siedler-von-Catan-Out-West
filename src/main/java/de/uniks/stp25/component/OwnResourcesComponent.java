package de.uniks.stp25.component;

import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "OwnResources.fxml")
public class OwnResourcesComponent extends GridPane {


    @FXML
    ImageView brickImageView;
    @FXML
    ImageView lumberImageView;
    @FXML
    ImageView oreImageView;
    @FXML
    ImageView woolImageView;
    @FXML
    ImageView grainImageView;


    @FXML
    Label lumbersLabel;
    @FXML
    Label oresLabel;
    @FXML
    Label grainLabel;
    @FXML
    Label woolLabel;
    @FXML
    Label bricksLabel;


    Image brickImage;
    Image lumberImage;
    Image grainImage;
    Image woolImage;
    Image oreImage;


    @Inject
    public OwnResourcesComponent() {
        // Constructor for dependency injection
    }

    @FXML
    public void initialize() {
        bricksLabel.setText("0");
        lumbersLabel.setText("0");
        oresLabel.setText("0");
        grainLabel.setText("0");
        woolLabel.setText("0");
    }

    public void setImages(String style) {
        if (style.equals(InGameImageRepository.TWO_D_STYLE)) {
            brickImage = new Image(BRICK_2D_PATH);
            lumberImage = new Image(LUMBER_2D_PATH);
            grainImage = new Image(GRAIN_2D_PATH);
            woolImage = new Image(WOOL_2D_PATH);
            oreImage = new Image(ORE_2D_PATH);
        } else {
            brickImage = new Image(BRICK_3D_PATH);
            lumberImage = new Image(LUMBER_3D_PATH);
            grainImage = new Image(GRAIN_3D_PATH);
            woolImage = new Image(WOOL_3D_PATH);
            oreImage = new Image(ORE_3D_PATH);
        }
        brickImageView.setImage(brickImage);
        lumberImageView.setImage(lumberImage);
        grainImageView.setImage(grainImage);
        woolImageView.setImage(woolImage);
        oreImageView.setImage(oreImage);
    }

}
