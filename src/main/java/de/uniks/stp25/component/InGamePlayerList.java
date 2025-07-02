package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;

@Component
public class InGamePlayerList extends ListView<PlayerDto> {

    private final CompositeDisposable disposables = new CompositeDisposable();
    public ObservableList<PlayerDto> players = FXCollections.observableArrayList();

    @Inject
    App app;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    Provider<InGamePlayerComponent> playerComponentProvider;
    private String gameId;
    private String style;
    private Pane bubblePlaceholder;
    private String activePlayerId;

    @Inject
    public InGamePlayerList() {
    }

    public void setOverlayPane(Pane bubblePlaceholder) {
        this.bubblePlaceholder = bubblePlaceholder;

    }

    public void setActivePlayer(String userId) {
        this.activePlayerId = userId;
        this.refresh();
    }



    public void setResourceStyle(String style) {
        this.style = style;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public void loadPlayers() {
        if (gameId == null) {
            return;
        }

        disposables.add(pioneersApi.getPlayers(gameId).subscribe(response -> {
            if (response.isSuccessful()) {
                List<PlayerDto> playerList = response.body();
                Platform.runLater(() -> {
                    setPlayers(playerList);
                });
            } else {
                System.err.println(response.code());
            }
        }, error -> {
            System.err.println(error.getMessage());
        }));
    }

    public void setPlayers(List<PlayerDto> playerDtoList) {
        players.setAll(playerDtoList);
    }

    @OnRender
    public Parent render() {
        this.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        this.getStyleClass().add("inGameMembers-list");

        this.setFixedCellSize(90);
        this.setPrefWidth(210);
        this.setMaxWidth(210);
        this.setMinWidth(210);
        this.setPrefHeight(300);
        this.setMaxHeight(300);
        this.setMinHeight(300);


        this.setItems(players);
        this.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            InGamePlayerComponent component = playerComponentProvider.get();
            component.setGameId(gameId);
            component.setResourceStyle(style);
            component.setOverlayPane(bubblePlaceholder);
            component.setActivePlayerId(activePlayerId);
            return component;
        }));
        return this;
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }

}
