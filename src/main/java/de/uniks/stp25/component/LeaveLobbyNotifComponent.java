package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import retrofit2.Response;

import javax.inject.Inject;
import java.io.IOException;

@Component(view = "LeaveLobbyNotif.fxml")
public class LeaveLobbyNotifComponent extends StackPane {

    public StackPane rootPane;
    public VBox lobbyBox;
    public StackPane container;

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
        //if the host leaves the lobby, the lobby should be deleted
        if (tokenStorage.getUserId().equals(gameDto.owner())) {
            pioneersApiService.deleteGame(gameDto._id()).subscribe(this::responseHandler);
        }else{
            //delete Member from lobby
            pioneersApiService.deleteMember(gameDto._id(), tokenStorage.getUserId()).subscribe(this::responseHandler);
        }

    }

    @SuppressWarnings("rawtypes")
    public void responseHandler(Response response) throws IOException {
        if (response.isSuccessful()) {
            Platform.runLater(() -> {
                // disable lobbyBox and add blur effect
                lobbyBox.setDisable(false);
                lobbyBox.setEffect(null);
                this.rootPane.getChildren().remove(this);

                // return to game list
                this.container.getChildren().remove(1);
            });
        } else {
            //if the error-message is needed
            assert response.errorBody() != null;
            String errorMessage = response.errorBody().string();
            JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
            String message = error.get("message").getAsString();
            System.out.println("LeaveLobbyNotifComponent.leaveLobby(): " + message);
        }
    }

}
