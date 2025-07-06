package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.CreateBuildingDto;
import de.uniks.stp25.api.dto.ExpectedMoveDto;
import de.uniks.stp25.api.dto.MoveDto;
import de.uniks.stp25.service.ResourceService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.sound.SoundService;
import de.uniks.stp25.service.sound.enums.SoundEffect;
import de.uniks.stp25.ws.EventListener;
import jakarta.websocket.OnClose;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

import static de.uniks.stp25.service.sound.enums.SoundEffect.DICE_ROLL;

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
    @Inject
    public SoundService soundService;
    AnimationTimer animationTimer;
    double x = 10;
    double y = 80;
    double counter1 = 30;
    double counter2 = 15;
    double counter3 = 20;
    Glow glow = new Glow();
    DropShadow dropShadow = new DropShadow();


    String gameId;
    ExpectedMoveDto currentMove;
    String currentPlayer;
    public InGamePlayerList inGamePlayerList;


    @Inject
    public DiceComponent() {
    }

    @OnInit
    public void init() {
    }

    public void setInGamePlayerList(InGamePlayerList list) {
        this.inGamePlayerList = list;
    }

    @OnRender
    public void render() {
        dropShadow.setColor(Color.BLACK);
        diceTwoImageView.setEffect(dropShadow);
        diceOneImageView.setEffect(dropShadow);

        rollButton.setOnMouseEntered(event -> {
            glow.setLevel(0.6);
            rollButton.setEffect(glow);
        });

        rollButton.setOnMouseExited(event -> {
            glow.setLevel(0);
            rollButton.setEffect(glow);
        });

        animationTimer = new AnimationTimer() {

            @Override
            public void handle(long l) {
                counter1 -= Math.random() * 10 + 1;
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
        if (soundService != null) {
            try {
                soundService.play(DICE_ROLL);
            } catch (Exception e) {
                System.err.println("Fehler beim Abspielen des Sounds: " + e);
            }
        }

    }

    public void rollDice() {
        updateState();

        if (tokenStorage.getUserId().equals(this.currentPlayer)) {
            CreateBuildingDto buildingDto = new CreateBuildingDto(0, 0, 0, 0, "settlement");
            subscriber.subscribe(pioneersApi.postMove(this.gameId, currentMove.action(), buildingDto), response -> {
                if (response.isSuccessful()) {

                    updateState();
                }
            }, Throwable::printStackTrace);
        }
    }

    //get the current move and the player in turn
    public void updateState() {
        subscriber.subscribe(pioneersApi.getState(this.gameId), response -> {
            if (response.isSuccessful()) {
                //if action is founding-roll the first player on the players list in expectedMove is the player in turn
                //if action is roll then the players list in expectedMove only contains one player who is in turn
                var gameState = Objects.requireNonNull(response.body());

                if (gameState.expectedMoves() == null || gameState.expectedMoves().isEmpty()) {
                    return;
                }

                this.currentMove = gameState.expectedMoves().getFirst();

                if (currentMove.players() == null || currentMove.players().isEmpty()) {
                    System.err.println("No players found in current move.");
                    return;
                }

                this.currentPlayer = currentMove.players().getFirst();

                // highlight active player
                if (this.inGamePlayerList != null) {
                    Platform.runLater(() -> this.inGamePlayerList.setActivePlayer(this.currentPlayer));
                }

                boolean isMyTurn = tokenStorage.getUserId().equals(this.currentPlayer);
                boolean isRollPhase = "founding-roll".equals(currentMove.action()) || "roll".equals(currentMove.action());

                if (isMyTurn && isRollPhase) {
                    rollButton.setDisable(false);
                    rollButtonImageView.setStyle("-fx-opacity: 1");
                } else {
                    rollButton.setDisable(true);
                    rollButtonImageView.setStyle("-fx-opacity: 0.5");
                }
            } else {
                System.err.println("Failed to fetch game state: " + response.code());
            }
        }, Throwable::printStackTrace);
    }

    @Override
    public void setItem(@NotNull String gameId) {
        this.gameId = gameId;

        //connect webSocket
        //when a new move is created with actiontype of founding-roll or roll than start the animation with the correct
        //dice images
        subscriber.subscribe(eventListener.listen("games." + this.gameId + ".moves.*.created", MoveDto.class), event -> {
            updateState();
            if ((event.data().action().equals("founding-roll") | event.data().action().equals("roll"))) {
                setDiceImages(event.data().roll());
                startAnimation();
            }

        });

        updateState();
    }


    public void setDiceImages(int roll) {
        List<Image> images = ResourceService.loadDice(roll);

        if (images != null && images.size() == 2) {
            diceOneImageView.setImage(images.get(0));
            diceTwoImageView.setImage(images.get(1));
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
