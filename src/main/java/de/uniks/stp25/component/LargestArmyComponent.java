package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.controller.InGameScreenController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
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
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.HashMap;
import java.util.Map;

@Component(view = "largestArmy.fxml")
public class LargestArmyComponent extends StackPane {

    @FXML
    ListView largestArmyListView;
    @FXML
    public ImageView largestArmyExitButton;
    @FXML
    Label largestArmyNotificationLabel;

    // ------ Params ------ //
    @Param("gameId")
    public String currentGameId;
    @Param("gameDto")
    public GameDto gameDto;
    @Param("parentController")
    public InGameScreenController inGameScreenController;


    public final ObservableList<PlayerDto> players = FXCollections.observableArrayList();
    public final Map<String, Integer> largestArmies = new HashMap<>();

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

    @Inject
    LargestArmyComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        checkForLargestArmy();

        //get all players
        subscriber.subscribe(pioneersApi.getPlayers(currentGameId), response -> {
            if (response.isSuccessful()) {
                players.setAll(response.body());
            }
        }, Throwable::printStackTrace);

        subscriber.subscribe(eventListener.listen("games." + this.currentGameId + ".players.*.updated", PlayerDto.class), event -> {
            players.replaceAll(m -> m.userId().equals(event.data().userId()) ? event.data() : m);
            checkForLargestArmy();
        });

        largestArmyExitButton.setOnMouseClicked(event -> {
            setVisibility(false);
        });

        largestArmyListView.setItems(players);
        largestArmyListView.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            LargestArmyPlayerSubComponent largestArmyPlayerSubComponent = largestArmyPlayerSubComponentProvider.get();
            largestArmyPlayerSubComponent.currentGameId = this.currentGameId;
            return largestArmyPlayerSubComponent;
        }));

    }

    private void checkForLargestArmy() {
        largestArmyNotificationLabel.setText("Nobody holds the largest Army yet");
        for (PlayerDto player : players) {
            if(player.hasLargestArmy()){
                subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), player.userId()), response -> {
                    if(response.isSuccessful()){
                        largestArmyNotificationLabel.setText(response.body().name() + " holds the largest Army");
                    }
                });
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
}
