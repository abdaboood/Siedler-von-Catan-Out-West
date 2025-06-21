package de.uniks.stp25.component;


import de.uniks.stp25.api.PioneersApi;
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
    public Label unknownLabel;
    @FXML
    public ImageView unknownImage;
    @Inject
    EventListener listener;
    @Inject
    Subscriber subscriber;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    InGameImageRepository inGameImageRepository;
    private String gameId;
    private String userId;
    private String currentStyle;

    @Inject
    public ResourcePopupComponent() {
    }

    @FXML
    public void initialize() {
        //initialize the ImageViews
        if (unknownImage == null) {
            return;
        }

        updateImages();
        unknownLabel.setText("0");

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

        unknownImage.setImage(inGameImageRepository.DEFAULT);
    }

    public void setResources(ResourceDto resources) {
        if (resources != null) {
            unknownLabel.setText(String.valueOf(
                    resources.unknown() +
                    resources.brick() +
                    resources.ore() +
                    resources.grain() +
                    resources.wool() +
                    resources.lumber()
            ));
        }
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
        subscriber.dispose();
    }
}
