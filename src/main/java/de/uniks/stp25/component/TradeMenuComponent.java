package de.uniks.stp25.component;

import de.uniks.stp25.util.InGameImageRepository;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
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
    Button closeTradeMenuButton;
    @FXML
    Node node1;
    @FXML
    Node node2;
    @FXML
    Text domesticText;
    @FXML
    Text maritimeText;
    @FXML
    Text ressourceTradeText;

    @Inject
    public TradeMenuComponent() {
    }

    @OnInit
    public void init() {
        //scaling all children
        double baseWidth = 600;
        double baseHeight = 400;
        this.widthProperty().addListener((obs, oldVal, newVal) -> updateScale(baseWidth, baseHeight));
        this.heightProperty().addListener((obs, oldVal, newVal) -> updateScale(baseWidth, baseHeight));
    }

    private void updateScale(double baseWidth, double baseHeight) {
        double scaleX = getWidth() / baseWidth;
        double scaleY = getHeight() / baseHeight;
        double scale = Math.min(scaleX, scaleY);
        setScaleX(scale);
        setScaleY(scale);
    }

    @OnRender
    public void render() {
        // set style for leaveButton
        closeTradeMenuButton.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        closeTradeMenuButton.getStyleClass().add("close-trade-button");
        domesticText.getStyleClass().add("domestic-text");
        maritimeText.getStyleClass().add("maritime-text");

        // scaling background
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

    public void openDomesticTrade(){

        //TODO: Trading with player
    }

    public void openMaritimeTrade(){

        //TODO: Trading with bank and port
    }

    public void setDisableBlur(Node node1, Node node2) {
        this.node1 = node1;
        this.node2 = node2;
    }
}
