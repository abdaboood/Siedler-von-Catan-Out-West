package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.Member;
import javafx.fxml.FXML;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

@Component(view = "OwnUser.fxml")
public class OwnUserComponent extends VBox implements ReusableItemComponent<Member> {


    @FXML
    ColorPicker colorPicker;

    @FXML
    ImageView meAvatar;
    @FXML
    Label userName;
    @FXML
    ToggleButton readyButton;


    // Default constructor for dependency injection
    @Inject
    public OwnUserComponent() {
    }

    @Override
    public void setItem(@NotNull Member user) {
        userName.setText(user.userId());
    }
}