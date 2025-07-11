package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "TradeUserComponent.fxml")
public class TradeUserComponent extends VBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    public ImageView userAvatar;
    @FXML
    public ImageView offerStatus;
    @FXML
    public Text userNameText;
    @FXML
    public StackPane userContainer;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    InGameImageRepository imageRepository;
    @Inject
    UsersApi usersApi;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;
    @Inject
    Subscriber subscriber2;
    @Inject
    InGameImageRepository inGameImageRepository;

    private final CompositeDisposable disposables = new CompositeDisposable();
    private boolean isTradeValid = false;
    private ResourceCountDto currentValidOffer = null;
    private String currentOfferPartnerId = null;

    @Inject
    public TradeUserComponent() {
    }

    @OnInit
    public void init() {
    }

    @OnRender
    public void render() {
        userContainer.setOnMouseClicked(event -> {
            if (isTradeValid && currentValidOffer != null && currentOfferPartnerId != null) {
                acceptOffer(currentValidOffer, currentOfferPartnerId);
            } else {
                rejectOffer(currentOfferPartnerId);
            }
        });
    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {

        // set userImage and name
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerDto.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                if (response.body() != null) {
                    UserDto user = response.body();
                    userNameText.setText(user.name());
                    if (user.avatar() != null) {
                        userAvatar.setImage(new Image(user.avatar()));
                    } else {
                        userAvatar.setImage(inGameImageRepository.getDEFAULT());
                    }
                }
            } else {
                System.err.println(response.message());
            }
        }, error -> System.err.println(error.getMessage())));

        // look for tradeOffer
        subscriber.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".moves.*.created", MoveDto.class), event -> {

            // other player accepts the offer
            // check if the player is this component
            if (event.data().action().equals("offer")
                    && event.data().partner().equals(tokenStorage.getUserId())
                    && event.data().userId().equals(playerDto.userId())) {

                disposables.add(pioneersApi.getPlayer(tokenStorage.getGameId(), event.data().partner()).subscribe(response -> {
                    if (response.isSuccessful()) {
                        if (event.data().resources() != null) {

                            // check if it is the same tradeOffer
                            ResourceCountDto r1 = event.data().resources();
                            ResourceCountDto r2 = getOffer(response.body().previousTradeOffer());

                            if (r1.brick() == r2.brick()
                                    && r1.grain() == r2.grain()
                                    && r1.ore() == r2.ore()
                                    && r1.lumber() == r2.lumber()
                                    && r1.wool() == r2.wool()) {

                                // give the user opportunity to confirm or reject
                                offerStatus.setImage(imageRepository.getTradingImage(ACCEPT_TRADE_STATUS_NAME));
                                isTradeValid = true;
                                currentValidOffer = r2;
                                currentOfferPartnerId = event.data().userId();
                            } else {

                                // if it is a different TradeOffer or a rejecting one then automatically reject
                                offerStatus.setImage(imageRepository.getTradingImage(DECLINE_TRADE_STATUS_NAME));
                                isTradeValid = false;
                                currentValidOffer = null;
                                currentOfferPartnerId = event.data().userId();
                            }
                        }
                    }
                }));
            } else if (event.data().action().equals("accept")) {
                // reset tradeStatus
                offerStatus.setImage(imageRepository.getTradingImage(TRADE_STATUS_NAME));
                isTradeValid = false;
                currentValidOffer = null;
                currentOfferPartnerId = null;

            }
        });
    }

    public ResourceCountDto getOffer(ResourceCountDto offer) {
        return new ResourceCountDto((offer.grain() * -1), (offer.brick() * -1), (offer.ore() * -1), (offer.lumber() * -1), (offer.wool() * -1));
    }

    public void acceptOffer(ResourceCountDto offer, String id) {

        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto((offer.grain() * -1), (offer.brick() * -1), (offer.ore() * -1), (offer.lumber() * -1), (offer.wool() * -1)), id).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    Label label = new Label("Trade was successful");
                    label.setTextFill(Color.BLACK);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.show(userContainer);
                });
            } else {
                System.err.println(response.message());
            }
        }, error -> System.err.println(error.getMessage()));

        disposables.add(sub);
    }

    public void rejectOffer(String id) {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto(0, 0, 0, 0, 0), id).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    Label label = new Label("Trade was rejected");
                    label.setTextFill(Color.BLACK);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.show(userContainer);
                });
            } else {
                System.err.println(response.message());
            }
        }, error -> System.err.println(error.getMessage()));
        disposables.add(sub);
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
        subscriber.dispose();
        subscriber2.dispose();
    }

}
