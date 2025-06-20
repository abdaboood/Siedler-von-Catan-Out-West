package de.uniks.stp25.component;

import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import java.util.function.Consumer;

@Component(view = "AvatarCard.fxml")
public class AvatarCardComponent extends VBox {
    @FXML
    public ImageView avatarImage;
    @Param("avatarContainer")
    Pair<String, Image> avatarContainer;
    @Param("selectAvatar")
    Consumer<Pair<String, Image>> selectThis;

    @Inject
    public AvatarCardComponent() {
    }

    @OnRender
    public void setupRender() {
        this.setOnMouseClicked(e -> selectThis.accept(avatarContainer));
        avatarImage.setImage(avatarContainer.getValue());
    }
}
