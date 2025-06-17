package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.effect.BoxBlur;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Component(view = "GameList.fxml")
public class GameListComponent extends StackPane {
    /// / Observable lists
    public final ObservableList<GameDto> games = FXCollections.observableArrayList();
    public final ObservableList<GameDto> searchedGames = FXCollections.observableArrayList();
    public final ObservableList<String> searchOwners = FXCollections.observableArrayList();

    Map<String, String> gameMemberNames = new HashMap<>();
    /// / FXML fields
    @FXML
    public TextField searchLobbyTextField;
    @FXML
    public TextField searchHostTextField;
    @FXML
    public Label noResultsFoundLabel;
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
    public EventListener eventListener;
    @Inject
    public GamesApi gamesApi;
    @Inject
    public Subscriber subscriber;
    @Inject
    public TokenStorage token;
    @Inject
    public UsersApi usersApi;
    /// / SubComponent
    @SubComponent
    @Inject
    public GameListCreateGameComponent gameListCreateGameCom;
    /// / Injections
    @Inject
    App app;
    @Inject
    Provider<GameListEntryComponent> gameListEntryComponentProvider;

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
        String accessToken = token.getAccessToken();
        gamesApi.getAllGames(accessToken).subscribe(response -> {
            if (response.isSuccessful()) {
                this.games.setAll(response.body());
                saveHostName();

                if (!Constants.isRunningInCI()) {
                    // Complete the loading animation
                    Platform.runLater(() -> {
                        loadingIndicator.setProgress(1);
                        // Optionally hide after delay
                        PauseTransition delay = new PauseTransition(Duration.seconds(0.5));
                        delay.setOnFinished(e -> loadingIndicator.setVisible(false));
                        delay.play();
                    });
                }

            } else {
                String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.err.println(message);
            }
        }, Throwable::printStackTrace);


        // connect webSocket
        subscriber.subscribe(eventListener.listen("games.*.*", GameDto.class), event -> {
            switch (event.suffix()) {
                case "created" -> games.add(event.data());
                case "updated" -> games.replaceAll(g -> g._id().equals(event.data()._id()) ? event.data() : g);
                case "deleted" -> games.removeIf(g -> g._id().equals(event.data()._id()));
            }
            saveHostName();
        });

    }

    @SuppressWarnings("BusyWait")
    @OnRender
    public void render() {
        loadingIndicator.setVisible(true);
        loadingIndicator.setProgress(0);
        if (!Constants.isRunningInCI()) {

            // Create a thread for the loading animation
            new Thread(() -> {
                while (loadingIndicator.getProgress() <= 1) {
                    Platform.runLater(() ->
                            loadingIndicator.setProgress(loadingIndicator.getProgress() + 0.1));

                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt(); // restore interrupt status
                        break; // exit loop if interrupted
                    }
                }
            }).start();
        }

        //--------------------------------Search Listener------------------------------//
        if (Objects.nonNull(searchLobbyTextField) && Objects.nonNull(searchHostTextField)) {
            searchLobbyTextField.textProperty().addListener(searchLobbyListener);
            searchHostTextField.textProperty().addListener(searchHostListener);
        }

        // Set the items of the gameList
        gameList.setItems(games);
        gameList.setCellFactory(list -> new ComponentListCell<>(app, () -> {
            GameListEntryComponent gameListEntryCom = gameListEntryComponentProvider.get();
            gameListEntryCom.rootPane = this.rootPane;
            gameListEntryCom.gameBox = this.gameBox;
            gameListEntryCom.container = this.container;
            return gameListEntryCom;
        }));
    }


    //--------------------------------Search Listener------------------------------//
    private final ChangeListener<String> searchLobbyListener = new ChangeListener<>() {
        @Override
        public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
            noResultsFoundLabel.setVisible(false);
            if (newValue.isBlank()) {
                gameList.setItems(games);
            } else {
                searchLobby(newValue, searchHostTextField.getText());
            }
        }
    };

    private final ChangeListener<String> searchHostListener = new ChangeListener<>() {
        @Override
        public void changed(ObservableValue<? extends String> observableValue, String oldValue, String newValue) {
            noResultsFoundLabel.setVisible(false);
            if (newValue.isBlank()) {
                gameList.setItems(games);
            } else {
                searchLobby(searchLobbyTextField.getText(), newValue);
            }
        }
    };

    //--------------------------------Search Host and Lobby------------------------------//
    private void saveHostName() {
        for (GameDto g : games) {
            usersApi.getUser(token.getAccessToken(), g.owner()).subscribe(response -> {
                if (response.isSuccessful()) {
                    gameMemberNames.put(Objects.requireNonNull(response.body()).name(), g.owner());
                }
            }, Throwable::printStackTrace);
        }
    }


    private void searchLobby(String keyword, String host) {
        searchedGames.clear();
        searchOwners.clear();

        for (String key : gameMemberNames.keySet()) {
            if (key.toLowerCase().contains(host.toLowerCase().trim())) {
                searchOwners.add(gameMemberNames.get(key));
            }
        }

        searchedGames.setAll(games.stream().filter(game -> {
                    boolean lobby = game.name().toLowerCase().replaceAll(" ", "").contains(keyword.toLowerCase().replaceAll(" ", ""));
                    boolean searchHost = host.isBlank() | searchOwners.contains(game.owner());
                    return lobby && searchHost;
                }).sorted(Comparator.comparing(u -> u.name().startsWith(keyword) ? 0 : 1))
                .sorted(Comparator.comparing(u -> !u.started() ? 0 : 1))
                .collect(Collectors.toList()));

        if (searchedGames.isEmpty()) {
            noResultsFoundLabel.setVisible(true);
        }

        gameList.setItems(searchedGames);
    }


    @OnDestroy
    public void destroy() {
        if (subscriber != null) {
            subscriber.dispose();
            subscriber = null;
        }
        if (rootPane != null) {
            rootPane.getChildren().remove(gameListCreateGameCom);
        }
        games.clear();

        if (gameList != null) {
            gameList.setItems(null);
            gameList.setCellFactory(null);
            gameList = null;
        }

        if (Objects.nonNull(searchLobbyTextField) && Objects.nonNull(searchHostTextField)) {
            searchLobbyTextField.textProperty().removeListener(searchLobbyListener);
            searchHostTextField.textProperty().removeListener(searchHostListener);
        }
    }

    @OnClose
    public void onClose() {

        gameBox.setDisable(false);
        gameBox.setEffect(null);

        gameList.getItems().clear();

        if (rootPane != null) {
            rootPane.getChildren().remove(gameListCreateGameCom);
        }
    }


}