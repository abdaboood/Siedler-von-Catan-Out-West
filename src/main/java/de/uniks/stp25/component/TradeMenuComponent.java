package de.uniks.stp25.component;

import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "TradeMenu.fxml")
public class TradeMenuComponent extends StackPane {

    @Inject
    InGameImageRepository imageRepository;
    @SubComponent
    @Inject
    DomesticTradeComponent domesticTradeComponent;
    @SubComponent
    @Inject
    MaritimeTradeComponent maritimeTradeComponent;
    @FXML
    ImageView tradeMenuBackground;
    @FXML
    Button closeTradeMenuButton;
    @FXML
    Node node1;
    @FXML
    Node node2;

    @Inject
    public TradeMenuComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        // set style for leaveButton
        closeTradeMenuButton.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        closeTradeMenuButton.getStyleClass().add("close-trade-button");

        // scaling background
        tradeMenuBackground.fitWidthProperty().bind(this.widthProperty());
        tradeMenuBackground.fitHeightProperty().bind(this.heightProperty());
        tradeMenuBackground.setImage(imageRepository.getTradingImage(TRADE_BANNER_Name));
    }

    public void leaveTradeMenu() {
        node1.setEffect(null);
        node2.setEffect(null);
        node2.setDisable(false);
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
        }

    }

    public void openDomesticTrade() {
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
            parent.getChildren().add(domesticTradeComponent);
            domesticTradeComponent.setRootNode(node1, node2, this);
            domesticTradeComponent.toFront();
        }
    }

    public void openMaritimeTrade() {
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
            parent.getChildren().add(maritimeTradeComponent);
            maritimeTradeComponent.setRootNode(node1, node2, this);
            maritimeTradeComponent.toFront();
        }
    }

    public void setDisableBlur(Node node1, Node node2) {
        this.node1 = node1;
        this.node2 = node2;
    }
}
