package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "MonopolyCard.fxml")
public class MonopolyCardComponent extends StackPane {

    @FXML
    ImageView monopolyBackground;
    @FXML
    ImageView lumberImage;
    @FXML
    ImageView grainImage;
    @FXML
    ImageView brickImage;
    @FXML
    ImageView woolImage;
    @FXML
    ImageView oreImage;
    @FXML
    Text text1;
    @FXML
    Text text2;
    @FXML
    Node node1;
    @FXML
    Node node2;

    @Inject
    InGameImageRepository inGameImageRepository;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    TokenStorage tokenStorage;
    private Runnable onFinished;

    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public MonopolyCardComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        // set style for text
        text1.getStyleClass().add("trade-text");
        text2.getStyleClass().add("trade-text");
        // scaling background
        monopolyBackground.fitWidthProperty().bind(this.widthProperty());
        monopolyBackground.fitHeightProperty().bind(this.heightProperty());
        monopolyBackground.setImage(new Image(InGameImageRepository.MONOPOLY_BACKGROUND));
    }

    public void resourceClicked(javafx.scene.input.MouseEvent event) {
        ImageView clicked = (ImageView) event.getSource();
        String resourceType = switch (clicked.getId()) {
            case "lumberImage" -> "lumber";
            case "brickImage" -> "brick";
            case "grainImage" -> "grain";
            case "woolImage" -> "wool";
            case "oreImage" -> "ore";
            default -> null;
        };

        Map<String, Integer> monopolyResource = new HashMap<>();
        monopolyResource.put(resourceType, 1);

        if (resourceType != null) {
            Disposable sub = pioneersApi.postMonopolyMove(tokenStorage.getGameId(), "monopoly", null, null, monopolyResource, null, "monopoly").subscribe(response -> {
                if (response.isSuccessful()) {
                    Platform.runLater(() -> {
                        node1.setEffect(null);
                        node2.setEffect(null);
                        node2.setDisable(false);
                        if (node1 instanceof ImageView background && node2 instanceof Pane content) {
                            background.setEffect(null);
                            content.setEffect(null);
                            content.setDisable(false);
                        }
                        if (onFinished != null) {
                            onFinished.run();
                        }
                        if (this.getParent() instanceof StackPane parent) {
                            parent.getChildren().remove(this);
                        }
                    });
                } else {
                    String errorMessage;
                    try {
                        errorMessage = Objects.requireNonNull(response.errorBody()).string();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                }
            });
            disposables.add(sub);
        }
    }

    public void setImages(String style) {
        lumberImage.setImage(inGameImageRepository.getResource(LUMBER_RESOURCE, style));
        oreImage.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        woolImage.setImage(inGameImageRepository.getResource(WOOL_RESOURCE, style));
        grainImage.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        brickImage.setImage(inGameImageRepository.getResource(BRICK_RESOURCE, style));
    }

    public void setNodes(Node node1, Node node2) {
        this.node1 = node1;
        this.node2 = node2;
    }
    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }
}
