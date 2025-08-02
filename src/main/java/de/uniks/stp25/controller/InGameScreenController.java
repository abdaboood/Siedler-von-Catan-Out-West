package de.uniks.stp25.controller;


import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.component.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.storage.UserSettings;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.PioneersTimer;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BoxBlur;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.*;
import java.util.function.Consumer;

import static de.uniks.stp25.service.sound.enums.SoundEffect.ROBBER_ACTIVATE;
import static de.uniks.stp25.service.sound.enums.SoundEffect.SKIP_ACTION;
import static de.uniks.stp25.util.InGameImageRepository.*;

@Controller(view = "InGameScreen.fxml")
@Title("Out West - InGame")
public class InGameScreenController {

    // ------ fxml objects ------ //

    @FXML
    public StackPane root;
    @FXML
    public ImageView backgroundView;
    @FXML
    public HBox musicContainer;
    @FXML
    public Text messageText;
    @FXML
    public Button leaveButton;
    @FXML
    public StackPane leftPopupContainer;
    @FXML
    public ImageView playerButton;
    @FXML
    public VBox playerListWrapper;
    @FXML
    public Pane bubblePlaceholder;
    @FXML
    public VBox mapComponentContainer;
    @FXML
    public HBox ownRessourceComponentContainer;
    @FXML
    public StackPane rightPopupContainer;
    @FXML
    public ImageView twoDButton;
    @FXML
    public ImageView threeDButton;
    @FXML
    public HBox diceComponentContainer;
    @FXML
    public ImageView buildButton;
    @FXML
    public Button skipButton;
    @FXML
    public Button chatButton;
    @FXML
    public ImageView logoView;
    @FXML
    public StackPane dropResourcesPopup;
    @FXML
    public StackPane robResourcesPopup;
    @FXML
    public ImageView tradeWindowButton;
    @FXML
    public ImageView newMessageImageView;
    @FXML
    public Button vicoryPointDisplayButton;
    @FXML
    public VBox inGameTimerContainer;
    @FXML
    public HBox soundEffectContainer;
    @FXML
    public ImageView devCardsButton;
    @FXML
    StackPane longestRoadPane;
    @FXML
    ImageView longestRoadOwnerAvatar;
    @FXML
    Label longestRoadOwnerName;
    @FXML
    VBox mainContent;
    @FXML
    ImageView boardImage;
    @FXML
    Button showCardsButton;
    @FXML
    StackPane popupLayer;
    @FXML
    ImageView largestArmyButton;
    // ------ Params ------ //

    @Param("gameId")
    public String currentGameId;
    @Param("gameDto")
    public GameDto gameDto;
    @Param("style")
    public String style;

    // ------ Subcomponents ------ //
    @SubComponent
    @Inject
    public LargestArmyComponent largestArmyComponent;
    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @SubComponent
    @Inject
    public OwnResourcesComponent ownResourcesComponent;
    @SubComponent
    @Inject
    public DiceComponent diceComponent;
    @SubComponent
    @Inject
    public BuildingComponent buildingComponent;
    @SubComponent
    @Inject
    public InGamePlayerList inGamePlayerList;
    @SubComponent
    @Inject
    GameBoardComponent gameBoardComponent;
    @SubComponent
    @Inject
    GroupChatComponent groupChatComponent;
    @SubComponent
    @Inject
    LeaveGamePopUpComponent leaveGamePopUpComponent;
    @SubComponent
    @Inject
    RobberComponent robberComponent;
    @SubComponent
    @Inject
    TradeMenuComponent tradeMenuComponent;
    @SubComponent
    @Inject
    TradeOfferPopUpComponent tradeOfferPopUpComponent;
    @SubComponent
    @Inject
    SoundEffectMuteComponent soundEffectMuteComponent;
    @SubComponent
    @Inject
    public DevelopmentCardsScreenComponent developmentCardsScreenCom;
    @SubComponent
    @Inject
    MonopolyCardComponent monopolyCardComponent;
    @SubComponent
    @Inject
    InformationComponent informationComponent;
    @SubComponent
    @Inject
    YearOfPlentyCardComponent yearOfPlentyCardComponent;

    // ------ Injections ------ //

    @Inject
    UserSettings userSettings;
    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    InGameImageRepository inGameImageRepository;
    @Inject
    Provider<VictoryPointMainComponent> victoryPointMainComponentProvider;
    @Inject
    Location location;
    @Inject
    SoundService soundService;

    // ------ Constants ------ //

    private final CompositeDisposable disposables = new CompositeDisposable();
    private final ObservableList<PlayerDto> allPlayers = FXCollections.observableArrayList();

    // ------ Variables ------ //

    VictoryPointMainComponent victoryPointMainComponent;
    boolean turnOrderSet = false;
    boolean foundingPhaseOver = false;
    boolean rolledSeven = false;
    String partnerId;
    String owner;
    private boolean playerListVisible = false;
    public String lastLongestRoadOwnerId;
    public PlayerDto longestRoadPlayer;
    private Pane mapWrapper;
    private double zoomLevel = 1.0;
    private double lastMouseX, lastMouseY;
    private boolean isPanning = false;
    public PauseTransition delay;
    int count = 1;
    private PioneersTimer rollTimer = null;
    private PioneersTimer buildTimer = null;
    private PioneersTimer currentTimer;
    private String largestArmyWinner = "";

    // ------ Constructor ------ //

    @Inject
    public InGameScreenController() {
        // Default constructor for dependency injection
    }

    // ------ Init Methods ------ //
    @OnInit
    public void initTimers() {
        // init timer variables
        UserSettings userSettings = tokenStorage.getUserSettings();

        // init roll timer
        if (userSettings.isRollTimeIsEnabled()) {
            rollTimer = new PioneersTimer(userSettings.getRollTime(), () -> diceComponent.rollDice());
        }

        // init build timer
        if (userSettings.isBuildTimeIsEnabled()) {
            buildTimer = new PioneersTimer(userSettings.getBuildTime(), this::skipButtonClicked);
        }
    }

    @OnInit
    public void init() {
        String gameId = gameDto._id();
        subscriber.subscribe(pioneersApi.getPlayers(gameId), response -> {
            if (response.isSuccessful() && response.body() != null) {
                allPlayers.setAll(response.body());
            } else {
                System.err.println("Failed to load players: " + response.code());
            }
        }, Throwable::printStackTrace);
    }

    // ------ Render Methods ------ //

    @OnRender
    public void renderInGameScreen() {
        // add background Image
        reloadBackground();

        // add music player
        musicContainer.getChildren().add(musicSettingComponent);
        if (soundEffectMuteComponent != null) {
            soundEffectContainer.getChildren().add(soundEffectMuteComponent);
        }

        // add group logo
        logoView.setImage(Constants.LOGO_ICON);

        // disable the buttons based on the current style
        setDisabledProperty();

        twoDButton.setOnMouseClicked(this::onTwoDButtonClicked);
        threeDButton.setOnMouseClicked(this::onThreeDButtonClicked);

        playerListWrapper.setVisible(false);
        playerListWrapper.setManaged(false);
        playerButton.setVisible(true);
        playerButton.setManaged(true);

        Label content = new Label(" Click To See Your Development \n   Cards Or To Buy One");
        content.setStyle("-fx-font-family: 'Ravie'; -fx-font-size: 10px;");
        PopOver popOver = new PopOver(content);
        popOver.setDetachable(false);
        popOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
        popOver.setAutoHide(true);

        showCardsButton.setOnMouseEntered(e -> popOver.show(showCardsButton));
        showCardsButton.setOnMouseExited(e -> popOver.hide());

        devCardsButton.setImage(inGameImageRepository.getDevCardsImages(BUTTON_CARDS_NAME));

        yearOfPlentyCardComponent.setOnFinished(() -> {
            applyGlobalBlur(false);
            messageText.setText("");
        });
        monopolyCardComponent.setOnFinished(() -> {
            applyGlobalBlur(false);
            messageText.setText("");
        });
    }

    @OnRender
    public void addRobPopup() {
        robResourcesPopup.setVisible(false);
    }

    @OnRender
    public void addDropPopup() {
        dropResourcesPopup.setVisible(false);
    }

    @OnRender
    public void addGroupChatComponent() {
        rightPopupContainer.getChildren().add(groupChatComponent);
        groupChatComponent.setItem(this.gameDto);
        groupChatComponent.chatButton = this.chatButton;
        groupChatComponent.rootPane.setVisible(false);
        groupChatComponent.rootPane.setDisable(true);
        newMessageImageView.setVisible(false);
        newMessageImageView.setDisable(true);

        subscriber.subscribe(eventListener.listen("games." + gameDto._id() + ".messages.*.*", Message.class), event -> {
            if (event.suffix().equals("created") && !event.data().sender().equals(tokenStorage.getUserId()) && !groupChatComponent.rootPane.isVisible()) {
                newMessageImageView.setVisible(true);
            }
        });
    }

    @OnRender
    public void renderMapComponent() {
        mapComponentContainer.getChildren().clear();

        gameBoardComponent.gameId = this.currentGameId;
        gameBoardComponent.init();

        mapWrapper = new Pane();
        mapWrapper.getChildren().add(gameBoardComponent);

        mapComponentContainer.getChildren().add(mapWrapper);

        VBox.setVgrow(mapWrapper, Priority.ALWAYS);

        mapWrapper.setMaxWidth(Double.MAX_VALUE);
        mapWrapper.setMaxHeight(Double.MAX_VALUE);
        mapWrapper.setMinWidth(0);
        mapWrapper.setMinHeight(0);
        mapWrapper.prefWidthProperty().bind(mapComponentContainer.widthProperty());
        mapWrapper.prefHeightProperty().bind(mapComponentContainer.heightProperty());

        mapWrapper.setStyle("-fx-background-color: transparent;");

        // GameBoardComponent Größe an Wrapper binden
        gameBoardComponent.setMaxWidth(Double.MAX_VALUE);
        gameBoardComponent.setMaxHeight(Double.MAX_VALUE);
        gameBoardComponent.prefWidthProperty().bind(mapWrapper.widthProperty());
        gameBoardComponent.prefHeightProperty().bind(mapWrapper.heightProperty());

        gameBoardComponent.redrawBoardBackground(style);

        setupZoomAndPan();

        gameBoardComponent.setHexClickListener(location -> {
            // Hier haben wir die volle Kontrolle über den Ablauf
            robberComponent.setLocation(location);
            Platform.runLater(() -> {
                robResourcesPopup.setVisible(robberComponent.isVisible());
                robResourcesPopup.getChildren().clear();
                robResourcesPopup.getChildren().add(robberComponent);

            });
        });
        robberComponent.setRobberPopupListener(() -> Platform.runLater(() -> {
            robResourcesPopup.setVisible(false);
        }));
    }

    @OnRender
    public void renderDiceComponent() {
        diceComponent.setInGamePlayerList(inGamePlayerList);
        diceComponentContainer.getChildren().add(diceComponent);
        diceComponent.setItem(this.currentGameId);

    }

    @OnRender
    public void renderLargestArmyComponent() {
        largestArmyComponent.inGameScreenController = this;
        root.getChildren().add(largestArmyComponent);
        largestArmyComponent.setVisibility(false);
        largestArmyComponent.setItem(this.currentGameId);

        largestArmyButton.setOnMouseClicked(event -> {
            largestArmyComponent.setVisibility(true);
            applyGlobalBlur(true);
        });

        subscriber.subscribe(eventListener.listen("games." + this.currentGameId + ".players.*.updated", PlayerDto.class), event -> {
            if (event.data().hasLargestArmy() && !event.data().userId().equals(largestArmyWinner)) {
                 largestArmyWinner = event.data().userId();
                 showBanner(inGameImageRepository.getBanner(LARGEST_ARMY_TYPE));
            }
        });
    }

    @OnRender
    public void renderOwnRessourceComponent() {
        ownResourcesComponent.setImages(style);
        ownResourcesComponent.initOwnResourceListener(currentGameId, tokenStorage.getUserId());
        this.ownRessourceComponentContainer.getChildren().add(ownResourcesComponent);
        ownResourcesComponent.ownResourceComponentRoot.prefWidthProperty().bind(ownRessourceComponentContainer.widthProperty());
    }

    @OnRender
    public void renderBuildingComponent() {
        rightPopupContainer.getChildren().add(buildingComponent);
        buildingComponent.setItem(this.currentGameId);
        buildingComponent.root.setVisible(false);
        buildButton.setOnMouseClicked(event -> {
            buildingComponent.root.setVisible(!buildingComponent.root.isVisible());

            //cloe Groupchat-Window
            groupChatComponent.rootPane.setVisible(false);
            groupChatComponent.rootPane.setDisable(true);
        });
        // NOTE: rightPopupContainer has a maximum size of 300. This should not be changed, as it concerns the layout
    }

    @OnRender
    public void renderVictoryPoints() {
        // creates a VictoryPointMainComponent
        victoryPointMainComponent = app.initAndRender(victoryPointMainComponentProvider.get(), Map.of("gameId", currentGameId, "parentController", this), subscriber);
        root.getChildren().add(victoryPointMainComponent);
        victoryPointMainComponent.setVisibility(false);

        // sets the button to display the VictoryPointMainComponent
        vicoryPointDisplayButton.setOnAction(event -> {
            victoryPointMainComponent.setVisibility(true);
        });
    }

    @OnRender
    public void renderGameStatusDisplay() {
        showBanner(inGameImageRepository.getBanner(FOUNDING_PHASE_BEGINS_BANNER_TYPE));

        disposables.add(pioneersApi.getState(currentGameId).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                List<ExpectedMoveDto> moves = response.body().expectedMoves();
                if (!moves.isEmpty()) {
                    ExpectedMoveDto nextMove = moves.getFirst();
                    updateGameMessage(nextMove);
                }
            }
        }));

        subscriber.subscribe(eventListener.listen("games." + currentGameId + ".state.updated", StateDto.class), event -> {
            List<ExpectedMoveDto> moves = event.data().expectedMoves();
            if (!moves.isEmpty()) {
                ExpectedMoveDto nextMove = moves.getFirst();
                updateGameMessage(nextMove);
                dropEvent(nextMove);
            }
        });
    }

    @OnRender
    public void skipButtonEffekt() {
        skipButton.setStyle("-fx-opacity: 0.5");
        subscriber.subscribe(eventListener.listen("games." + this.currentGameId + ".state.*", StateDto.class), event -> {
            List<ExpectedMoveDto> moves = event.data().expectedMoves();
            if (!moves.isEmpty()) {
                ExpectedMoveDto nextMove = moves.getFirst();
                if (nextMove.action().equals("build") && nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    skipButton.setStyle("-fx-opacity: 1");
                } else {
                    skipButton.setStyle("-fx-opacity: 0.5");
                }
            }
        });
    }

    @OnRender
    public void applyTimerVisuals() {
        inGameTimerContainer.setTranslateY(5);

        // render roll timer
        if (rollTimer != null) {
            rollTimer.getProgressBar().prefWidthProperty().bind(inGameTimerContainer.widthProperty());
            rollTimer.getProgressBar().prefHeightProperty().bind(inGameTimerContainer.heightProperty());
        }

        // render build timer
        if (buildTimer != null) {
            buildTimer.getProgressBar().prefWidthProperty().bind(inGameTimerContainer.widthProperty());
            buildTimer.getProgressBar().prefHeightProperty().bind(inGameTimerContainer.heightProperty());
        }
    }

    // ------ Methods ------ //

    private void setDisabledProperty() {
        if (style.equals(TWO_D_STYLE)) {
            twoDButton.setImage(Constants._2D_ACTIVE_ICON);
            threeDButton.setImage(Constants._3D_INACTIVE_ICON);
        } else {
            twoDButton.setImage(Constants._2D_INACTIVE_ICON);
            threeDButton.setImage(Constants._3D_ACTIVE_ICON);
        }
    }

    public void dropEvent(ExpectedMoveDto nextMove) {
        if (nextMove.action().equals("drop")) {
            if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                if (count == 1) {
                    count = 2;
                    dropResourcesPopup.getChildren().clear();
                    dropResourcesPopup.getChildren().add(robberComponent);
                    dropResourcesPopup.setVisible(true);
                }
                robberComponent.updateGameState();
            }
        } else {
            count = 1;
            dropResourcesPopup.setVisible(false);
        }
    }

    public void onChatButtonClicked() {
        newMessageImageView.setVisible(false);
        chatButton.setStyle("-fx-background-color: white");

        groupChatComponent.rootPane.setVisible(!groupChatComponent.rootPane.isVisible());
        groupChatComponent.rootPane.setDisable(!groupChatComponent.rootPane.isDisabled());

        //close Build-Window
        buildingComponent.root.setVisible(false);
    }

    private void setupZoomAndPan() {
        mapWrapper.setOnScroll(e -> {
            // 🚫 MINI-EVENTS IGNORIEREN (Linux-Chaos stoppen)
            if (Math.abs(e.getDeltaY()) < 5) {
                return;
            }

            // 🎯 FESTE ZOOM-FAKTOREN (kein getDeltaY() mehr)
            double zoomFactor = e.getDeltaY() > 0 ? 1.05 : 0.95;

            double newZoom = zoomLevel * zoomFactor;

            double containerWidth = mapComponentContainer.getWidth();
            double containerHeight = mapComponentContainer.getHeight();
            double mapWidth = gameBoardComponent.getWidth();
            double mapHeight = gameBoardComponent.getHeight();

            double minZoom = Math.max(containerWidth / mapWidth, containerHeight / mapHeight);
            double maxZoom = 6.0;

            if (newZoom >= minZoom && newZoom <= maxZoom) {
                // Maus-Position relativ zum mapWrapper
                double mouseX = e.getX();
                double mouseY = e.getY();

                // Aktueller Zoom-Faktor
                double oldZoom = zoomLevel;

                // Punkt vor Zoom in ursprüngliche Koordinaten umrechnen
                double pointX = (mouseX - mapWrapper.getTranslateX()) / oldZoom;
                double pointY = (mouseY - mapWrapper.getTranslateY()) / oldZoom;

                // Zoom setzen
                mapWrapper.setScaleX(newZoom);
                mapWrapper.setScaleY(newZoom);
                zoomLevel = newZoom;

                // Neue Translation berechnen
                double newTranslateX = mouseX - pointX * newZoom;
                double newTranslateY = mouseY - pointY * newZoom;

                // Pan-Limits anwenden
                double scaledMapWidth = gameBoardComponent.getWidth() * newZoom;
                double scaledMapHeight = gameBoardComponent.getHeight() * newZoom;
                double maxPanX = Math.max(0, (scaledMapWidth - containerWidth) / 2);
                double maxPanY = Math.max(0, (scaledMapHeight - containerHeight) / 2);

                newTranslateX = Math.max(-maxPanX, Math.min(maxPanX, newTranslateX));
                newTranslateY = Math.max(-maxPanY, Math.min(maxPanY, newTranslateY));

                mapWrapper.setTranslateX(newTranslateX);
                mapWrapper.setTranslateY(newTranslateY);
            }
        });

        mapWrapper.setOnMousePressed(e -> {
            if (e.isPrimaryButtonDown()) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
                isPanning = true;
            }
        });

        double panSensitivity = 1.1;

        mapWrapper.setOnMouseDragged(e -> {
            if (isPanning) {
                double deltaX = e.getX() - lastMouseX;
                double deltaY = e.getY() - lastMouseY;

                deltaX *= panSensitivity;
                deltaY *= panSensitivity;

                double newTranslateX = mapWrapper.getTranslateX() + deltaX;
                double newTranslateY = mapWrapper.getTranslateY() + deltaY;

                double scaledMapWidth = gameBoardComponent.getWidth() * zoomLevel;
                double scaledMapHeight = gameBoardComponent.getHeight() * zoomLevel;
                double containerWidth = mapComponentContainer.getWidth();
                double containerHeight = mapComponentContainer.getHeight();

                double maxPanX = Math.max(0, (scaledMapWidth - containerWidth) / 2);
                double maxPanY = Math.max(0, (scaledMapHeight - containerHeight) / 2);

                if (newTranslateX >= -maxPanX && newTranslateX <= maxPanX) {
                    mapWrapper.setTranslateX(newTranslateX);
                }
                if (newTranslateY >= -maxPanY && newTranslateY <= maxPanY) {
                    mapWrapper.setTranslateY(newTranslateY);
                }

                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        mapWrapper.setOnMouseReleased(e -> {
            if (isPanning) {
                isPanning = false;
            }
        });
    }

    public void renderInGameMemberComponent() {
        inGamePlayerList.setGameId(currentGameId);
        inGamePlayerList.setResourceStyle(style);
        inGamePlayerList.setOverlayPane(bubblePlaceholder);
        inGamePlayerList.loadPlayers();


        Button closeButton = new Button("X");
        closeButton.setOnAction(e -> closePlayerList());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        closeButton.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        closeButton.getStyleClass().add("rembutton");

        Parent renderedList = inGamePlayerList.render();
        StackPane playerListWithClose = new StackPane(renderedList, closeButton);
        playerListWithClose.setMaxWidth(200);
        playerListWrapper.setMaxWidth(200);
        playerListWrapper.getChildren().setAll(playerListWithClose);
        playerListWrapper.setVisible(true);
        playerListWrapper.setManaged(true);
        playerListVisible = true;
    }

    private void updateGameMessage(ExpectedMoveDto nextMove) {
        // remove old timer
        updateTimers(null);

        switch (nextMove.action()) {
            case "founding-roll" -> {
                //hide build-popUp
                buildingComponent.root.setVisible(false);

                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    //show roll timer
                    updateTimers(rollTimer);

                    messageText.setText("make your founding roll");

                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is making their founding roll");
                        }
                    }));
                }
            }
            case "founding-settlement-1" -> {
                if (!turnOrderSet) {
                    turnOrderSet = true;
                    Platform.runLater(() -> showBanner(inGameImageRepository.getBanner(TURN_ORDER_SET_BANNER_TYPE)));
                }
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("place a bar on the board");
                    //show build-popUp
                    buildingComponent.root.setVisible(true);
                    //cloe Groupchat-Window
                    groupChatComponent.rootPane.setVisible(false);
                    groupChatComponent.rootPane.setDisable(true);

                } else {
                    buildingComponent.root.setVisible(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing their first settlement");
                        }
                    }));
                }
            }
            case "founding-road-1" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Place a road on the board");
                    //show build-popUp
                    buildingComponent.root.setVisible(true);
                    //cloe Groupchat-Window
                    groupChatComponent.rootPane.setVisible(false);
                    groupChatComponent.rootPane.setDisable(true);
                } else {
                    buildingComponent.root.setVisible(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing their first road");
                        }
                    }));
                }
            }
            case "founding-road-2" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Place a road on the board");
                    //show build-popUp
                    buildingComponent.root.setVisible(true);
                    //cloe Groupchat-Window
                    groupChatComponent.rootPane.setVisible(false);
                    groupChatComponent.rootPane.setDisable(true);
                } else {
                    buildingComponent.root.setVisible(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing their second road");
                        }
                    }));
                }
            }
            case "founding-settlement-2" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Place a bar on the board");
                    //show build-popUp
                    buildingComponent.root.setVisible(true);
                    //cloe Groupchat-Window
                    groupChatComponent.rootPane.setVisible(false);
                    groupChatComponent.rootPane.setDisable(true);
                } else {
                    buildingComponent.root.setVisible(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing their second settlement");
                        }
                    }));
                }
            }
            case "roll" -> {
                //hide build-popUp
                buildingComponent.root.setVisible(false);


                if (!foundingPhaseOver) {
                    foundingPhaseOver = true;
                    Platform.runLater(() -> showBanner(inGameImageRepository.getBanner(FOUNDING_PHASE_OVER_BANNER_TYPE)));
                }
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    //show roll timer
                    updateTimers(rollTimer);

                    messageText.setText("Roll your dice");
                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is rolling their dice");
                        }
                    }));
                }
            }
            case "build" -> {
                if (userSettings.isKnightCardUsed()) {
                    userSettings.setKnightCardUsed(false);
                }
                rolledSeven = false;
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    //show build timer
                    updateTimers(buildTimer);

                    messageText.setText("You may place a building or end your turn");
                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing a building");
                        }
                    }));
                }
            }
            case "drop" -> {
                if (!rolledSeven && !userSettings.isKnightCardUsed()) {
                    rolledSeven = true;
                    Platform.runLater(() -> showBanner(inGameImageRepository.getBanner(ROBBER_ACTIVATED_BANNER_TYPE)));
                }
                //hide build-popUp
                buildingComponent.root.setVisible(false);

                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Drop Your Resources");
                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is dropping his resources");
                        }
                    }));
                }
            }
            case "rob" -> {
                buildingComponent.root.setVisible(false);

                checkIfLastMoveWasKnight(nextMove.players().getFirst(), wasKnight -> {
                    if (!rolledSeven && !wasKnight) {
                        rolledSeven = true;
                        Platform.runLater(() -> {
                            if (soundService != null) {
                                try {
                                    soundService.play(ROBBER_ACTIVATE);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                            showBanner(inGameImageRepository.getBanner(ROBBER_ACTIVATED_BANNER_TYPE));
                        });
                    }
                });

                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Rob A Player");
                } else {
                    boolean knightUsed1 = userSettings.isKnightCardUsed();
                    userSettings.setKnightCardUsed(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst())
                            .subscribe(response -> {
                                if (response.isSuccessful()) {
                                    String userName = Objects.requireNonNull(response.body()).name();
                                    String msg = knightUsed1
                                            ? userName + " is using a knight card to rob a player"
                                            : userName + " is robbing";

                                    messageText.setText(msg);
                                }
                            }));
                }
            }
            case "build-road" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("Place 2 Roads on the Board!");
                    //hide devCardMenu
                    this.root.getChildren().remove(developmentCardsScreenCom);
                    this.backgroundView.setEffect(null);
                    this.mainContent.setDisable(false);
                    this.mainContent.setEffect(null);

                    //show build-popUp
                    buildingComponent.root.setVisible(true);
                } else {
                    buildingComponent.root.setVisible(false);
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is placing a road");
                        }
                    }));
                }
            }
            case "monopoly" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("");
                    //hide devCardMenu
                    this.root.getChildren().remove(developmentCardsScreenCom);
                    if (!this.root.getChildren().contains(monopolyCardComponent)) {
                        applyGlobalBlur(true);
                        this.root.getChildren().add(monopolyCardComponent);
                        monopolyCardComponent.setImages(style);
                        ownResourcesComponent.setVisible(true);
                        monopolyCardComponent.setNodes(backgroundView, mainContent);
                    }

                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " chooses a Resource to take away from You");
                        }
                    }));
                }
            }
            case "knight" -> {
                userSettings.setKnightCardUsed(true);
            }
            case "year-of-plenty" -> {
                if (nextMove.players().getFirst().equals(tokenStorage.getUserId())) {
                    messageText.setText("");

                    this.root.getChildren().remove(developmentCardsScreenCom);

                    if (!this.root.getChildren().contains(yearOfPlentyCardComponent)) {
                        applyGlobalBlur(true);
                        this.root.getChildren().add(yearOfPlentyCardComponent);
                        yearOfPlentyCardComponent.setImages(style);
                        yearOfPlentyCardComponent.setDevScreen(developmentCardsScreenCom);
                        yearOfPlentyCardComponent.setOnFinished(() -> {
                            messageText.setText("");
                        });

                        yearOfPlentyCardComponent.setup();

                        ownResourcesComponent.setVisible(true);
                    }
                } else {
                    disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), nextMove.players().getFirst()).subscribe(response -> {
                        if (response.isSuccessful()) {
                            String userName = Objects.requireNonNull(response.body()).name();
                            messageText.setText(userName + " is using Year-Of-Plenty Card");
                        }
                    }));
                }
            }

        }
    }

    private void updateTimers(@Nullable PioneersTimer nextTimer) {
        Platform.runLater(() -> {
            if (currentTimer != null) {
                currentTimer.stop();
                inGameTimerContainer.getChildren().remove(currentTimer.getProgressBar());
            }
            currentTimer = nextTimer;
            if (currentTimer != null) {
                inGameTimerContainer.getChildren().add(currentTimer.getProgressBar());
                currentTimer.start();
            }
        });
    }

    void showBanner(Image image) {
        double duration = 2; //TODO CHANGE BEFORE JAR Release old val 2
        double fadingDuration = 0.5;//TODO CHANGE BEFORE JAR Release old val 0.5

        applyGlobalFadingBlur(duration, fadingDuration);

        ImageView banner = new ImageView(image);
        root.getChildren().add(banner);
        banner.fitWidthProperty().bind(root.widthProperty().multiply(0.6));
        banner.fitHeightProperty().bind(root.heightProperty().multiply(0.6));

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(fadingDuration), banner);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(2);
        fadeIn.setInterpolator(Interpolator.EASE_IN);

        delay = new PauseTransition(Duration.seconds(duration));
        delay.setOnFinished(event -> {
            FadeTransition fadeOut = new FadeTransition(Duration.seconds(fadingDuration), banner);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setInterpolator(Interpolator.EASE_OUT);
            fadeOut.setOnFinished(e -> root.getChildren().remove(banner));
            fadeOut.play();
        });

        fadeIn.setOnFinished(event -> delay.play());
        fadeIn.play();
    }

    public void checkIfLastMoveWasKnight(String playerId, Consumer<Boolean> callback) {
        disposables.add(pioneersApi.getMoves(currentGameId, null).subscribe(response -> {
            if (response.isSuccessful() && response.body() != null) {
                List<MoveDto> allMoves = response.body();
                Collections.reverse(allMoves); // neueste zuerst

                for (MoveDto move : allMoves) {
                    if (!move.userId().equals(playerId)) continue;

                    // Ritterkarte genutzt?
                    if ("build".equals(move.action()) && "knight".equals(move.developmentCard())) {
                        callback.accept(true);
                        return;
                    }

                    // 7 gewürfelt?
                    if ("roll".equals(move.action()) && move.roll() == 7) {
                        callback.accept(false);
                        return;
                    }
                }
            }

            // Wenn keine Info verfügbar, lieber Banner anzeigen
            callback.accept(false);
        }, err -> {
            System.err.println("Fehler beim Abrufen der letzten Züge: " + err.getMessage());
            callback.accept(false);
        }));
    }



    public void applyGlobalBlur(boolean enable) {
        GaussianBlur blur = enable ? new GaussianBlur(10) : null;
        backgroundView.setEffect(blur);
        mainContent.setEffect(blur);
        mainContent.setDisable(enable);
    }

    public void applyGlobalFadingBlur(double blurDuration, double fadingDuration) {
        int minBlur = 0;
        int maxBlur = 10;

        GaussianBlur blur = new GaussianBlur();
        backgroundView.setEffect(blur);
        mainContent.setEffect(blur);
        mainContent.setDisable(true);

        Timeline timeline = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(blur.radiusProperty(), minBlur)), new KeyFrame(Duration.seconds(fadingDuration), new KeyValue(blur.radiusProperty(), maxBlur)), new KeyFrame(Duration.seconds(fadingDuration + blurDuration), new KeyValue(blur.radiusProperty(), maxBlur)), new KeyFrame(Duration.seconds(fadingDuration * 2 + blurDuration), new KeyValue(blur.radiusProperty(), minBlur)));
        timeline.play();
        timeline.setOnFinished(event -> {
            backgroundView.setEffect(null);
            mainContent.setEffect(null);
            mainContent.setDisable(false);
        });
    }

    private void onTwoDButtonClicked(MouseEvent mouseEvent) {

        style = TWO_D_STYLE;
        reloadView();
        setDisabledProperty();
    }

    private void onThreeDButtonClicked(MouseEvent mouseEvent) {
        style = THREE_D_STYLE;
        reloadView();
        setDisabledProperty();

        System.out.println("GameId: " + tokenStorage.getGameId());
        System.out.println(tokenStorage.getAccessToken());
        System.out.println("User: " + tokenStorage.getUserId());
    }

    public void reloadView() {
        reloadBackground();
        gameBoardComponent.updateBoardVisualStyle(style);
        gameBoardComponent.redrawBoardBackground(style);
        ownResourcesComponent.setImages(style);
        buildingComponent.setImages(style);
        inGamePlayerList.setStyle(style);
        robberComponent.setResourcesImages(style);
        monopolyCardComponent.setImages(style);

        // TODO reload all images changed by 2D/3D
    }

    private void reloadBackground() {
        BackgroundImage backgroundImage = new BackgroundImage(inGameImageRepository.getBackground(style), BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(1.0, 1.0, true, true, false, false));
        root.setBackground(new Background(backgroundImage));
    }

    public void onLeaveButtonClicked() {
        leaveGamePopUpComponent.setOnClose(() -> {
            root.getChildren().remove(leaveGamePopUpComponent);
            mainContent.setDisable(false);
            mainContent.setEffect(null);
        });
        if (!root.getChildren().contains(leaveGamePopUpComponent)) {
            root.getChildren().add(leaveGamePopUpComponent);
        }
        leaveGamePopUpComponent.toFront();
        mainContent.setDisable(true);
    }

    @FXML
    public void onPlayerButtonClicked() {
        if (!playerListVisible) {
            playerButton.setVisible(false);
            playerButton.setManaged(false);

            renderInGameMemberComponent();
        }
    }

    public void skipButtonClicked() {
        subscriber.subscribe(pioneersApi.getState(this.currentGameId), stateDtoResponse -> {
            if (stateDtoResponse.isSuccessful() && stateDtoResponse.body() != null) {
                String currentMove = stateDtoResponse.body().expectedMoves().getFirst().action();
                String currentPlayer = stateDtoResponse.body().expectedMoves().getFirst().players().getFirst();
                if (currentMove.equals("build") && tokenStorage.getUserId().equals(currentPlayer)) {
                    subscriber.subscribe(pioneersApi.postMove(this.currentGameId, currentMove, null), response -> {
                        if (soundService != null) {
                            try {
                                soundService.play(SKIP_ACTION);
                            } catch (Exception e) {
                                System.err.println("Fehler beim Abspielen des Sounds: " + e);
                            }
                        }
                    }, Throwable::printStackTrace);
                }
            }
        }, Throwable::printStackTrace);
    }

    public void showTradeWindow() {

        if (foundingPhaseOver) {
            root.getChildren().add(tradeMenuComponent);
            tradeMenuComponent.prefWidthProperty().bind(root.widthProperty().multiply(0.4));
            tradeMenuComponent.prefHeightProperty().bind(root.heightProperty().multiply(0.4));
            GaussianBlur blur = new GaussianBlur();
            backgroundView.setEffect(blur);
            mainContent.setEffect(blur);
            mainContent.setDisable(true);

            tradeMenuComponent.setDisableBlur(backgroundView, mainContent);
        } else {
            PopOver pop = new PopOver(new Label("Trading only possible after founding phase"));
            pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            Platform.runLater(() -> pop.show(tradeWindowButton));
        }

    }

    private void closePlayerList() {
        playerListWrapper.setVisible(false);
        playerListWrapper.setManaged(false);
        playerListWrapper.getChildren().clear();
        playerButton.setVisible(true);
        playerButton.setManaged(true);
        bubblePlaceholder.getChildren().clear();
        playerListVisible = false;
    }

    //_______________________________TradeOfferPopUpController______________________________________
    @OnRender
    public void renderTradeOfferPopUp() {

        // initial check
        subscriber.subscribe(eventListener.listen("games." + this.currentGameId + ".moves.*.created", MoveDto.class), event -> {
            if (event.data().action().equals("build") && (event.data().resources() != null && (event.data().resources().ore() != 0 || event.data().resources().wool() != 0 || event.data().resources().grain() != 0 || event.data().resources().brick() != 0 || event.data().resources().lumber() != 0))) {
                getOfferResources(resourceDto -> Platform.runLater(() -> showTradePopup(resourceDto)));
            } else {
                Platform.runLater(this::hideTradePopup);
            }
        });
    }

    private void showTradePopup(ResourceCountDto resourceDto) {
        if (!owner.equals(tokenStorage.getUserId()) && (Objects.isNull(partnerId) || partnerId.equals(tokenStorage.getUserId()))) {

            tradeOfferPopUpComponent.init(resourceDto, style, owner);
            if (!rightPopupContainer.getChildren().contains(tradeOfferPopUpComponent)) {
                rightPopupContainer.getChildren().add(tradeOfferPopUpComponent);
                StackPane.setAlignment(tradeOfferPopUpComponent, Pos.BOTTOM_RIGHT);
                StackPane.setMargin(tradeOfferPopUpComponent, new Insets(360, 10, 0, 0));
            }
            tradeOfferPopUpComponent.toFront();
        }
    }

    private void hideTradePopup() {
        if (rightPopupContainer.getChildren().remove(tradeOfferPopUpComponent)) {
            tradeOfferPopUpComponent = null;
        }
    }

    public void getOfferResources(Consumer<ResourceCountDto> callback) {
        disposables.add(pioneersApi.getMoves(currentGameId, null).subscribe(response -> {
            if (response.body() != null) {
                partnerId = response.body().getLast().partner();
                owner = response.body().getLast().userId();
                var m = response.body().getLast().resources();
                ResourceCountDto dto = new ResourceCountDto(m.grain(), m.brick(), m.ore(), m.lumber(), m.wool());
                callback.accept(dto);
            } else {
                System.err.println("Failed to load moves: " + response.message());
            }
        }, err -> System.err.println("Error fetching moves: " + err.getMessage())));
    }
//_______________________________TradeOfferPopUpController______________________________________

    // __________________________________ShowLongestRoadWinner___________________________________


    @OnRender
    public void setupLongestRoadListener() {
        String gameId = gameDto._id();
        // Get all players in the game
        subscriber.subscribe(eventListener.listen("games." + gameId + ".players.*.*", PlayerDto.class), event -> Platform.runLater(() -> {
            switch (event.suffix()) {
                case "created" -> allPlayers.add(event.data());
                case "updated" ->
                        allPlayers.replaceAll(p -> p.userId().equals(event.data().userId()) ? event.data() : p);
                case "deleted" -> allPlayers.removeIf(p -> p.userId().equals(event.data().userId()));
            }
            updateLongestRoadWinner();
            try {
                checkForGameWinner();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }));
    }

    public void updateLongestRoadWinner() {

        Optional<PlayerDto> maybeWinner = allPlayers.stream().filter(p -> p.longestRoad() >= 5).max(Comparator.comparingDouble(PlayerDto::longestRoad));

        if (maybeWinner.isEmpty()) {
            return;
        }

        longestRoadPlayer = maybeWinner.get();


        subscriber.subscribe(usersApi.getUser(tokenStorage.getAccessToken(), longestRoadPlayer.userId()), response -> {
            if (response.isSuccessful() && response.body() != null) {
                UserDto user = response.body();
                Platform.runLater(() -> {
                    // Needed to avoid showing the longest-road banner multiple times for the same player
                    if (longestRoadPlayer.userId().equals(lastLongestRoadOwnerId)) {
                        return;
                    }
                    showBanner(inGameImageRepository.getBanner(LONGEST_ROAD_WIN_BANNER_TYPE));

                    try {
                        longestRoadOwnerAvatar.setImage(new Image(user.avatar()));
                    } catch (Exception e) {
                        longestRoadOwnerAvatar.setImage(inGameImageRepository.DEFAULT);
                    }

                    longestRoadOwnerName.setText(user.name());
                    longestRoadPane.setVisible(true);
                    lastLongestRoadOwnerId = longestRoadPlayer.userId();
                });
            } else {
                System.err.println("Failed to load user info: " + response.code());
            }
        });
    }
// __________________________________ShowLongestRoadWinner___________________________________

    // __________________________________GameWinnerListener___________________________________
    public void checkForGameWinner() throws InterruptedException {
        Optional<PlayerDto> maybeWinner = allPlayers.stream().filter(p -> p.victoryPoints() >= (double) gameDto.settings().victoryPoints()).findFirst();
        if (maybeWinner.isEmpty()) {
            return;
        }
        showBanner(inGameImageRepository.getBanner(GAME_OVER_BANNER_TYPE));

        // Wait 2 seconds before switching to GameOver screen
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(event -> app.show("/gameOverScreen", Map.of("gameDto", gameDto)));
        pause.play();
    }
// __________________________________GameWinnerListener___________________________________

    @FXML
    public void showCardsButtonOnClicked() {
        developmentCardsScreenCom.inGamePane = this.root;
        developmentCardsScreenCom.inGameBackground = this.backgroundView;
        developmentCardsScreenCom.inGameContent = this.mainContent;
        subscriber.subscribe(pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()), response -> {
            if (response.isSuccessful() && response.body() != null) {
                developmentCardsScreenCom.setPlayerAndBuyButtonImageAndStyle(response.body(), style);
            } else {
                System.err.println("Failed to load development cards: " + response.code());
            }
        }, Throwable::printStackTrace);
        this.backgroundView.setEffect(new BoxBlur(10, 10, 3));
        this.mainContent.setDisable(true);
        this.mainContent.setEffect(new BoxBlur(10, 10, 3));

        this.root.getChildren().add(developmentCardsScreenCom);
    }

// __________________________________InformationWindow___________________________________

    public void showInformation(){
        root.getChildren().add(informationComponent);
        GaussianBlur blur = new GaussianBlur();
        backgroundView.setEffect(blur);
        mainContent.setEffect(blur);
        mainContent.setDisable(true);
        informationComponent.setDisableBlur(backgroundView, mainContent);
    }

    // ------ Destroy Methods ------ //

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
        disposables.dispose();
    }


}