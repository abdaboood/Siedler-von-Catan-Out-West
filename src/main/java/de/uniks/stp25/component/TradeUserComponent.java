package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.List;

@Component(view = "TradeUserComponent.fxml")
public class TradeUserComponent extends VBox implements ReusableItemComponent<PlayerDto> {

    @FXML
    public ImageView userAvatar;
    @FXML
    public ImageView offerStatus;
    @FXML
    public Text userNameText;

    //private PlayerDto player;
    private User user;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    InGameImageRepository imageRepository;

    private final CompositeDisposable disposables = new CompositeDisposable();
    @Inject
    UsersApi usersApi;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;
    UserDto userDto;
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
        userAvatar.setOnMouseClicked(event -> {
            if (isTradeValid && currentValidOffer != null && currentOfferPartnerId != null) {
                acceptOffer(currentValidOffer, currentOfferPartnerId);
            }
        });
    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {
        //this.player = playerDto;
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), playerDto.userId()).subscribe(response -> {
            if (response.isSuccessful()) {
                assert response.body() != null;
                UserDto user = response.body();
                userNameText.setText(user.name());
                if (!user.avatar().isEmpty()) {
                    userAvatar.setImage(new Image(user.avatar()));
                } else {
                    userAvatar.setImage(new Image(Constants.QUESTION_PATH));
                }

            } else {
                System.err.println(response.code());
            }
        }, error -> {
            System.err.println(error.getMessage());
        }));


        //TODO: WebSockets Einbindung für TradeStatus und entsprechend das Pos/Neg-Bild anzeigen
        subscriber.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".moves.*.created", MoveDto.class), event -> {
            if (event.data().action().equals("offer") &&
                    event.data().partner().equals(tokenStorage.getUserId())) {


                disposables.add(pioneersApi.getPlayer(tokenStorage.getGameId(), event.data().partner()).subscribe(response -> {
                    if (response.isSuccessful()) {
                        // TODO: vergleiche prevOffer und so weiter

                        //ResourceCountDto previousOffer = getPrefOffer(response.body().previousTradeOffer());

                        if (event.data().resources() != null) {
                            ResourceCountDto r1 = event.data().resources();
                            ResourceCountDto r2 = getPrefOffer(response.body().previousTradeOffer());

                            if (r1.brick() == r2.brick()
                                    && r1.grain() == r2.grain()
                                    && r1.ore() == r2.ore()
                                    && r1.lumber() == r2.lumber()
                                    && r1.wool() == r2.wool()) {

                                offerStatus.setImage(imageRepository.ACCEPT_TRADE_STATUS);
                                isTradeValid = true;
                                currentValidOffer = r2;
                                currentOfferPartnerId = event.data().userId();

                            }
                        }
//                        if (event.data().resources().equals(previousOffer)) {
//                            offerStatus.setImage(imageRepository.ACCEPT_TRADE_STATUS);
//                        }

                    }
                }));

//            } else if ((event.data().action().equals("reject"))) { // TODO: decline von Server holen -> ressources muss null sein, dann ist angebot abgelehnt
//                offerStatus.setImage(imageRepository.DECLINE_TRADE_STATUS);
            }

        });

    }

    public ResourceCountDto getPrefOffer(ResourceCountDto previousOffer) {
        int brickCount = previousOffer.brick() * -1;
        int grainCount = previousOffer.grain() * -1;
        int oreCount = previousOffer.ore() * -1;
        int lumberCount = previousOffer.lumber() * -1;
        int woolCount = previousOffer.wool() * -1;
        return new ResourceCountDto(grainCount, brickCount, oreCount, lumberCount, woolCount);

    }

    public void acceptOffer(ResourceCountDto offer, String id) {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto((offer.grain() * -1), (offer.brick() * -1), (offer.ore() * -1), (offer.lumber() * -1), (offer.wool() * -1)), id).subscribe(response -> {
            if (response.isSuccessful()) {
                System.out.println("Angebot");
            } else {
                System.out.println("Nope");
                System.out.println(response);
            }
        });
        disposables.add(sub);
    }


}
