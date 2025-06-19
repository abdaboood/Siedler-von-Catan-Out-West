package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.PlayerDto;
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
    private String gameId;
    private String style;
    private Pane bubblePlaceholder;
    private String activePlayerId;
    public void setOverlayPane(Pane bubblePlaceholder) {
        this.bubblePlaceholder = bubblePlaceholder;
        System.out.println("[DEBUG] bubblePlaceholder gesetzt im PlayerList");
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
            System.err.println("[ERROR] gameId ist null – kann Spieler nicht laden.");
            return;
        }

        pioneersApi.getPlayers(gameId).subscribe(response -> {
            if (response.isSuccessful()) {
                List<PlayerDto> playerList = response.body();
                Platform.runLater(() -> {
                    setPlayers(playerList);
                    System.out.println("[DEBUG] Spieler erfolgreich geladen: " + playerList.size());
                });
            } else {
                System.err.println("[ERROR] Spieler konnten nicht geladen werden: " + response.code());
            }
        }, error -> {
            System.err.println("[ERROR] Fehler beim Laden der Spieler: " + error.getMessage());
        });
    }

    public void setPlayers(List<PlayerDto> playerDtoList) {
        System.out.println("[DEBUG] setPlayers called with " + playerDtoList.size() + " players.");
        players.setAll(playerDtoList);
    }

    @OnRender
    public Parent render() {
        System.out.println("[DEBUG] render() in InGamePlayerList aufgerufen");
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
