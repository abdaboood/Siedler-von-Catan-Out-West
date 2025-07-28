package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.subjects.PublishSubject;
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
    public Subscriber subscriber;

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

    public PublishSubject<String> name = PublishSubject.create();
    public PublishSubject<String> avatar = PublishSubject.create();
    public PublishSubject<Integer> count = PublishSubject.create();
    int counter;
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

        subscriber.subscribe(eventListener.listen("games." + player.gameId() + ".players." + player.userId() + ".updated", PlayerDto.class), event -> {
            if (event.data().userId().equals(player.userId())) {
                this.player = event.data();
                getCount();
                if (player.hasLargestArmy()) {
                    largestArmyPlayerRoot.setStyle("-fx-background-color: Yellow;");
                } else {
                    largestArmyPlayerRoot.setStyle("");
                }
            }
        });

        getCount();
        getName();

        name.subscribe(name -> {
            largestArmyName.setText(name + ((player.userId().equals(tokenStorage.getUserId()) ? " (ME)" : "")));
        }, Throwable::printStackTrace);

        avatar.subscribe(avatar -> {
            try {
                largestArmyAvatar.setImage(new Image(avatar));
            } catch (Exception e) {
                largestArmyAvatar.setImage(inGameImageRepository.DEFAULT);
            }
        });

        count.subscribe(count -> {
            largestArmyCount.setText("used: " + count);
        });
    }

    private void getName() {
        subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), player.userId()), response -> {
            if (response.isSuccessful() && Objects.nonNull(response.body())) {
                name.onNext(Objects.requireNonNull(response.body()).name());

                if (Objects.isNull(response.body().avatar())) {
                    avatar.onNext(" ");
                } else {
                    avatar.onNext(response.body().avatar());
                }
            }
        });
    }


    private void getCount() {
        subscriber.subscribe(pioneersApi.getPlayer(currentGameId, player.userId()), response -> {
            if (response.isSuccessful() && Objects.nonNull(response.body())) {
                counter = (int) response.body().developmentCards().stream().filter(card -> card.type().equals("knight") && card.revealed()).count();
                count.onNext(counter);
            }
        });
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
