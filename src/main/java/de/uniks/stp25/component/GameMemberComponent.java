package de.uniks.stp25.component;


import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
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
    public GameDto gameDto;

    @FXML
    public Label memberNameLabel;
    @FXML
    public Label memberReadyLabel;
    @FXML
    public ImageView avatarImageView;
    @FXML
    public Button kickButton;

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
                        //if the error-message is needed
                        if (!response.isSuccessful()) {
                            assert response.errorBody() != null;
                            String errorMessage = response.errorBody().string();
                            JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                            String message = error.get("message").getAsString();
                            System.out.println("GameMemberComponent.kickMember: " + message);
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
        kickButton.setVisible(!userId.equals(gameDto.owner()) && tokenStorage.getUserId().equals(gameDto.owner()));

        pioneersApiService.getUser(tokenStorage.getAccessToken(), member.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    assert response.body() != null;

                    //mark the game-host
                    if(userId.equals(gameDto.owner())) {
                        memberNameLabel.setText(response.body().name() + " (BOSS)");
                    }else{
                        memberNameLabel.setText(response.body().name());
                    }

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
            }
            //if the error-message is needed
            else {
                assert response.errorBody() != null;
                String errorMessage = response.errorBody().string();
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println("GameMemberComponent.setItem: " + message);
            }
        });
    }
}
