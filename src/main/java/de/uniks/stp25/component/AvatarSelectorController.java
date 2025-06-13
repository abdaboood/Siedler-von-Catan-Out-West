package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.AvatarService;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.util.Pair;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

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
                            "selectAvatar", (Consumer<String>) this::handleSelectAvatar
                    ))
            );
        }

    }

    private void closePopup(ActionEvent actionEvent) {
        // TODO close popup
    }

    public void handleSelectAvatar(String selectedAvatar) {
        Disposable disposable = usersApi.patchUser(null,null,null, selectedAvatar,null).subscribe(response -> {
            if (response.isSuccessful()) {
                closePopup(null);
            }
        });
        disposable.dispose();
    }


}
