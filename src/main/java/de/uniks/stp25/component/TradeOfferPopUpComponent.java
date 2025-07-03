package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Objects;

@Component(view = "TradeOfferPopUp.fxml")
public class TradeOfferPopUpComponent extends VBox {

    @FXML
    Label traderNameLabel;
    @FXML
    Label tradeTitelLabel;
    @FXML
    Button acceptButton;
    @FXML
    Button denyButton;
    @FXML
    VBox resourcesToExchangeContainer;

    String gameId;
    String userId;
    ResourceDto myResources;
    ResourceDto offeredResources;
    ResourceDto convertedResources;
    String partnerId;


    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    public Subscriber subscriber;
    @Inject
    UsersApi usersApi;

    private final CompositeDisposable disposables;


    @Inject
    public TradeOfferPopUpComponent() {
        // Constructor for dependency injection
        disposables = new CompositeDisposable();
    }

    @FXML
    public void initialize() {
        acceptButton.setOnMouseClicked(this::onAcceptButtonClick);
        denyButton.setOnMouseClicked(this::onDenyButtonClick);
    }

    public void init(ResourceDto offeredResource, String style, String partnerId) {
        this.partnerId = partnerId;
        this.offeredResources = offeredResource;
        this.userId = tokenStorage.getUserId();
        this.gameId = tokenStorage.getGameId();

        convertedResources = convertOfferedResources(offeredResource);

        disposables.add(pioneersApi.getPlayer(gameId, userId)
                .subscribe(player -> {
                            if (player.isSuccessful() && player.body() != null) {
                                myResources = new ResourceDto(player.body().resources().unknown(),
                                        player.body().resources().grain(),
                                        player.body().resources().brick(),
                                        player.body().resources().ore(),
                                        player.body().resources().lumber(),
                                        player.body().resources().wool()
                                );
                            }
                        },
                        error -> System.err.println("Error fetching player resources: " + error.getMessage())));

        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), partnerId).subscribe(
                user -> {
                    if (user.isSuccessful() && user.body() != null) {
                        traderNameLabel.setText(user.body().name());
                        traderNameLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
                        traderNameLabel.getStyleClass().add("labels");
                        traderNameLabel.setStyle("-fx-font-size: 13px");
                    }
                },
                error -> System.err.println("Error fetching partner name: " + error.getMessage()
                )));

        resourcesToExchangeContainer.getChildren().clear();
        addResourceIfPresent("grain", convertedResources.grain(), style);
        addResourceIfPresent("lumber", convertedResources.lumber(), style);
        addResourceIfPresent("wool", convertedResources.wool(), style);
        addResourceIfPresent("ore", convertedResources.ore(), style);
        addResourceIfPresent("brick", convertedResources.brick(), style);


        tradeTitelLabel.setText("Offer from ");
        tradeTitelLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        tradeTitelLabel.getStyleClass().add("labels");
        tradeTitelLabel.setStyle("-fx-font-size: 13px");
        tradeTitelLabel.setAlignment(Pos.CENTER);


    }

    private void addResourceIfPresent(String resourceType, int count, String style) {
        if (count == 0) return;

        HBox resourceBox = new HBox(5); // 5px spacing between elements
        resourceBox.setAlignment(Pos.CENTER_RIGHT);
        Label resourceLabel = new Label();

        if (count < 0) {
            resourceLabel.setText(String.valueOf(count));
            resourceLabel.getStyleClass().addAll("labels", "resource-label-minus");
        } else if (count > 0) {
            resourceLabel.setText("+" + count);
            resourceLabel.getStyleClass().addAll("labels", "resource-label-plus");
        }

        resourceLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
        resourceLabel.getStyleClass().add("labels");

        String styleFolder = style.equals("twoD") ? "twoD" : "threeD";
        String imagePath = String.format("/de/uniks/stp25/icons/inGame/%s/resources/%s.png", styleFolder, resourceType);

        Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(imagePath)));
        ImageView resourceImage = new ImageView(image);

        resourceImage.setFitHeight(50);
        resourceImage.setFitWidth(50);
        resourceImage.setPreserveRatio(true);

        resourceBox.getChildren().addAll(resourceLabel, resourceImage);
        resourcesToExchangeContainer.getChildren().add(resourceBox);
    }


    public void onAcceptButtonClick(MouseEvent event) {
        System.out.println("Accept button clicked");
        System.out.println("Offered Resources: " + offeredResources);
        System.out.println("My Resources: " + myResources);

        if (myResources == null || offeredResources == null) {
            return;
        }

        StringBuilder missing = new StringBuilder();
        boolean enough = true;

        if (convertedResources.grain() < 0 && myResources.grain() < Math.abs(convertedResources.grain())) {
            missing.append("Grain ");
            enough = false;
        }
        if (convertedResources.lumber() < 0 && myResources.lumber() < Math.abs(convertedResources.lumber())) {
            missing.append("Lumber ");
            enough = false;
        }
        if (convertedResources.wool() < 0 && myResources.wool() < Math.abs(convertedResources.wool())) {
            missing.append("Wool ");
            enough = false;
        }
        if (convertedResources.ore() < 0 && myResources.ore() < Math.abs(convertedResources.ore())) {
            missing.append("Ore ");
            enough = false;
        }
        if (convertedResources.brick() < 0 && myResources.brick() < Math.abs(convertedResources.brick())) {
            missing.append("Brick ");
            enough = false;
        }

        if (!enough) {
            System.err.println("Nicht genügend Ressourcen: " + missing);

            Label errorLabel = new Label("Nicht genügend Ressourcen: " + missing);
            errorLabel.getStylesheets().add("de/uniks/stp25/fonts/style.css");
            errorLabel.getStyleClass().add("labels");
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 13px;");


            PopOver popOver = new PopOver(errorLabel);
            popOver.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            popOver.setDetachable(false);
            popOver.setAutoHide(true);
            popOver.setHeaderAlwaysVisible(false);
            popOver.show(acceptButton);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
                Platform.runLater(popOver::hide);
            }).start();
            return;
        }

        disposables.add(pioneersApi.postMove(gameId, "offer", null, null, convertedResources, this.partnerId).subscribe(
                response -> {
                    if (response.isSuccessful()) {
                        Platform.runLater(
                                () -> System.out.println("Trade accepted successfully: " + response.body())
                        );
                    } else {
                        Platform.runLater(
                                () -> System.err.println("Failed to accept trade: " + response.errorBody())
                        );
                    }
                }, throwable -> System.err.println("Error sending trade offer: " + throwable.getMessage())));

        ((StackPane) this.getParent()).getChildren().remove(this);
    }

    public void onDenyButtonClick(MouseEvent event) {
        System.out.println("Deny button clicked");
        disposables.add(pioneersApi.postMove(gameId, "accept", null, null, null, this.partnerId).subscribe(
                response -> {
                    if (response.isSuccessful()) {
                        Platform.runLater(
                                () -> System.out.println("Trade denied successfully: " + response.body())
                        );
                    } else {
                        Platform.runLater(
                                () -> System.err.println("Failed to deny trade: " + response.errorBody())
                        );
                    }
                }, throwable -> System.err.println("Error denying trade: " + throwable.getMessage())));

        ((StackPane) this.getParent()).getChildren().remove(this);
    }


    ResourceDto convertOfferedResources(ResourceDto offeredResources) {
        return new ResourceDto(
                offeredResources.unknown() * -1,
                offeredResources.grain() * -1,
                offeredResources.brick() * -1,
                offeredResources.ore() * -1,
                offeredResources.lumber() * -1,
                offeredResources.wool() * -1
        );
    }

    @OnDestroy
    public void onDestroy() {
        disposables.clear();
    }
}