package de.uniks.stp25.controller;


import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.component.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Controller(view = "InGameScreen.fxml")
@Title("Out West - InGame")
public class InGameScreenController {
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
    public Button playerButton;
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
    public Button twoDButton;
    @FXML
    public Button threeDButton;
    @FXML
    public HBox diceComponentContainer;
    @FXML
    public Button buildButton;
    @FXML
    public Button skipButton;
    @FXML
    public Button chatButton;
    @FXML
    public ImageView logoView;
    @FXML
    VBox mainContent;

    @SubComponent
    @Inject
    GameBoardComponent gameBoardComponent;

    @SubComponent
    @Inject
    public MusicSettingComponent musicSettingComponent;
    @SubComponent
    @Inject
    GroupChatComponent groupChatComponent;

    @SubComponent
    @Inject
    public OwnResourcesComponent ownResourcesComponent;

    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameImageRepository inGameImageRepository;
    @SubComponent
    @Inject
    public DiceComponent diceComponent;

    @Param("gameId")
    public String currentGameId;
    @Param("gameDto")
    public GameDto gameDto;

    @Param("style")
    public String style;
    @SubComponent
    @Inject
    public InGamePlayerList inGamePlayerList;
    private boolean playerListVisible = false;

    @SubComponent
    @Inject
    LeaveGamePopUpComponent leaveGamePopUpComponent;

    @Inject
    public InGameScreenController() {
        // Default constructor for dependency injection
    }


    @OnRender
    public void renderLobbyScreen() {
        // add backgrund Image
        backgroundView.fitWidthProperty().bind(root.widthProperty());
        backgroundView.fitHeightProperty().bind(root.heightProperty());
        backgroundView.setImage(inGameImageRepository.getBackground(style));

        // add music player
        musicContainer.getChildren().add(musicSettingComponent);

        // add group logo
        logoView.setImage(Constants.LOGO_ICON);

        // disable the buttons based on the current style
        setDisabledProperty();

        twoDButton.setOnAction(this::onTwoDButtonClicked);
        threeDButton.setOnAction(this::onThreeDButtonClicked);

        playerListWrapper.setVisible(false);
        playerListWrapper.setManaged(false);
        playerButton.setVisible(true);
        playerButton.setManaged(true);

    }

    private void setDisabledProperty() {
        twoDButton.setDisable(style.equals(InGameImageRepository.TWO_D_STYLE));
        threeDButton.setDisable(style.equals(InGameImageRepository.THREE_D_STYLE));
    }

    @OnRender
    public void addGroupChatComponent() {
        rightPopupContainer.getChildren().add(groupChatComponent);
        groupChatComponent.setItem(this.gameDto);
        groupChatComponent.chatButton = this.chatButton;
        groupChatComponent.rootPane.setVisible(false);
        groupChatComponent.rootPane.setDisable(true);
    }

    public void onChatButtonClicked() {
        groupChatComponent.rootPane.setVisible(true);
        groupChatComponent.rootPane.setDisable(false);

        chatButton.setDisable(true);
        chatButton.setVisible(false);
    }

    @OnRender
    public void renderMapComponent() {
//        System.out.println("InGameScreenController: renderMapComponent() aufgerufen.");
        mapComponentContainer.getChildren().clear();

        gameBoardComponent.gameId = this.currentGameId;
//        System.out.println("InGameScreenController: gameBoardComponent.gameId gesetzt auf: " + gameBoardComponent.gameId);

        gameBoardComponent.init(); // Ensure this is called when gameId is set

        mapComponentContainer.getChildren().add(gameBoardComponent);

        VBox.setVgrow(gameBoardComponent, Priority.ALWAYS);
        gameBoardComponent.setMaxWidth(Double.MAX_VALUE);
        gameBoardComponent.setMaxHeight(Double.MAX_VALUE);

        gameBoardComponent.prefWidthProperty().bind(mapComponentContainer.widthProperty());
        gameBoardComponent.prefHeightProperty().bind(mapComponentContainer.heightProperty());

//        Platform.runLater(() -> {
//            System.out.println("InGameScreenController: Laufzeit-Größe mapComponentContainer (Parent von GameBoardComponent): w=" + mapComponentContainer.getWidth() + ", h=" + mapComponentContainer.getHeight());
//            System.out.println("InGameScreenController: Laufzeit-Größe GameBoardComponent (nach Bindings): w=" + gameBoardComponent.getWidth() + ", h=" + gameBoardComponent.getHeight());
//        });
    }

    @OnRender
    public void renderDiceComponent() {
        diceComponentContainer.getChildren().add(diceComponent);
        diceComponent.setItem(this.currentGameId);
    }

    @OnRender
    public void renderOwnRessourceComponent() {
        ownResourcesComponent.setImages(style);
        ownResourcesComponent.initOwnResourceListener(currentGameId, tokenStorage.getUserId());
        this.ownRessourceComponentContainer.getChildren().add(ownResourcesComponent);
    }


    public void renderInGameMemberComponent() {
        inGamePlayerList.setGameId(currentGameId);
        inGamePlayerList.setResourceStyle(style);
        inGamePlayerList.setOverlayPane(bubblePlaceholder);
        inGamePlayerList.loadPlayers();

        // give active player
       /* moveSubscription = movesApi.getExpectedMoves(currentGameId).subscribe(expectedMove -> {
            if (expectedMove.players() != null && !expectedMove.players().isEmpty()) {
                String currentUserId = expectedMove.players().get(0);
                Platform.runLater(() -> {
                    inGamePlayerList.setActivePlayer(currentUserId);
                });
            }
        });
        */

        Button closeButton = new Button("X");
        closeButton.setOnAction(e -> closePlayerList());
        StackPane.setAlignment(closeButton, Pos.TOP_RIGHT);
        closeButton.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        closeButton.getStyleClass().add("rembutton");

        Parent renderedList = inGamePlayerList.render();
        StackPane playerListWithClose = new StackPane(renderedList, closeButton);
        playerListWithClose.setMaxWidth(300);
        playerListWrapper.getChildren().setAll(playerListWithClose);
        playerListWrapper.setVisible(true);
        playerListWrapper.setManaged(true);
        playerListVisible = true;
    }

    @OnRender
    public void renderBuildingComponent() {
        // TODO add BuildingComponent, to show the Popup you can use the rightPopupContainer or root (the button is already available)
        // NOTE: rightPopupContainer has a maximum size of 300. This should not be changed, as it concerns the layout
    }

    @OnRender
    public void startFoundingPhase() {
        // TODO handle founding phase logic
    }

    private void onTwoDButtonClicked(ActionEvent actionEvent) {

        style = InGameImageRepository.TWO_D_STYLE;
        reloadView();
        setDisabledProperty();
        // TODO change Button look
    }

    private void onThreeDButtonClicked(ActionEvent actionEvent) {
        style = InGameImageRepository.THREE_D_STYLE;
        reloadView();
        setDisabledProperty();

        // TODO change Button look
    }


    public void reloadView() {
        backgroundView.setImage(inGameImageRepository.getBackground(style));
        gameBoardComponent.updateBoardVisualStyle(style);
        ownResourcesComponent.setImages(style);

        // TODO reload all images changed by 2D/3D
    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }

    public void onLeaveButtonClicked(MouseEvent mouseEvent) {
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
    private void closePlayerList() {
        playerListWrapper.setVisible(false);
        playerListWrapper.setManaged(false);
        playerListWrapper.getChildren().clear();

        playerButton.setVisible(true);
        playerButton.setManaged(true);
        bubblePlaceholder.getChildren().clear();

        playerListVisible = false;
    }
}
