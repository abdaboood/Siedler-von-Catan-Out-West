package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.ResourceDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import de.uniks.stp25.util.InGameImageRepository;
import static de.uniks.stp25.util.Constants.*;

import javax.inject.Inject;


@Component(view = "ResourcePopup.fxml")
public class ResourcePopupComponent extends StackPane {
    @FXML
    Label woolLabel;
    @FXML
    Label brickLabel;
    @FXML
    Label grainLabel;
    @FXML
    Label lumberLabel;
    @FXML
    Label oreLabel;
    @FXML
    ImageView woolImageView;
    @FXML
    ImageView brickImageView;
    @FXML
    ImageView grainImageView;
    @FXML
    ImageView lumberImageView;
    @FXML
    ImageView oreImageView;

    Image brickImage;
    Image lumberImage;
    Image grainImage;
    Image woolImage;
    Image oreImage;
    private String currentStyle;

    @Inject
    public ResourcePopupComponent(){}
    @FXML
    public void initialize() {
        //initialize the ImageViews
        System.out.println("[DEBUG] ResourcePopupComponent initialize() called");
        if (brickImageView == null || lumberImageView == null || grainImageView == null ||
                woolImageView == null || oreImageView == null) {
            System.err.println("[ERROR] Eine oder mehrere ImageViews sind NULL in ResourcePopupComponent.initialize()");
            return;}
        System.out.println("[DEBUG] ImageViews sind nicht NULL, setze Bilder.");
        updateImages();
        // Setze die Labels auf 0, um sicherzustellen, dass sie initialisiert sind
        woolLabel.setText("0");
        brickLabel.setText("0");
        grainLabel.setText("0");
        lumberLabel.setText("0");
        oreLabel.setText("0");
        System.out.println("[DEBUG] Labels initialisiert.");
        if (currentStyle != null) {
            updateImages();
        }

    }
    public void setImages(String style) {
        this.currentStyle = style;
        updateImages();

    }


    private void updateImages() {
        System.out.println("[DEBUG] updateImages aufgerufen mit style: " + currentStyle);
        if (currentStyle == null) {
            System.err.println("[ERROR] currentStyle ist null, kann Bilder nicht setzen.");
            return;
        }
        System.out.println("[DEBUG] currentStyle ist: " + currentStyle);
        // Setze die Bilder basierend auf dem aktuellen Stil

        if (currentStyle.equals(InGameImageRepository.TWO_D_STYLE)) {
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

        try {
            brickImageView.setImage(brickImage);
            lumberImageView.setImage(lumberImage);
            grainImageView.setImage(grainImage);
            woolImageView.setImage(woolImage);
            oreImageView.setImage(oreImage);
            System.out.println("[DEBUG] Alle Bilder gesetzt.");
        } catch (NullPointerException e) {
            System.err.println("[ERROR] ImageView war null, obwohl updateImages aufgerufen wurde. Dies sollte nicht passieren, wenn initialize vorher lief.");
            e.printStackTrace();
        }
    }



    public void setResources(ResourceDto resources) {
        if (resources == null) {
            System.err.println("[ERROR] resources ist null, kann Labels nicht setzen.");
            return;
        }
        System.out.println("[DEBUG] setResources aufgerufen mit Ressourcen: " + resources);
        // Aktualisiere die Labels mit den Ressourcenwerten
        brickLabel.setText(String.valueOf(resources.brick()));
        grainLabel.setText(String.valueOf(resources.grain()));
        lumberLabel.setText(String.valueOf(resources.lumber()));
        oreLabel.setText(String.valueOf(resources.ore()));
        woolLabel.setText(String.valueOf(resources.wool()));
    }
}
