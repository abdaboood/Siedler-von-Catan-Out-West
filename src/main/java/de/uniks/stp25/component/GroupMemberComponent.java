package de.uniks.stp25.component;
//TODO Destroy Methode einarbeiten oder erklaeren wieso nicht noetig


import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.QUESTION_PATH;

@Component(view = "GroupMember.fxml")
public class GroupMemberComponent extends HBox implements ReusableItemComponent<Member> {

    @Inject
    public GroupMemberComponent() {
    }

    public StackPane rootPane;
    public VBox lobbyBox;
    public StackPane container;
    public String userId;
    public String gameId;
    public String color;
    public String ownerId;
    public Boolean owner;
    public String meUser;

    @FXML
    public Label memberNameLabel;
    @FXML
    public Label memberReadyLabel;
    @FXML
    public ImageView avatarImageView;
    @FXML
    public ImageView kickBoot;
    @FXML
    public AnchorPane memberContainer;
    @FXML
    public Label kickLabel;

    @Inject
    App app;

    @Inject
    public EventListener eventListener;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public UsersApi usersApi;

    public void kickMember() {
        if (userId != null) {
            gameMembersApi.deleteMember(gameId, userId).subscribe(
                    response -> {
                    }, Throwable::printStackTrace
            );
        }
    }

    @Override
    public void setItem(@NotNull Member member) {
        userId = member.userId();
        gameId = member.gameId();
        color = member.color();

        //show Kick-Button if the current-user is the host,
        //only members beside the host can be kicked out
        kickBoot.setVisible(!userId.equals(ownerId) & owner);
        kickLabel.setVisible(!userId.equals(ownerId) & owner);

        // Get user information from the server
        usersApi.getUser(tokenStorage.getAccessToken(), member.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                // Get member information from the server to get the color
                gameMembersApi.getMember(gameId, userId, color).subscribe(memberResponse -> {
                    if (memberResponse.isSuccessful()) {
                        Platform.runLater(() -> {
                            assert response.body() != null;
                            if (member.userId().equals(ownerId) && !member.userId().equals(meUser)){
                                memberNameLabel.setText(response.body().name() + "  (Host)");
                            }else if (member.userId().equals(meUser)) {
                                memberNameLabel.setText(response.body().name() + " (Me)");
                            }else{
                                memberNameLabel.setText(response.body().name());
                            }
                            memberNameLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                            memberNameLabel.getStyleClass().add("memberNameLabel");

                            if (member.ready()) {
                                memberReadyLabel.setText("Ready");
                                memberReadyLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                                memberReadyLabel.getStyleClass().add("ready");
                                memberReadyLabel.getStyleClass().remove("notReady");
                            } else {
                                memberReadyLabel.setText("Not Ready");
                                memberReadyLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                                memberReadyLabel.getStyleClass().add("notReady");
                                memberReadyLabel.getStyleClass().remove("ready");

                            }


                            boolean isValid; // Validate URL
                            try {
                                new URL(response.body().avatar()).toURI();
                                isValid = true;
                            } catch (Exception e) {
                                isValid = false;
                            }
                            if (Objects.nonNull(response.body().avatar()) && isValid) {
                                avatarImageView.setImage(new Image(response.body().avatar()));
                            } else {
                                avatarImageView.setImage(new Image(QUESTION_PATH, true));
                            }

                            // Get color from the server response
                            assert memberResponse.body() != null;
                            if (memberResponse.body().color() != null && !memberResponse.body().color().isBlank()) {
                                memberContainer.setStyle("-fx-background-color: " + memberResponse.body().color() + "; -fx-border-color: black; -fx-border-width: 3px;");
                            }

                        });
                    }
                }, Throwable::printStackTrace);
            }
        });
    }
}
