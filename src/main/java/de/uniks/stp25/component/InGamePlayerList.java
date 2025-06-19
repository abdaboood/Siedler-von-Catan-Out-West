package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;

@Component
public class InGamePlayerList extends ListView<PlayerDto> {

    public ObservableList<PlayerDto> players = FXCollections.observableArrayList();

    @Inject
    App app;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    TokenStorage tokenStorage;
    private String gameId;
    private String style;
    private Pane bubblePlaceholder;
    private String activePlayerId;
    public void setOverlayPane(Pane bubblePlaceholder) {
        this.bubblePlaceholder = bubblePlaceholder;

    }
    public void setActivePlayer(String userId) {
        this.activePlayerId = userId;
        this.refresh();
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
    @Inject
    Provider<InGamePlayerComponent> playerComponentProvider;
    @Inject
    public InGamePlayerList() {
    }
    public void loadPlayers() {
        if (gameId == null) {
            return;
        }

        pioneersApi.getPlayers(gameId).subscribe(response -> {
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
        });
    }

    public void setPlayers(List<PlayerDto> playerDtoList) {
        String currentUserId = tokenStorage.getUserId();
        List<PlayerDto> filteredList = playerDtoList.stream()
                .filter(player -> !player.userId().equals(currentUserId))
                .toList();

        players.setAll(filteredList);
    }

    @OnRender
    public Parent render() {
        this.setFixedCellSize(90);
        this.setPrefWidth(190);
        this.setMaxWidth(190);
        this.setMinWidth(190);
        this.setStyle("-fx-padding: 0;");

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

}
