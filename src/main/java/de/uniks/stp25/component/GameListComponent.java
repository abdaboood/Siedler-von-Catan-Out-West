package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;

@Component(view = "GameList.fxml")
public class GameListComponent extends StackPane {

    @FXML
    public VBox gameBox;
    @FXML
    public StackPane rootPane;
    @FXML
    public ListView<GameDto> gameList;
    @FXML
    public ProgressIndicator loadingIndicator;

    public StackPane container;

    @Inject
    App app;

    @Inject
    public EventListener eventListener;

    public final ObservableList<GameDto> games = FXCollections.observableArrayList();

    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public Subscriber subscriber;
    @Inject
    public PioneersApiService pioneersApiService;

    private Parent parent;

    @Inject
    public Subscriber subscriber;

    @Inject
    public TokenStorage token;

    @SubComponent
    @Inject
    public GameListCreateGameComponent gameListCreateGameCom;


    @Inject
    public GameListComponent() {
    }


    public void createGame() {
        gameListCreateGameCom.rootPane = this.rootPane;
        gameListCreateGameCom.gameBox = this.gameBox;
        // pass the container to the gameListCreateGameCom
        gameListCreateGameCom.container = this.container;

        gameBox.setDisable(true);
        gameBox.setEffect(new BoxBlur());
        rootPane.getChildren().add(gameListCreateGameCom);
    }

    @OnInit
    public void init() {

        // get all games from server
        pioneersApiService.getAllGames(token.getAccessToken()).subscribe(response -> {
            if (response.isSuccessful()) {
                this.games.setAll(response.body());

                // get ownerName with ownerId
                for (GameDto gameDto : this.games) {
                    String ownerId = gameDto.owner();
                    if (!ownerIdToName.containsKey(ownerId)) {
                        pioneersApiService.getUser(token.getAccessToken(), ownerId).subscribe(userResponse -> {
                            if (userResponse.isSuccessful()) {
                                assert userResponse.body() != null;
                                ownerIdToName.put(ownerId, userResponse.body().name());
                            }
                        }, Throwable::printStackTrace);
                    }
                }

                // Complete the loading animation
                loadingIndicator.setProgress(1);
                // Optionally hide after delay
                PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                delay.setOnFinished(e -> loadingIndicator.setVisible(false));
                delay.play();

            } else {
                assert response.errorBody() != null;
                String errorMessage = response.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        }, Throwable::printStackTrace);


        // connect webSocket
        subscriber.subscribe(eventListener.listen("games.*.*", GameDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> games.add(event.data());
                case "updated" -> games.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> games.removeIf(g -> g._id().equals(event.data()._id()));
            }
        });

    }

    @OnRender
    public Parent render() {
        gameList.setItems(games);
        gameList.setCellFactory(list -> new ComponentListCell<>(app, gameListEntryComponentProvider));
        return this.parent;
    }

    //@Override
    public String getTitle() {
        return "";
    }

    //@Override
    @OnDestroy
    public void destroy() {
        subscriber.dispose();

        loadingIndicator.setProgress(0);
        loadingIndicator.setVisible(false);

        rootPane.getChildren().remove(gameListCreateGameCom);

        games.clear();

        gameList.setItems(null);
        gameList.setCellFactory(null);

        ownerIdToName.clear();
    }

    @OnClose
    public void onClose() {
        loadingIndicator.setVisible(false);
        loadingIndicator.setProgress(0);

        gameBox.setDisable(false);
        gameBox.setEffect(null);

        gameList.getItems().clear();

        if (rootPane != null) {
            rootPane.getChildren().remove(gameListCreateGameCom);
        }
    }

    //@Override
    public void setup() {
    }


}