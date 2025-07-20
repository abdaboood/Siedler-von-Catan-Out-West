package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.ResourceCountDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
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
    Node node1;
    @FXML
    Node node2;

    @Inject
    InGameImageRepository inGameImageRepository;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    TokenStorage tokenStorage;

    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    public MonopolyCardComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        // scaling background
        monopolyBackground.fitWidthProperty().bind(this.widthProperty());
        monopolyBackground.fitHeightProperty().bind(this.heightProperty());
        monopolyBackground.setImage(new Image(InGameImageRepository.MONOPOLY_BACKGROUND));
    }

    public void resourceClicked(javafx.scene.input.MouseEvent event){
        ImageView clicked = (ImageView) event.getSource();
        String resourceType = switch (clicked.getId()) {
            case "lumberImage" -> "lumber";
            case "brickImage" -> "brick";
            case "grainImage" -> "grain";
            case "woolImage" -> "wool";
            case "oreImage" -> "ore";
            default -> null;
        };

        Map<String,Integer> monopolyResource = new HashMap<>();
        monopolyResource.put(resourceType, 1);

        if (resourceType != null) {
            Disposable sub = pioneersApi.postMonopolyMove(tokenStorage.getGameId(), "monopoly", null, null, monopolyResource, null, "monopoly").subscribe(response -> {
                if (response.isSuccessful()) {
                    System.out.println("Super!");
                } else {
                    String errorMessage;
                    try {
                        errorMessage = Objects.requireNonNull(response.errorBody()).string();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    System.out.println(message);
                    //moveErrorObserver.onNext(message);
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

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }
}
