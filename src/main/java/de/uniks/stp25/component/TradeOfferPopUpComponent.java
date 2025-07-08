package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.ResourceCountDto;
import de.uniks.stp25.api.dto.ResourceDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component(view = "TradeOfferPopUp.fxml")
public class TradeOfferPopUpComponent extends VBox {

    @FXML
    StackPane popupStack;
    @FXML
    Label traderNameLabel;
    @FXML
    VBox resourcesLeftBox;
    @FXML
    VBox resourcesRightBox;
    @FXML
    Button acceptButton;
    @FXML
    Button denyButton;

    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    Subscriber subscriber;

    private final CompositeDisposable disposables = new CompositeDisposable();
    private ResourceDto myResources;
    private ResourceCountDto convertedResources;
    private String gameId;
    String userId;
    private String partnerId;
    String tradeMessage;

    @Inject
    public TradeOfferPopUpComponent() {
        super();
    }

    @FXML
    public void initialize() {
        acceptButton.setOnMouseClicked(this::onAcceptButtonClick);
        denyButton.setOnMouseClicked(this::onDenyButtonClick);
    }

    public void init(ResourceCountDto offeredResource, String style, String partnerId) {
        this.partnerId = partnerId;
        this.userId = tokenStorage.getUserId();
        this.gameId = tokenStorage.getGameId();
        this.convertedResources = convertOfferedResources(offeredResource);

        // Load partner name for the offer
        disposables.add(
                usersApi.getUser(tokenStorage.getAccessToken(), partnerId).subscribe(
                        resp -> {
                            if (resp.isSuccessful() && resp.body() != null) {
                                Platform.runLater(() ->
                                        traderNameLabel.setText("Offer from " + resp.body().name())
                                );
                            }
                        },
                        err -> System.err.println("Error fetching partner name: " + err.getMessage())
                )
        );

        // Load own resources for validation
        disposables.add(
                pioneersApi.getPlayer(gameId, userId).subscribe(
                        resp -> {
                            if (resp.isSuccessful() && resp.body() != null) {
                                var r = resp.body().resources();
                                myResources = new ResourceDto(
                                        r.unknown(), r.grain(), r.brick(),
                                        r.ore(), r.lumber(), r.wool()
                                );
                            }
                        },
                        err -> System.err.println("Error fetching player resources: " + err.getMessage())
                )
        );

        // Set up the resource boxes
        List<HBox> boxes = new ArrayList<>();
        addIfPresent(boxes, "grain", convertedResources.grain(), style);
        addIfPresent(boxes, "lumber", convertedResources.lumber(), style);
        addIfPresent(boxes, "wool", convertedResources.wool(), style);
        addIfPresent(boxes, "ore", convertedResources.ore(), style);
        addIfPresent(boxes, "brick", convertedResources.brick(), style);

        // Right Box: first three resources
        resourcesRightBox.getChildren().clear();
        for (int i = 0; i < boxes.size() && i < 3; i++) {
            resourcesRightBox.getChildren().add(boxes.get(i));
        }

        // Left Box: remaining resources
        resourcesLeftBox.getChildren().clear();
        if (boxes.size() > 3) {
            resourcesLeftBox.getChildren().addAll(boxes.subList(3, boxes.size()));
        }
    }

    private void addIfPresent(List<HBox> list,
                              String resourceType, int count, String style) {
        if (count == 0) return;

        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_RIGHT);

        Label lbl = new Label((count > 0 ? "+" : "") + count);
        lbl.setStyle(
                "-fx-font-size:21px;-fx-font-weight:bold;" +
                        (count > 0 ? "-fx-text-fill:#24B600;" : "-fx-text-fill:#D74C4C;")
        );
        HBox.setMargin(lbl, new Insets(0, 12, 0, 0));

        String bgPath = "/de/uniks/stp25/icons/trading/resourceBackground.jpg";
        ImageView bg = new ImageView(
                Objects.requireNonNull(getClass().getResource(bgPath)).toExternalForm()
        );
        bg.setFitWidth(54);
        bg.setFitHeight(62);
        bg.setPreserveRatio(false);

        String folder = style.equals("twoD") ? "twoD" : "threeD";
        String iconPath = String.format(
                "/de/uniks/stp25/icons/inGame/%s/resources/%s.png",
                folder, resourceType
        );
        ImageView icon = new ImageView(
                Objects.requireNonNull(getClass().getResource(iconPath)).toExternalForm()
        );
        icon.setFitWidth(32);
        icon.setFitHeight(32);
        icon.setPreserveRatio(true);

        StackPane card = new StackPane(bg, icon);
        card.setPrefSize(54, 62);

        hbox.getChildren().addAll(lbl, card);
        list.add(hbox);
    }

    public void onAcceptButtonClick(MouseEvent event) {
        if (myResources == null || convertedResources == null) return;
        StringBuilder missing = new StringBuilder();
        boolean enough = true;

        if (convertedResources.grain() < 0 &&
                myResources.grain() < Math.abs(convertedResources.grain())) {
            missing.append("Grain ");
            enough = false;
        }
        if (convertedResources.lumber() < 0 &&
                myResources.lumber() < Math.abs(convertedResources.lumber())) {
            missing.append("Lumber ");
            enough = false;
        }
        if (convertedResources.wool() < 0 &&
                myResources.wool() < Math.abs(convertedResources.wool())) {
            missing.append("Wool ");
            enough = false;
        }
        if (convertedResources.ore() < 0 &&
                myResources.ore() < Math.abs(convertedResources.ore())) {
            missing.append("Ore ");
            enough = false;
        }
        if (convertedResources.brick() < 0 &&
                myResources.brick() < Math.abs(convertedResources.brick())) {
            missing.append("Brick ");
            enough = false;
        }

        if (!enough) {
            Label error = new Label("Nicht genügend Ressourcen: " + missing);
            error.setStyle("-fx-text-fill: red; -fx-font-size:13px;");
            PopOver po = new PopOver(error);
            po.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
            po.setDetachable(false);
            po.setAutoHide(true);
            po.show(acceptButton);
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                }
                Platform.runLater(po::hide);
            }).start();
            return;
        }

        disposables.add(
                pioneersApi.postMove(gameId, "offer", null, null, convertedResources, partnerId)
                        .subscribe(
                                resp -> Platform.runLater(() ->
                                        tradeMessage = resp.message()),
                                err -> System.err.println("Error sending trade offer: " + err.getMessage())
                        )
        );
        ((StackPane) this.getParent()).getChildren().remove(this);
    }

    public void onDenyButtonClick(MouseEvent event) {
        disposables.add(
                pioneersApi.postMove(gameId, "offer", null, null, new ResourceCountDto(0, 0, 0, 0, 0), partnerId)
                        .subscribe(
                                resp -> Platform.runLater(() ->
                                        tradeMessage = resp.message()),
                                err -> System.err.println("Error denying trade: " + err.getMessage())
                        )
        );
        ((StackPane) this.getParent()).getChildren().remove(this);
    }

    private ResourceCountDto convertOfferedResources(ResourceCountDto r) {
        return new ResourceCountDto(
                r.grain() * -1,
                r.brick() * -1,
                r.ore() * -1,
                r.lumber() * -1,
                r.wool() * -1
        );
    }

    @OnDestroy
    public void onDestroy() {
        disposables.clear();
    }
}
