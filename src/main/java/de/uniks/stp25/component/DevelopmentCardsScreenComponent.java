package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Component(view = "DevelopmentCardsScreen.fxml")
public class DevelopmentCardsScreenComponent extends StackPane {

    // ------ fxml objects ------ //
    //todo give this to the next two devCard screens to add them as children
    public StackPane inGamePane;
    public ImageView inGameBackground;
    public VBox inGameContent;
    @FXML
    HBox cardsContainer;
    //todo give this to the next two devCard screens to blur it
    @FXML
    StackPane rootPane;
    @FXML
    Button exitShowCardsScreenButton;

    // ------ Subcomponents ------ //


    // ------ Injections ------ //
    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    InGameImageRepository inGameImageRepository;

    @Inject
    public DevelopmentCardsScreenComponent() {
    }

    @FXML
    public void exitButtonOnClicked() {
        this.inGameContent.setEffect(null);
        this.inGameContent.setDisable(false);
        this.inGameBackground.setEffect(null);
        this.inGamePane.getChildren().remove(this);
    }

    @OnRender
    public void init() {
        System.out.println("DevelopmentCardsScreenComponent init");

        // todo fill the hbox with users cards and give each card the reference to the inGamePane and cardsContainer
        for (int i = 0; i < 5; i++) {
            DevelopmentCardComponent developmentCardComponent = new DevelopmentCardComponent();
            developmentCardComponent.inGamePane = this.inGamePane;
            developmentCardComponent.cardsScreenPane = this.rootPane;
            //developmentCardComponent.cardImage ="";
           this.cardsContainer.getChildren().add(
                developmentCardComponent
            );
        }

    }

    @OnDestroy
    public void cleanup() {
        subscriber.dispose();
    }



}
