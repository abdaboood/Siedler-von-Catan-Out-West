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
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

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

    private final CompositeDisposable disposables = new CompositeDisposable();
    private boolean isTradeValid = false;
    private ResourceCountDto currentValidOffer = null;
    private String currentOfferPartnerId = null;
    private ObservableList<String> offeredPlayers = FXCollections.observableArrayList();
    private HashSet<String> rejectedPlayers = new HashSet<>();
    private boolean offeredPlayersSaved;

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
                    if (!user.avatar().isEmpty()) {
                        userAvatar.setImage(new Image(user.avatar()));
                    } else {
                        userAvatar.setImage(new Image(Constants.QUESTION_PATH));
                    }
                }
            } else {
                System.err.println(response.message());
            }
        }, error -> {
            System.err.println(error.getMessage());
        }));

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
                            ResourceCountDto r2 = response.body().previousTradeOffer();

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
                                rejectedPlayers.add(event.data().partner());
                                System.out.println(event.data().partner());
                                if (rejectedPlayers.size() == offeredPlayers.size()) {
                                    //rejectOffer(currentOfferPartnerId);
                                    System.out.println("JAAAA");
                                }
                            }
                        }
                    }
                }));

            } else if (event.data().action().equals("accept")) {

                ResourceCountDto r1 = event.data().resources();
                // if one of these values is != 0, it means, trade was successful and everything has to reset
                //TODO: Teste, was passiert wenn alle ablehnen -> resette tradestatus, bei neuem trade
                if ((r1.brick() != 0)
                        && (r1.grain() != 0)
                        && (r1.ore() != 0)
                        && (r1.lumber() != 0)
                        && (r1.wool() != 0)) {
                    offerStatus.setImage(imageRepository.TRADE_STATUS);
                    isTradeValid = false;
                    currentValidOffer = null;
                    currentOfferPartnerId = null;
                }
            } else if (event.data().action().equals("build")
                    && (event.data().building() == null)
                    && (event.data().robber() == null)
                    && (event.data().resources() != null)) {
                offerStatus.setImage(imageRepository.TRADE_STATUS);
                rejectedPlayers.clear();
            }
        });

//        //TODO: fehler hier
//        subscriber2.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".state.updated", StateDto.class), event -> {
//            System.out.println("vor if-Schleife rej: " + rejectedPlayers.size());
//            System.out.println(offeredPlayers.size());
//            if (event.data() != null) {
//                ExpectedMoveDto nextMove = event.data().expectedMoves().getFirst();
//                if (nextMove.action().equals("offer") && !offeredPlayersSaved) {
//                    offeredPlayers.clear();
//                    offeredPlayers.setAll(nextMove.players());
//                    offeredPlayersSaved = true;
//                    System.out.println(offeredPlayers.size());
//                    System.out.println("in if schleife rej: " + rejectedPlayers.size());
//                }
//            }
//        });


    }

    public void acceptOffer(ResourceCountDto offer, String id) {

        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto((offer.grain() * -1), (offer.brick() * -1), (offer.ore() * -1), (offer.lumber() * -1), (offer.wool() * -1)), id).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    PopOver pop = new PopOver(new Label("Trade was successful"));
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.show(userContainer);
                });
            } else {
                System.err.println(response.message());
            }
        }, error -> {
            System.err.println(error.getMessage());
        });

        disposables.add(sub);
    }

    public void rejectOffer(String id) {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "accept", null, null, new ResourceCountDto(0, 0, 0, 0, 0), id).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    PopOver pop = new PopOver(new Label("Trade was rejected"));
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.show(userContainer);
                });
            } else {
                System.err.println(response.message());
            }
        }, error -> {
            System.err.println(error.getMessage());
        });
        disposables.add(sub);
    }


}
