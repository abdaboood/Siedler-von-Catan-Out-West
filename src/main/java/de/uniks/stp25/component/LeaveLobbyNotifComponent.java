package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.service.TokenStorage;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import retrofit2.http.Body;

import javax.inject.Inject;

@Component(view = "LeaveLobbyNotif.fxml")
public class LeaveLobbyNotifComponent extends StackPane {

    public StackPane rootPane;
    public VBox lobbyBox;
    public StackPane container;

    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;
    GameDto gameDto;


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
        pioneersApiService.deleteMember(gameDto._id(), tokenStorage.getUserId()).subscribe(response -> {
            if (!response.isSuccessful()) {
                String errorMessage = response.errorBody().string();
                JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        });
        // disable lobbyBox and add blur effect
        lobbyBox.setDisable(false);
        lobbyBox.setEffect(null);
        this.rootPane.getChildren().remove(this);

        // return to game list
        this.container.getChildren().remove(1);

    }

}
