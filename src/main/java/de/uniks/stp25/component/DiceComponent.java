package de.uniks.stp25.component;

import de.uniks.stp25.Main;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.CreateBuildingDto;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.PlayerDto;
import de.uniks.stp25.api.dto.StateDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.Objects;

@Component(view = "DiceComponent.fxml")
public class DiceComponent extends StackPane implements ReusableItemComponent<String> {
    @FXML
    Button rollButton;
    @FXML
    ImageView rollButtonImageView;
    @FXML
    ImageView diceOneImageView;
    @FXML
    ImageView diceTwoImageView;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    public EventListener eventListener;
    AnimationTimer animationTimer;
    double x = 10;
    double y = 80;
    double counter1 = 30;
    double counter2 = 15;
    double counter3 = 20;


    String gameId;
    ExpectedMoveDto currentMove;
    String currentPlayer;

    @Inject
    public DiceComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        animationTimer = new AnimationTimer() {

            @Override
            public void handle(long l) {
                counter1 = Math.max(counter1 - Math.random(), 0);
                counter2 = Math.max(counter2 - Math.random(), 0);
                counter3 = Math.max(counter3 - Math.random(), 0);

                diceOneImageView.setRotate(diceOneImageView.getRotate() + counter1);
                diceTwoImageView.setRotate(diceTwoImageView.getRotate() + counter1 * 2);

                diceOneImageView.setX(diceOneImageView.getX() - counter2);
                diceTwoImageView.setX(diceTwoImageView.getX() - counter2);

                diceOneImageView.setY(diceOneImageView.getY() - counter3);
                diceTwoImageView.setY(diceTwoImageView.getY() - counter3);

                if (diceTwoImageView.getX() <= x | diceTwoImageView.getY() <= y) {
                    animationTimer.stop();
                }
            }
        };

    }

    public void startAnimation() {
        counter1 = 30;
        counter2 = 15;
        counter3 = 20;
        diceOneImageView.setX(x + 200);
        diceTwoImageView.setX(x + 270);
        diceOneImageView.setY(y + 200);
        diceTwoImageView.setY(y + 200);

        animationTimer.start();
    }

    public void rollDice() {

        getCurrentPlayer();

        if (tokenStorage.getUserId().equals(this.currentPlayer)) {
            CreateBuildingDto buildingDto = new CreateBuildingDto(0, 0, 0, 0, "settlement");
            subscriber.subscribe(pioneersApi.postMove(this.gameId, "founding-roll", buildingDto), response -> {
                if (response.isSuccessful()) {
                    assert response.body() != null;
                    setDiceImages(response.body().roll());
                    startAnimation();
                    updateState();
                }
            }, Throwable::printStackTrace);
        }
    }

    private void updateState() {
        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                this.currentMove = response.body().expectedMoves().getFirst();
                this.currentPlayer = currentMove.players().getFirst();

                if (!tokenStorage.getUserId().equals(this.currentPlayer) | !currentMove.action().equals("founding-roll")) {
                    rollButton.setDisable(true);
                    rollButtonImageView.setStyle("-fx-opacity: 0.4");
                } else {
                    rollButton.setDisable(false);
                    rollButtonImageView.setStyle("-fx-opacity: 1");
                }
            }
        }, Throwable::printStackTrace);
    }

    public void getCurrentPlayer() {
        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                this.currentPlayer = response.body().expectedMoves().getFirst().players().getFirst();
            }
        }, Throwable::printStackTrace);
    }

    @Override
    public void setItem(@NotNull String gameId) {
        this.gameId = gameId;

        //connect webSocket
        subscriber.subscribe(eventListener.listen("games." + this.gameId + ".state.*", StateDto.class), event -> {
            this.currentPlayer = event.data().expectedMoves().getFirst().players().getFirst();
            updateState();
        });

        subscriber.subscribe(eventListener.listen("games." + this.gameId + ".players.*.*", PlayerDto.class), event -> {
            if (event.suffix().equals("updated")) {
                if (!event.data().userId().equals(tokenStorage.getUserId())) {
                    setDiceImages(event.data().foundingRoll());
                    startAnimation();
                }
            }
        });

        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                this.currentPlayer = response.body().expectedMoves().getFirst().players().getFirst();

                if (!tokenStorage.getUserId().equals(this.currentPlayer)) {
                    rollButton.setDisable(true);
                    rollButtonImageView.setStyle("-fx-opacity: 0.4");
                } else {
                    rollButton.setDisable(false);
                    rollButtonImageView.setStyle("-fx-opacity: 1");
                }
            }
        }, Throwable::printStackTrace);
    }

    private void setDiceImages(int roll) {
        switch (roll) {
            case 2:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()));
                break;
            case 3:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
                break;
            case 4:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
                break;
            case 5:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
                break;
            case 6:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
                break;
            case 7:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
                break;
            case 8:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
                break;
            case 9:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
                break;
            case 10:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
                break;
            case 11:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()));
                break;
            case 12:
                diceOneImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()));
                diceTwoImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()));
                break;
        }
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

    @OnClose
    public void onClose() {
    }

}
