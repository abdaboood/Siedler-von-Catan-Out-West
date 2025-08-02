package de.uniks.stp25.component;

import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import javax.inject.Inject;

@Component(view = "Information.fxml")
public class InformationComponent extends StackPane {

    @Inject
    InGameImageRepository imageRepository;
    @FXML
    ImageView infoBackground;
    @FXML
    Node node1;
    @FXML
    Node node2;

    @Inject
    public InformationComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        // scaling background
        infoBackground.fitWidthProperty().bind(this.widthProperty());
        infoBackground.fitHeightProperty().bind(this.heightProperty());
        infoBackground.setImage(imageRepository.INFO_BACKGROUND);
    }

    public void leaveInfo() {
        node1.setEffect(null);
        node2.setEffect(null);
        node2.setDisable(false);
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
        }

    }

    public void setDisableBlur(Node node1, Node node2) {
        this.node1 = node1;
        this.node2 = node2;
    }
}

