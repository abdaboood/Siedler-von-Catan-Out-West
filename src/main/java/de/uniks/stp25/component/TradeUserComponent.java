package de.uniks.stp25.component;

import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.List;

@Component(view = "TradeUserComponent.fxml")
public class TradeUserComponent extends VBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    public ImageView userAvatar;
    @FXML
    public Text userNameText;

    //private PlayerDto player;
    private User user;
    @Inject
    TokenStorage tokenStorage;

    private final CompositeDisposable disposables = new CompositeDisposable();
    @Inject
    UsersApi usersApi;
    UserDto userDto;

    @Inject
    public TradeUserComponent() {
    }

    @OnInit
    public void init() {

    }

    @OnRender
    public void render() {

    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {
        //this.player = playerDto;
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerDto.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                UserDto user = response.body();
                userNameText.setText(user.name());
                if (!user.avatar().isEmpty()) {
                    userAvatar.setImage(new Image(user.avatar()));
                } else {
                    userAvatar.setImage(new Image(Constants.QUESTION_PATH));
                }

            } else {
                System.err.println(response.code());
            }
        }, error -> {
            System.err.println(error.getMessage());
        }));


        //TODO: WebSockets Einbindung für TradeStatus und entsprechend das Pos/Neg-Bild anzeigen
    }
}
