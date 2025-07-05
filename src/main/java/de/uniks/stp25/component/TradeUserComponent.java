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
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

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
        userContainer.setOnMouseClicked(event -> {
            if (isTradeValid && currentValidOffer != null && currentOfferPartnerId != null) {
                acceptOffer(currentValidOffer, currentOfferPartnerId);
            }

            //TODO: wenn alle ablehnen dann accept mit null
            // auch wenn einzelner Trade derjenige ablehnt auch accept mit null
        });
    }

    @Override
    public void setItem(@NotNull PlayerDto playerDto) {

        // set userImage and name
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

        // look for tradeOffer
        //TODO: WebSockets Einbindung für TradeStatus und entsprechend das Pos/Neg-Bild anzeigen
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
                            ResourceCountDto r2 = response.body().previousTradeOffer();

                            //TODO: lösche diese Zeile
                            System.out.println("r1 " + r1);
                            System.out.println("r2 " + r2);

                            if (r1.brick() == r2.brick()
                                    && r1.grain() == r2.grain()
                                    && r1.ore() == r2.ore()
                                    && r1.lumber() == r2.lumber()
                                    && r1.wool() == r2.wool()) {

                                // give the user opportunity to confirm or reject
                                offerStatus.setImage(imageRepository.ACCEPT_TRADE_STATUS);
                                isTradeValid = true;
                                currentValidOffer = r2;
                                currentOfferPartnerId = event.data().userId();

                            } else {

                                // if it is a different TradeOffer or a rejecting one then automatically reject
                                offerStatus.setImage(imageRepository.DECLINE_TRADE_STATUS);
                                isTradeValid = false;
                                currentValidOffer = null;
                                currentOfferPartnerId = event.data().userId();
                                // TODO: rufe postMove mit accept und ressourcen=null auf
                                //rejectOffer(event.data().userId());
                            }
                        }
                    }
                }));
                }
//            } else if (event.data().action().equals("accept")
//                    && event.data().userId().equals(tokenStorage.getUserId())
//                    && event.data().partner().equals(playerDto.userId())) {
//                // reset offerStatus
//                offerStatus.setImage(imageRepository.TRADE_STATUS);
//                isTradeValid = false;
//                currentValidOffer = null;
//                currentOfferPartnerId = null;
//            }
        });
    }
    // hole alle spieler
    // schicke nacheinander außer den akzeptierten ein reject

    public void acceptOffer(ResourceCountDto offer, String id) {

        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto((offer.grain() * -1), (offer.brick() * -1), (offer.ore() * -1), (offer.lumber() * -1), (offer.wool() * -1)), id).subscribe(response -> {
            if (response.isSuccessful()) {
                System.out.println("erfolgreicher Handel");
            } else {
                System.out.println("handel fehlgeschlagen");
                System.out.println(response);
            }
        });
        disposables.add(sub);

        // reset trade Status
        offerStatus.setImage(imageRepository.TRADE_STATUS);
        isTradeValid = false;
        currentValidOffer = null;
        currentOfferPartnerId = null;

    }

    public void rejectOffer(String id) {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto(0,0,0,0,0), id).subscribe(response -> {
            if (response.isSuccessful()) {
                System.out.println("erfolgreicher Abgelehnt");
            } else {
                System.out.println("Ablehnung fehlgeschlagen");
                System.out.println(response);
            }
        });
        disposables.add(sub);
    }


}
