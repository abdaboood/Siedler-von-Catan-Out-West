package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.QUESTION_PATH;

@Component(view = "GameMember.fxml")
public class GameMemberComponent extends HBox implements ReusableItemComponent<Member> {

    @Inject
    public GameMemberComponent() {
    }

    public StackPane rootPane;
    public VBox lobbyBox;
    public StackPane container;
    public String userId;
    public String gameId;
    public String ownerId;
    public Boolean owner;

    @FXML
    Label memberNameLabel;
    @FXML
    Label memberReadyLabel;
    @FXML
    ImageView avatarImageView;
    @FXML
    Button kickButton;

    @Inject
    App app;

    @Inject
    public EventListener eventListener;
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;

    public void kickMember() {
        if (userId != null) {
            pioneersApiService.deleteMember(gameId, userId).subscribe(
                    response -> {
                        if (response.isSuccessful()) {
                            //delete the member from the lobby
                            this.rootPane.getChildren().remove(this);
                            // return to game list
                            this.container.getChildren().remove(1);
                        } else {
                            String errorMessage = response.errorBody().string();
                            JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                            String message = error.get("message").getAsString();
                            System.out.println(message);
                        }
                    }, throwable -> {
                        throwable.printStackTrace();
                    }
            );
        }
    }

    @Override
    public void setItem(@NotNull Member member) {
        userId = member.userId();
        gameId = member.gameId();

        //show Kick-Button if the current-user is the host
        if (!userId.equals(ownerId) & owner) {
            kickButton.setVisible(true);
        } else {
            kickButton.setVisible(false);
        }

        pioneersApiService.getUser(tokenStorage.getAccessToken(), member.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    memberNameLabel.setText(response.body().name());
                    memberNameLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                    memberNameLabel.getStyleClass().add("labels");
                    memberNameLabel.setStyle("-fx-font-size: 15px");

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
            } else {
                String errorMessage = response.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        });
    }
}
