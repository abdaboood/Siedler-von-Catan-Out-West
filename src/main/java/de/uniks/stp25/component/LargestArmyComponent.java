package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.controller.InGameScreenController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Objects;

@Component(view = "largestArmy.fxml")
public class LargestArmyComponent extends StackPane implements ReusableItemComponent<String> {

    @FXML
    ListView largestArmyListView;
    @FXML
    public ImageView largestArmyExitButton;
    @FXML
    Label largestArmyNotificationLabel;

    public String currentGameId;
    public InGameScreenController inGameScreenController;
    private final CompositeDisposable disposables = new CompositeDisposable();


    public final ObservableList<PlayerDto> players = FXCollections.observableArrayList();

    @Inject
    Provider<LargestArmyPlayerSubComponent> largestArmyPlayerSubComponentProvider;

    @Inject
    App app;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    public EventListener eventListener;
    DropShadow dropShadow = new DropShadow();
    boolean alreadySet = false;

    @Inject
    LargestArmyComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        largestArmyExitButton.setOnMouseClicked(event -> {
            setVisibility(false);
        });
    }

    private void setLargestArmyListView() {
        if (!alreadySet) {
            largestArmyListView.setItems(players);
            largestArmyListView.setCellFactory(list -> new ComponentListCell<>(app, () -> {
                LargestArmyPlayerSubComponent largestArmyPlayerSubComponent = largestArmyPlayerSubComponentProvider.get();
                largestArmyPlayerSubComponent.currentGameId = this.currentGameId;
                return largestArmyPlayerSubComponent;
            }));
            alreadySet = true;
        }
    }

    private void checkForLargestArmy() {
        largestArmyNotificationLabel.setText("Nobody holds the largest Army yet");

        for (PlayerDto player : players) {
            if (player.hasLargestArmy()) {
                disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), player.userId()).subscribe(response -> {
                    Platform.runLater(() -> {
                        largestArmyNotificationLabel.setText(Objects.requireNonNull(response.body()).name() + " holds the largest Army");
                    });
                }));
                break;
            }
        }
    }


    public void setVisibility(boolean isVisible) {
        dropShadow.setColor(Color.BLACK);
        this.setVisible(isVisible);
        this.setManaged(isVisible);
        this.setEffect(dropShadow);
        inGameScreenController.applyGlobalBlur(isVisible);
    }

    @Override
    public void setItem(@NotNull String currentGameId) {
        this.currentGameId = currentGameId;

        subscriber.subscribe(eventListener.listen("games." + this.currentGameId + ".players.*.updated", PlayerDto.class), event -> {
            players.replaceAll(m -> m.userId().equals(event.data().userId()) ? event.data() : m);
            checkForLargestArmy();
        });

        initialisePlayers();
    }

    public void initialisePlayers() {
        if (players.isEmpty()) {
            disposables.add(pioneersApi.getPlayers(tokenStorage.getGameId()).subscribe(response -> {
                if (response.isSuccessful()) {
                    Platform.runLater(() -> {
                        players.setAll(response.body());
                        checkForLargestArmy();
                        setLargestArmyListView();
                    });
                } else {
                    System.err.println("Error: " + response.message());
                }
            }, error -> {
                System.err.println("Error:");
                error.printStackTrace();
            }));
        }
    }


    @OnDestroy
    public void destroy() {
        subscriber.dispose();
        disposables.dispose();
    }


}
