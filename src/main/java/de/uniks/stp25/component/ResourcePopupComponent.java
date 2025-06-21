package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.*;


@Component(view = "ResourcePopup.fxml")
public class ResourcePopupComponent extends StackPane {
    private final CompositeDisposable disposables = new CompositeDisposable();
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
    @Inject
    EventListener listener;
    @Inject
    Subscriber subscriber;
    Image brickImage;
    Image lumberImage;
    Image grainImage;
    Image woolImage;
    Image oreImage;
    private String gameId;
    private String userId;
    private String currentStyle;

    @Inject
    public ResourcePopupComponent() {
    }

    @FXML
    public void initialize() {
        //initialize the ImageViews
        if (brickImageView == null || lumberImageView == null || grainImageView == null ||
                woolImageView == null || oreImageView == null) {
            return;
        }

        updateImages();
        woolLabel.setText("0");
        brickLabel.setText("0");
        grainLabel.setText("0");
        lumberLabel.setText("0");
        oreLabel.setText("0");
        if (currentStyle != null) {
            updateImages();
        }

    }

    public void initLiveResourceUpdates(String gameId, String userId) {
        this.gameId = gameId;
        this.userId = userId;

        subscriber.subscribe(
                listener.listen("games." + gameId + ".players." + userId + ".updated", PlayerDto.class),
                evt -> {
                    PlayerDto player = evt.data();
                    if (player != null) {
                        Platform.runLater(() -> setResources(player.resources()));
                    }
                }
        );
    }

    public void setImages(String style) {
        this.currentStyle = style;
        updateImages();

    }

    private void updateImages() {
        if (currentStyle == null) return;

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
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    public void setResources(ResourceDto resources) {
        if (resources != null) {
            brickLabel.setText(String.valueOf(resources.brick()));
            grainLabel.setText(String.valueOf(resources.grain()));
            lumberLabel.setText(String.valueOf(resources.lumber()));
            oreLabel.setText(String.valueOf(resources.ore()));
            woolLabel.setText(String.valueOf(resources.wool()));
        }
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
        subscriber.dispose();
    }
}
