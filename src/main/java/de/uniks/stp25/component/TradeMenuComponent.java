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

@Component(view = "TradeMenu.fxml")
public class TradeMenuComponent extends StackPane {

    @Inject
    InGameImageRepository imageRepository;
    @FXML
    ImageView tradeMenuBackground;
    @FXML
    StackPane container;

    Node node1;
    Node node2;

    @Inject
    public TradeMenuComponent() {
    }

    @OnInit
    public void init() {

    }

    @OnRender
    public void render() {

        tradeMenuBackground.fitWidthProperty().bind(this.widthProperty());
        tradeMenuBackground.fitHeightProperty().bind(this.heightProperty());
        tradeMenuBackground.setImage(imageRepository.TRADE_BANNER);
    }


    public void leaveTradeMenu() {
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
