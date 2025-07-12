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
import java.util.EnumMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "OwnResources.fxml")
public class OwnResourcesComponent extends GridPane {

    private enum ResourceType {
        BRICK, LUMBER, ORE, WOOL, GRAIN
    }

    @FXML
    public GridPane ownResourceComponentRoot;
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
    Label bricksLabel;
    @FXML
    Label lumbersLabel;
    @FXML
    Label oresLabel;
    @FXML
    Label grainLabel;
    @FXML
    Label woolLabel;

    private final Map<ResourceType, ImageView> imageViews = new EnumMap<>(ResourceType.class);
    private final Map<ResourceType, Label> labels = new EnumMap<>(ResourceType.class);
    private final Map<ResourceType, String> stylePaths2D = Map.of(
            ResourceType.BRICK, BRICK_2D_PATH,
            ResourceType.LUMBER, LUMBER_2D_PATH,
            ResourceType.ORE, ORE_2D_PATH,
            ResourceType.WOOL, WOOL_2D_PATH,
            ResourceType.GRAIN, GRAIN_2D_PATH
    );
    private final Map<ResourceType, String> stylePaths3D = Map.of(
            ResourceType.BRICK, BRICK_3D_PATH,
            ResourceType.LUMBER, LUMBER_3D_PATH,
            ResourceType.ORE, ORE_3D_PATH,
            ResourceType.WOOL, WOOL_3D_PATH,
            ResourceType.GRAIN, GRAIN_3D_PATH
    );

    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    EventListener listener;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameImageRepository inGameImageRepository;

    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public OwnResourcesComponent() {
        // Default constructor for dependency injection
    }

    @FXML
    public void initialize() {
        setImages(TWO_D_STYLE);

        labels.put(ResourceType.BRICK, bricksLabel);
        labels.put(ResourceType.LUMBER, lumbersLabel);
        labels.put(ResourceType.ORE, oresLabel);
        labels.put(ResourceType.GRAIN, grainLabel);
        labels.put(ResourceType.WOOL, woolLabel);

        labels.values().forEach(label -> {
            label.setText("0");
            label.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            label.getStyleClass().add("labels");
        });
    }

    public void setImages(String style) {
        brickImageView.setImage(inGameImageRepository.getResource(BRICK_RESOURCE, style));
        grainImageView.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        lumberImageView.setImage(inGameImageRepository.getResource(LUMBER_RESOURCE, style));
        oreImageView.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        woolImageView.setImage(inGameImageRepository.getResource(WOOL_RESOURCE, style));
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
            labels.get(ResourceType.BRICK).setText(String.valueOf(resources != null ? resources.brick() : 0));
            labels.get(ResourceType.LUMBER).setText(String.valueOf(resources != null ? resources.lumber() : 0));
            labels.get(ResourceType.ORE).setText(String.valueOf(resources != null ? resources.ore() : 0));
            labels.get(ResourceType.GRAIN).setText(String.valueOf(resources != null ? resources.grain() : 0));
            labels.get(ResourceType.WOOL).setText(String.valueOf(resources != null ? resources.wool() : 0));
        });
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
        subscriber.dispose();
    }
}
