package de.uniks.stp25.component;
//TODO Destroy Methode einarbeiten oder erklaeren wieso nicht noetig


import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.KICK_MEMBER;
import static de.uniks.stp25.util.Constants.QUESTION_PATH;

@Component(view = "GameMember.fxml")
public class GameMemberComponent extends HBox implements ReusableItemComponent<Member> {

    public StackPane rootPane;
    public StackPane container;
    public String userId;
    public String gameId;
    public String ownerId;
    public Boolean owner;
    @FXML
    public Label memberNameLabel;
    @FXML
    public Label memberReadyLabel;
    @FXML
    public ImageView avatarImageView;
    @FXML
    public Button kickButton;
    @Inject
    public EventListener eventListener;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public UsersApi usersApi;
    @Inject
    App app;
    @Inject
    public SoundService soundService;

    @Inject
    public GameMemberComponent() {
    }

    public void kickMember() {
        if (userId != null) {
            gameMembersApi.deleteMember(gameId, userId).subscribe(
                    response -> {
                        if (response.isSuccessful()) {
                            if (soundService != null) {
                                try {
                                    soundService.play(KICK_MEMBER);
                                } catch (Exception e) {
                                    System.err.println("Fehler beim Abspielen des Sounds: " + e);
                                }
                            }
                        } else {
                            String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                            JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                            String message = error.get("message").getAsString();
                            System.err.println(message);
                        }

                    }, Throwable::printStackTrace
            );
        }
    }

    @Override
    public void setItem(@NotNull Member member) {
        userId = member.userId();
        gameId = member.gameId();

        //show Kick-Button if the current-user is the host
        //only members besides the host can be kicked out
        kickButton.setVisible(!userId.equals(ownerId) & owner);

        String accessToken = tokenStorage.getAccessToken();
        usersApi.getUser(accessToken, member.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    assert response.body() != null;
                    memberNameLabel.setText(response.body().name());
                    memberNameLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                    memberNameLabel.getStyleClass().add("labels");
                    memberNameLabel.setStyle("-fx-font-size: 10px");

                    if (member.ready()) {
                        memberReadyLabel.setText("✔");
                        memberReadyLabel.setStyle(" -fx-text-fill: #B8860B");
                    } else {
                        memberReadyLabel.setText("✖");
                        memberReadyLabel.setStyle(" -fx-text-fill: darkred");
                    }

                    if (Objects.nonNull(response.body().avatar())) {
                        avatarImageView.setImage(new Image(response.body().avatar()));
                    } else {
                        avatarImageView.setImage(new Image(QUESTION_PATH, true));
                    }
                });
            }
            //if the error-message is needed
            else {
                assert response.errorBody() != null;
                String errorMessage = response.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.err.println(message);
            }
        });
    }
}
