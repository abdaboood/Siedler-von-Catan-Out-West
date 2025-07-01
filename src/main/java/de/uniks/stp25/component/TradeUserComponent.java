package de.uniks.stp25.component;

import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

@Component(view = "TradeUserComponent.fxml")
public class TradeUserComponent extends VBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    public ImageView userAvatar;

    private PlayerDto player;
    private User user;
    @Inject
    TokenStorage tokenStorage;

    @Inject
    public TradeUserComponent() {
    }

    @OnInit
    public void init() {

    }

    @OnRender
    public void render() {

        System.out.println("RenderUser");
        userAvatar.setImage(new Image(tokenStorage.getAvatar()));

    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {
        this.player = playerDto;
    }
}
