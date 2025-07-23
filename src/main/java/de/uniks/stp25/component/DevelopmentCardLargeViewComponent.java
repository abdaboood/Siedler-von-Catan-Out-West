package de.uniks.stp25.component;


import de.uniks.stp25.api.dto.DevelopmentCard;
import de.uniks.stp25.service.developmentCard.CardActionFactoryService;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Component(view = "DevelopmentCardLargeView.fxml")
public class DevelopmentCardLargeViewComponent extends StackPane {
    public StackPane cardsScreenPane;
    public StackPane inGamePane;
    @FXML
    Button exitButton;
    @FXML
    ImageView cardImage;
    @FXML
    Button useCardButton;

    @Inject
    public CardActionFactoryService cardActionFactory;
    private DevelopmentCard currentCard;

    private final CompositeDisposable disposables = new CompositeDisposable();
    public Disposable errorDisposable;

    @Inject
    public DevelopmentCardLargeViewComponent() {
    }

    @OnRender
    public void setupRender() {
        //todo set image
    }

    @FXML
    public void exitButtonOnClicked() {
        this.cardsScreenPane.setEffect(null);
        this.cardsScreenPane.setDisable(false);
        this.inGamePane.getChildren().remove(this);
    }

    @FXML
    public void useCardButtonOnClicked() {
        // todo use card
        if (currentCard == null) return;

        CardAction strategy = cardActionFactory.getDevCard(currentCard.type());
        if (strategy != null) {
            strategy.execute();
            // show user the error
            if (strategy.getErrorObserver() != null) {
                errorDisposable = strategy.getErrorObserver().subscribe(result -> Platform.runLater(() -> {
                    if (result != null && !result.isEmpty()) {
                        Label label = new Label(result);
                        label.setTextFill(Color.RED);
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                        pop.show(useCardButton);
                    } else {
                        // if execute was successful then close window
                        this.cardsScreenPane.setEffect(null);
                        this.cardsScreenPane.setDisable(false);
                        this.inGamePane.getChildren().remove(this);
                    }
                }));
                disposables.add(errorDisposable);
            }
        }
    }

    public void setCard(DevelopmentCard card) {
        this.currentCard = card;
    }

    @OnDestroy
    public void onDestroy() {
        disposables.dispose();
    }
}
