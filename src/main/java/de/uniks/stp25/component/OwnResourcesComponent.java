package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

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
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    EventListener listener;
    @Inject
    public Subscriber subscriber;
    private final CompositeDisposable disposables = new CompositeDisposable();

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

    public void initOwnResourceListener(String gameId, String userId) {
        disposables.add(pioneersApi.getPlayers(gameId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                for (PlayerDto player : response.body()) {
                    if (player.userId().equals(userId)) {
                        ResourceDto resources = player.resources();
                        updateResources(resources);
                    }
                }
            }
        }, throwable -> System.err.println("Error fetching players: " + throwable.getMessage())));

        subscriber.subscribe(listener.listen("games." + gameId + ".players." + userId + ".updated", PlayerDto.class),
                evt -> Platform.runLater(() -> {
                    PlayerDto player = evt.data();
                    if (player != null) {
                        ResourceDto resources = player.resources();
                        updateResources(resources);
                    }
                }));
    }

    private void updateResources(ResourceDto resources) {
        Platform.runLater(() -> {
            if (resources != null) {
                bricksLabel.setText(String.valueOf(resources.brick()));
                lumbersLabel.setText(String.valueOf(resources.lumber()));
                oresLabel.setText(String.valueOf(resources.ore()));
                grainLabel.setText(String.valueOf(resources.grain()));
                woolLabel.setText(String.valueOf(resources.wool()));
            } else {
                // Reset labels if resources are null
                bricksLabel.setText("0");
                lumbersLabel.setText("0");
                oresLabel.setText("0");
                grainLabel.setText("0");
                woolLabel.setText("0");
            }
        });
    }

    @OnDestroy
    public void destroy() {
        // Clean up all subscriptions
        disposables.dispose();
        subscriber.dispose();
    }
}
