package de.uniks.stp25.controller;


import de.uniks.stp25.App;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.component.RankedPlayerComponent;
import de.uniks.stp25.component.SoundEffectMuteComponent;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.HashMap;
import java.util.Map;


@Controller(view = "GameOverScreen.fxml")
@Title("Out West - GameOverScreen")
public class GameOverScreenController {
    @Param("gameDto")
    public GameDto gameDto;

    @FXML
    public HBox musicContainer;
    @FXML
    public HBox soundEffectContainer;
    @FXML
    Button backToMainButton;
    @FXML
    ListView<PlayerDto> rankingList;

    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @SubComponent
    @Inject
    SoundEffectMuteComponent soundEffectMuteComponent;

    @Inject
    App app;

    @Inject
    GamesApi apiService;
    @Inject
    UsersApi usersApi;
    @Inject
    PioneersApi pioneersApi;

    @Inject
    Subscriber subscriber;
    @Inject
    Provider<RankedPlayerComponent> rankedPlayerComponentProvider;

    public final ObservableList<PlayerDto> players = FXCollections.observableArrayList();
    private final Map<PlayerDto, Integer> playerRanks = new HashMap<>();


    @Inject
    public GameOverScreenController() {
        // Default constructor for dependency injection
    }

    @OnRender
    public void renderGameOverScreen() {
        // add music player
        musicContainer.getChildren().add(musicSettingComponent);
        if (soundEffectMuteComponent != null) {
            soundEffectContainer.getChildren().add(soundEffectMuteComponent);
        }

        subscriber.subscribe(
                pioneersApi.getPlayers(gameDto._id()),
                response -> {
                    if (response.isSuccessful()) {
                        Platform.runLater(() -> {
                            players.setAll(response.body());
                            sortPlayersByScore();
                            displayRankingList();
                        });
                    } else {
                        System.err.println("Failed to fetch players: " + response.code());
                    }
                }
        );
    }

    private void displayRankingList() {
        // Set the list of players in the ranking list
        rankingList.setItems(players);

        rankingList.setCellFactory(listView -> new ComponentListCell<>(app, () -> {
            RankedPlayerComponent component = rankedPlayerComponentProvider.get();
            component.playerRanks = playerRanks;
            return component;
        }));
    }

    private void sortPlayersByScore() {
        players.sort((p1, p2) -> Double.compare(p2.victoryPoints(), p1.victoryPoints()));
        // Assign ranks based on order
        playerRanks.clear();
        for (int i = 0; i < players.size(); i++) {
            playerRanks.put(players.get(i), i + 1);
        }
    }

    public void backToMainScreen() {
        // Delete game since it is over
        subscriber.subscribe(apiService.deleteGame(gameDto._id()), response -> {
                    if (response.isSuccessful()) {
                        Platform.runLater((this::showMainScreen));
                    } else {
                        System.err.println("Failed to delete game: " + response.code());
                    }
                }
        );
    }

    private void showMainScreen() {
        // Go back to main screen
        app.show("/mainScreen");
    }
    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
