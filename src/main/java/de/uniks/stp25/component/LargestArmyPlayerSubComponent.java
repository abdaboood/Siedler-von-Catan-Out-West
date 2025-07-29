package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Component(view = "largestArmyPlayer.fxml")
public class LargestArmyPlayerSubComponent extends HBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    Label largestArmyName;
    @FXML
    Label largestArmyCount;
    @FXML
    ImageView largestArmyAvatar;
    @FXML
    HBox largestArmyPlayerRoot;

    public String currentGameId;
    public PlayerDto player;
    private final CompositeDisposable disposables = new CompositeDisposable();

    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    public EventListener eventListener;
    @Inject
    InGameImageRepository inGameImageRepository;

    DropShadow dropShadow = new DropShadow();

    @Inject
    LargestArmyPlayerSubComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        dropShadow.setColor(Color.BLACK);
        largestArmyAvatar.setEffect(dropShadow);
    }

    @Override
    public void setItem(@NotNull PlayerDto player) {
        this.player = player;

        if (player.hasLargestArmy()) {
                largestArmyPlayerRoot.setStyle("-fx-background-color: Gold;");
            } else {
                largestArmyPlayerRoot.setStyle("");
            }

        getCount();
        getName();

    }

    private void getName() {
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), player.userId()).subscribe(
                response -> {
                    if (response.isSuccessful() && Objects.nonNull(response.body())) {
                        Platform.runLater(() -> {
                            largestArmyName.setText(response.body().name() + ((player.userId().equals(tokenStorage.getUserId()) ? " (ME)" : "")));

                            try {
                                largestArmyAvatar.setImage(new Image(response.body().avatar()));
                            } catch (Exception e) {
                                largestArmyAvatar.setImage(inGameImageRepository.DEFAULT);
                            }
                        });
                    }
                }
        ));
    }


    private void getCount() {
        int counter = (int) this.player.developmentCards().stream().filter(card -> card.type().equals("knight") && card.revealed()).count();
        largestArmyCount.setText("used: " + counter);
    }

    @OnDestroy
    public void destroy() {
//        subscriber.dispose();
        disposables.dispose();
    }
}
