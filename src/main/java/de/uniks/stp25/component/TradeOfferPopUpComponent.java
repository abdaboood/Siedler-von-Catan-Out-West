package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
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
    public StackPane popupStack;
    @FXML
    public ImageView backgroundImageView;
    @FXML
    public VBox contentVBox;
    @FXML
    public Label traderNameLabel;
    @FXML
    public Button acceptButton;
    @FXML
    public Button denyButton;
    @FXML
    public VBox resourcesToExchangeContainer;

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
        disposables = new CompositeDisposable();
    }

    @FXML
    public void initialize() {
        // Hintergrundbild initial setzen
        String backgroundImagePath = "/de/uniks/stp25/icons/trading/TradeOfferPopUpBackground.png";
        Image bgImage = new Image(Objects.requireNonNull(getClass().getResource(backgroundImagePath)).toExternalForm());
        backgroundImageView.setImage(bgImage);
        backgroundImageView.setFitHeight(300);

        acceptButton.setOnMouseClicked(this::onAcceptButtonClick);
        denyButton.setOnMouseClicked(this::onDenyButtonClick);
    }

    public void init(ResourceDto offeredResource, String style, String partnerId) {
        this.partnerId = partnerId;
        this.offeredResources = offeredResource;
        this.userId = tokenStorage.getUserId();
        this.gameId = tokenStorage.getGameId();

        convertedResources = convertOfferedResources(offeredResource);

        // Trader-Name setzen
        disposables.add(usersApi.getUser(tokenStorage.getAccessToken(), partnerId).subscribe(
                user -> {
                    if (user.isSuccessful() && user.body() != null) {
                        Platform.runLater(() -> traderNameLabel.setText("Offer from " + user.body().name()));
                    }
                },
                error -> System.err.println("Error fetching partner name: " + error.getMessage())
        ));

        // Ressourcen des Spielers holen
        disposables.add(pioneersApi.getPlayer(gameId, userId)
                .subscribe(player -> {
                            if (player.isSuccessful() && player.body() != null) {
                                myResources = new ResourceDto(
                                        player.body().resources().unknown(),
                                        player.body().resources().grain(),
                                        player.body().resources().brick(),
                                        player.body().resources().ore(),
                                        player.body().resources().lumber(),
                                        player.body().resources().wool()
                                );
                            }
                        },
                        error -> System.err.println("Error fetching player resources: " + error.getMessage())));

        // Ressourcenanzeige bauen
        resourcesToExchangeContainer.getChildren().clear();
        addResourceIfPresent("grain", convertedResources.grain(), style);
        addResourceIfPresent("lumber", convertedResources.lumber(), style);
        addResourceIfPresent("wool", convertedResources.wool(), style);
        addResourceIfPresent("ore", convertedResources.ore(), style);
        addResourceIfPresent("brick", convertedResources.brick(), style);

        // Hintergrundhöhe anpassen, wenn Ressourcen dynamisch hinzugefügt wurden
        Platform.runLater(() -> {
            double vboxHeight = contentVBox.getHeight();
            backgroundImageView.setFitHeight(vboxHeight + 22); // Puffer für unteren Rand, anpassen falls nötig
        });
    }

    private void addResourceIfPresent(String resourceType, int count, String style) {
        if (count == 0) return;

        HBox resourceBox = new HBox(10);
        resourceBox.setAlignment(Pos.CENTER_RIGHT);

        // Count-Label (+1/-1, farbig)
        Label resourceLabel = new Label(
                (count > 0 ? "+" : "") + count
        );
        resourceLabel.setStyle("-fx-font-size: 21px; -fx-font-weight: bold;" +
                (count > 0 ? "-fx-text-fill: #24B600;" : "-fx-text-fill: #D74C4C;"));
        HBox.setMargin(resourceLabel, new Insets(0, 12, 0, 0)); // Mehr Abstand zur Karte

        // Resource-Karten-Background
        String cardBgPath = "/de/uniks/stp25/icons/trading/resourceBackground.jpg";
        ImageView cardBackground = new ImageView(
                Objects.requireNonNull(getClass().getResource(cardBgPath)).toExternalForm()
        );
        cardBackground.setFitWidth(54);
        cardBackground.setFitHeight(62);
        cardBackground.setPreserveRatio(false);

        // Resource-Icon (je nach style)
        String styleFolder = style.equals("twoD") ? "twoD" : "threeD";
        String imagePath = String.format("/de/uniks/stp25/icons/inGame/%s/resources/%s.png", styleFolder, resourceType);
        ImageView resourceImage = new ImageView(
                Objects.requireNonNull(getClass().getResource(imagePath)).toExternalForm()
        );
        resourceImage.setFitWidth(32);
        resourceImage.setFitHeight(32);
        resourceImage.setPreserveRatio(true);

        StackPane cardPane = new StackPane(cardBackground, resourceImage);
        cardPane.setPrefSize(54, 62);

        resourceBox.getChildren().addAll(resourceLabel, cardPane);
        resourcesToExchangeContainer.getChildren().add(resourceBox);
    }

    public void onAcceptButtonClick(MouseEvent event) {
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
            Label errorLabel = new Label("Nicht genügend Ressourcen: " + missing);
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 13px;");

            PopOver popOver = new PopOver(errorLabel);
            popOver.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            popOver.setDetachable(false);
            popOver.setAutoHide(true);
            popOver.setHeaderAlwaysVisible(false);
            popOver.show(acceptButton);
            new Thread(() -> {
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
                Platform.runLater(popOver::hide);
            }).start();
            return;
        }

        disposables.add(pioneersApi.postMove(gameId, "offer", null, null, convertedResources, this.partnerId).subscribe(
                response -> Platform.runLater(() -> System.out.println("Trade accepted: " + response.body())),
                throwable -> System.err.println("Error sending trade offer: " + throwable.getMessage())
        ));

        ((StackPane) this.getParent()).getChildren().remove(this);
    }

    public void onDenyButtonClick(MouseEvent event) {
        disposables.add(pioneersApi.postMove(gameId, "accept", null, null, null, this.partnerId).subscribe(
                response -> Platform.runLater(() -> System.out.println("Trade denied: " + response.body())),
                throwable -> System.err.println("Error denying trade: " + throwable.getMessage())
        ));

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
