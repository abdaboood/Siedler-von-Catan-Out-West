package de.uniks.stp25.component;

import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;

import javax.inject.Inject;

@Component(view = "LeaveLobbyNotif.fxml")
public class LeaveLobbyNotifComponent extends StackPane {

    public StackPane rootPane;
    public VBox lobbyBox;
    public StackPane container;
    @Inject
    public GameMembersApi gameMembersApi;
    @Inject
    public PioneersApiService pioneersApiService;
    @Inject
    public TokenStorage tokenStorage;
    public GameDto gameDto;


    @Inject
    public LeaveLobbyNotifComponent() {
    }


    public void returnToLobby() {
        lobbyBox.setDisable(false);
        lobbyBox.setEffect(null);
        this.rootPane.getChildren().remove(this);
    }

    public void leaveLobby() {
        //delete Member from lobby
        String userId = tokenStorage.getUserId();
        gameMembersApi.deleteMember(gameDto._id(), userId).subscribe(response -> {
            //if the error-message is needed
            //if (!response.isSuccessful()) {
            //    assert response.errorBody() != null;
            //    String errorMessage = response.errorBody().string();
            //    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
            //    String message = error.get("message").getAsString();
            //}
        });
        // disable lobbyBox and add blur effect
        lobbyBox.setDisable(false);
        lobbyBox.setEffect(null);
        this.rootPane.getChildren().remove(this);

        // return to game list
        this.container.getChildren().remove(1);

    }

}
