package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.controller.subController.GameListCreateGameController;
import de.uniks.stp25.controller.subController.GameListJoinGameController;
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
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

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

    @Inject
    App app;

    @FXML
    public StackPane stackPane;

    @FXML
    ListView<GameDto> gameList;

    private final ObservableList<GameDto> games = FXCollections.observableArrayList();

    private PioneersApiService pioneersApiService = new PioneersApiService();

    private Parent parent;

    private Map<String,String> ownerIdToName = new HashMap<>();

    // TODO get Token from tokenStorage !!!!
    private String token ="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI2ODFiM2FhNzljMDljYmViNGQ2ZTU5OGYiLCJwcmVmZXJyZWRfdXNlcm5hbWUiOiJzdHJpbmciLCJpYXQiOjE3NDc0MDA5NDksImV4cCI6MTc0NzQwNDU0OX0.qVJ8GyG1itNfqGINkkDS8evIVxbIfTL9Hex_RV2z154";

    @Inject
    public GameListComponent() {
    }

    //@Override
    @OnInit
    public void init() {

        pioneersApiService.getAllGames(token).subscribe(response -> {
            if (response.isSuccessful()) {
                this.games.setAll(response.body());

                // Get ownerName with ownerId
                for (GameDto gameDto : this.games) {
                    String ownerId = gameDto.owner();
                    if (!ownerIdToName.containsKey(ownerId)) {
                        pioneersApiService.getUser(token, ownerId).subscribe(userResponse -> {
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
    }

    //@Override
    @OnRender
    public Parent render() {
        gameList.setItems(games);
        gameList.setCellFactory(param -> new ListCell<>() {
            protected void updateItem(GameDto game, boolean empty) {
                super.updateItem(game, empty);
                if (empty || game == null) {
                    setGraphic(null);
                } else {

                    Label nameLabel = new Label("\t\t" + game.name());
                    Label ownerLabel = new Label(ownerIdToName.get(game.owner()));
                    Label membersLabel = new Label(String.valueOf(game.members()));

                    // Optional: Styling / Abstand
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
        GameListCreateGameController gameListCreateGameCon = new GameListCreateGameController(this.rootPane);
        gameListCreateGameCon.init();
        gameListCreateGameCon.render();
    }

    @FXML
    private void joinGame(ActionEvent actionEvent) {
        GameListJoinGameController gameListJoinGameCon = new GameListJoinGameController(this.rootPane);
        gameListJoinGameCon.init();
        gameListJoinGameCon.render();
    }

    //@Override
    public String getTitle() {
        return "";
    }

    //@Override
    public void destroy() {
    }

    //@Override
    public void setup() {
    }

}
