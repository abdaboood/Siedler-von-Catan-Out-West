package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.controller.Controller;
import de.uniks.stp25.service.AvatarService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;
import java.util.function.Consumer;



@Component(view = "AvatarSelector.fxml")
public class AvatarSelectorController extends VBox {

    @FXML
    public Button cancelButton;
    @FXML
    public FlowPane avatarDisplayField;
    @FXML
    public ScrollPane avatarScrollPane;

    @Inject
    UsersApi usersApi;
    @Inject
    App app;
    @Inject
    AvatarService avatarService;
    @Inject
    Subscriber subscriber;

    @Param("selectAvatar")
    Consumer<Pair<String, Image>> selectThis;
    @Param("container")
    StackPane container;

    @Inject
    public AvatarSelectorController() {}

    @OnRender
    public void init() {
        avatarDisplayField.prefWrapLengthProperty().bind(avatarScrollPane.widthProperty().subtract(20));
        avatarDisplayField.prefWidthProperty().bind(avatarScrollPane.widthProperty().subtract(20));

        cancelButton.setOnAction(this::closePopup);

        for (Pair<String, Image> avatarContainer : avatarService.getAvatarURLs()) {
            avatarDisplayField.getChildren().add(
                    app.initAndRender("/avatarCard", Map.of(
                            "avatarContainer", avatarContainer,
                            "selectAvatar", (Consumer<Pair<String, Image>>) this::handleSelectAvatar),
                            subscriber)
            );
        }

    }

    private void closePopup(ActionEvent actionEvent) {
        container.getChildren().remove(this);
    }

    public void handleSelectAvatar(Pair<String, Image> selectedAvatar) {
        selectThis.accept(selectedAvatar);
        closePopup(null);
    }


}
