package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.controller.subController.GameListCreateGameController;
//import de.uniks.stp25.controller.subController.GameListJoinGameController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;

@Component(view = "GameList.fxml")
public class GameListComponent extends StackPane {

    @FXML
    VBox gameListContentBox;
    @FXML
    Button joinGameButton;
    @FXML
    Button newGameButton;
    @FXML
    VBox gameBox;
    @FXML
    ScrollPane gameScroll;
    @FXML
    StackPane rootPane;
    @FXML
    public StackPane stackPane;
    @FXML
    public ListView<GameDto> gameList;

    @Inject
    App app;

    @Inject
    EventListener eventListener;

    private final ObservableList<GameDto> games = FXCollections.observableArrayList();

    @Inject
    public PioneersApiService pioneersApiService;

    private Parent parent;

    @Inject
    Subscriber subscriber;

    private Map<String,String> ownerIdToName = new HashMap<>();

    @Inject
    TokenStorage token;


    @Inject
    public GameListComponent() {
    }

    //@Override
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
                                ownerIdToName.put(ownerId, userResponse.body().name());
                            }
                        }, throwable -> {
                            throwable.printStackTrace();
                        });
                    }
                }

            } else {
                String errorMessage = response.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        }, throwable -> {
            throwable.printStackTrace();
        });



        // connect webSocket
        subscriber.subscribe(eventListener.listen("games.*.*", GameDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> games.add(event.data());
                case "updated" -> games.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> games.removeIf(g -> g._id().equals(event.data()._id()));
            }
        });

    }

    //@Override
    @OnRender
    public Parent render() {
        gameList.setItems(games);
        gameList.setCellFactory(param -> new ListCell<>() {

            // show gameList
            protected void updateItem(GameDto game, boolean empty) {
                super.updateItem(game, empty);
                if (empty || game == null) {
                    setGraphic(null);
                } else {

                    Label nameLabel = new Label("\t\t" + game.name());
                    Label ownerLabel = new Label(ownerIdToName.get(game.owner()));
                    Label membersLabel = new Label(String.valueOf(game.members()));

                    nameLabel.setMinWidth(200);
                    ownerLabel.setMinWidth(150);
                    membersLabel.setMinWidth(50);

                    HBox hBox = new HBox(10, nameLabel, ownerLabel, membersLabel);
                    setGraphic(hBox);

                }
            }
        });
        return this.parent;
    }

    @FXML
    private void newGame(ActionEvent actionEvent) {
//        GameListCreateGameController gameListCreateGameCon = new GameListCreateGameController(this.rootPane);
//        gameListCreateGameCon.init();
//        gameListCreateGameCon.render();
    }

    @FXML
    private void joinGame(ActionEvent actionEvent) {
//        GameListJoinGameController gameListJoinGameCon = new GameListJoinGameController(this.rootPane);
//        gameListJoinGameCon.init();
//        gameListJoinGameCon.render();
    }

    //@Override
    public String getTitle() {
        return "";
    }

    //@Override
    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

    //@Override
    public void setup() {
    }

}
