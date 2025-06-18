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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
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
        // Prüfe, ob bubblePlaceholder vorhanden ist → sonst abbrechen
        if (bubblePlaceholder == null) {
            System.err.println("[ERROR] bubblePlaceholder is null, cannot show resource popup.");
            return;}
        //Prüfe, ob ein Popup bereits sichtbar ist → dann schließen (Toggle-Logik)
        if (popupVisible) {
            System.out.println("[DEBUG] Hiding resource popup");
            bubblePlaceholder.getChildren().clear();
            popupVisible = false;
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
        Bounds bounds = chestIcon.localToScene(chestIcon.getBoundsInLocal());
        Point2D position = new Point2D(bounds.getMinX(), bounds.getMaxY() + 10); // 10px unter dem Icon
        popup.setLayoutX(position.getX());
        popup.setLayoutY(position.getY());
        // Optional: Setze die Größe des Popups
        popup.setPrefWidth(100);
        popup.setPrefHeight(90);
        popup.setMinSize(100, 90);


    }
}
