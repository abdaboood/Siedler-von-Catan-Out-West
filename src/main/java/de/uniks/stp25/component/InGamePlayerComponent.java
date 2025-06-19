package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;

import javafx.scene.layout.Pane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;

import java.io.IOException;

@Component(view = "InGamePlayer.fxml")
public class InGamePlayerComponent extends HBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    public ImageView avatarImageView;
    @FXML
    public Label playerNameLabel;
    @FXML
    public Label playerNumberLabel;
    @FXML
    public ImageView chestIcon;

    @Inject
    PioneersApi pioneersApi;

    private String gameId;
    @Inject
    UsersApi usersApi;
    @Inject
    TokenStorage tokenStorage;

    @Inject App app;



    private PlayerDto player;

    private String resourceStyle;
    private Pane bubblePlaceholder;


    @Inject
    Provider<ResourcePopupComponent> popupProvider;
    private boolean popupVisible = false;

    private ResourcePopupComponent popup;
    private String activePlayerId;

    public void setActivePlayerId(String activePlayerId) {
        this.activePlayerId = activePlayerId;
    }

    public void setOverlayPane(Pane bubblePlaceholder) {
        this.bubblePlaceholder = bubblePlaceholder;
    }


    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
    public void setResourceStyle(String style) {
        this.resourceStyle = style;
    }

    @Inject
    public InGamePlayerComponent(){}

    @FXML
    public void initialize() {
        System.out.println("[DEBUG] InGamePlayerComponent initialized");
        chestIcon.setOnMouseClicked(event -> {
            System.out.println("[DEBUG] Chest icon clicked");
            fetchResourcesFromServer();
        });
    }
    @Override
    public void setItem(@NotNull PlayerDto playerDto) {
        System.out.println("[DEBUG] setItem called for player: " + playerDto.userId());
        this.player = playerDto;

        // Set background color
        this.setStyle("-fx-background-color: " + playerDto.color() + "; -fx-border-color: black; -fx-padding: 10;");

        // Set turn order 0 first
        playerNumberLabel.setText(" #0");

        // Get name + avatar
        usersApi.getUser(tokenStorage.getAccessToken(), playerDto.userId()).subscribe(res -> {
            if (res.isSuccessful()) {
                Platform.runLater(() -> {
                    playerNameLabel.setText(res.body().name());
                    avatarImageView.setImage(new Image(
                            res.body().avatar() != null ? res.body().avatar() : "default.png"
                    ));
                });
            }
        });

        chestIcon.setOnMouseClicked(event -> {
            showResourcePopup(playerDto.resources());
        });
        // active player highlighting
        if (player.userId().equals(activePlayerId)) {
            this.setStyle(this.getStyle() + "; -fx-effect: dropshadow(gaussian, yellow, 20, 0.5, 0, 0);");
        } else {
            this.setStyle("-fx-background-color: " + player.color() + "; -fx-border-color: black; -fx-padding: 10;");
        }

    }
    private void fetchResourcesFromServer() {
        if (gameId == null || player == null) {
            System.out.println("[DEBUG] gameId or player is null");
            return;
        }

        System.out.println("[DEBUG] Fetching resources for player " + player.userId());

        pioneersApi.getPlayer(gameId, player.userId()).subscribe(response -> {
            System.out.println("[DEBUG] API response received");
            if (response.isSuccessful()) {
                System.out.println("[DEBUG] Player resources fetched successfully");
                ResourceDto latestResources = response.body().resources();
                Platform.runLater(() -> {
                    System.out.println("[DEBUG] Showing resource popup on UI thread");
                    showResourcePopup(latestResources);
                });
            } else {
                System.err.println("[ERROR] Could not load player resources");
            }
        });
    }

    private void showResourcePopup(ResourceDto resources) {
        if (bubblePlaceholder == null) return;

        if (bubblePlaceholder.getChildren().contains(popup)) {
            bubblePlaceholder.getChildren().remove(popup);
            popup = null;
            return;
        }

        popup = popupProvider.get();
        app.initAndRender(popup);


        // Übergib resourceStyle und ressourcen
        popup.setImages(resourceStyle);
        popup.setResources(resources);
        //Popup in die UI einfügen
        bubblePlaceholder.getChildren().clear();
        bubblePlaceholder.getChildren().add(popup);
        popupVisible = true;
        System.out.println("[DEBUG] Resource popup shown with resources: " + resources);
        // Positioniere das Popup relativ zum Avatar-Icon

        // 1. Berechne die Bounds des chestIcon in der Szene
        Bounds sceneBounds = chestIcon.localToScene(chestIcon.getBoundsInLocal());
        System.out.println("[DEBUG] chestIcon sceneBounds: " + sceneBounds);

// 2. Wandle die Szene-Koordinaten um in Koordinaten relativ zum bubblePlaceholder
        Point2D localToBubble = bubblePlaceholder.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());
        System.out.println("[DEBUG] Converted to bubblePlaceholder local: " + localToBubble);

// 3. Berechne mittlere Y-Position
        double chestCenterY = localToBubble.getY() + sceneBounds.getHeight() / 2 + 24;
        double popupHeight = popup.getPrefHeight();
        double layoutY = chestCenterY - popupHeight / 2;

// 4. Berechne X-Position (rechts neben Icon)
        double layoutX = localToBubble.getX() + sceneBounds.getWidth() -200;

        System.out.println("[DEBUG] Final popup layoutX: " + layoutX + ", layoutY: " + layoutY);
        System.out.println("[DEBUG] popupWidth: " + popup.getPrefWidth() + ", popupHeight: " + popup.getPrefHeight());

// 5. Setze Position
        popup.setLayoutX(layoutX);
        popup.setLayoutY(layoutY);


    }
}
