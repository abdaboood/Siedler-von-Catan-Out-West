package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.MaritimeTradeService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.io.IOException;
import java.util.HashSet;
import java.util.Objects;

@Component(view = "MaritimeTrade.fxml")
public class MaritimeTradeComponent extends StackPane {
    @FXML
    public ImageView maritimeTradeBackground;
    @FXML
    public Node node1;
    @FXML
    public Node node2;
    @FXML
    public ImageView ownAvatar;
    @FXML
    public Text giveBrickText;
    @FXML
    public Text receiveBrickText;
    @FXML
    public Text giveGrainText;
    @FXML
    public Text receiveGrainText;
    @FXML
    public Text giveOreText;
    @FXML
    public Text receiveOreText;
    @FXML
    public Text giveLumberText;
    @FXML
    public Text receiveLumberText;
    @FXML
    public Text giveWoolText;
    @FXML
    public Text receiveWoolText;
    @FXML
    public StackPane resourceContainer;
    @FXML
    public ImageView tradeButton;
    @FXML
    public StackPane tradeButtonContainer;
    @FXML
    public Button closeMaritimeTrade;
    @FXML
    public VBox validResources;
    @FXML
    public HBox bankRatioBox;

    @Inject
    MaritimeTradeService maritimeTradeService;
    @Inject
    InGameImageRepository imageRepository;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    EventListener eventListener;
    @Inject
    Subscriber subscriber;
    @Inject
    PioneersApi pioneersApi;
    private final String BANK_ID = "684072366f72202b72406465";

    public ObservableList<BuildingDto> buildings = FXCollections.observableArrayList();
    public ObservableList<HarborDto> harbors = FXCollections.observableArrayList();
    public HashSet<String> validHarbors;
    public HashSet<String> alreadyDisplayedHarbors = new HashSet<>();

    private final BehaviorSubject<Integer> brickCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> grainCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> oreCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> lumberCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> woolCount = BehaviorSubject.createDefault(0);
    private final CompositeDisposable disposables = new CompositeDisposable();
    TradeMenuComponent tradeMenuComponent;

    @Inject
    public MaritimeTradeComponent() {
    }

    @OnInit
    public void init() {
        // update ressourceCount
        updateBrick();
        updateGrain();
        updateOre();
        updateLumber();
        updateWool();

        // get all harbors
        disposables.add(pioneersApi.getMap(tokenStorage.getGameId()).subscribe(response -> {
            if (response.isSuccessful()) {
                MapDto mapDto = response.body();
                if (mapDto != null) {
                    harbors.setAll(mapDto.harbors());
                }
            } else {
                System.err.println(response.message());
            }
        }, error -> System.err.println(error.getMessage())));

        // get own buildings
        subscriber.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".buildings.*.created", BuildingDto.class), event -> {
            if (event.data().owner().equals(tokenStorage.getUserId()) && !event.data().type().equals("road")) {
                boolean alreadyExists = buildings.stream().anyMatch(b -> b._id().equals(event.data()._id()));
                if (!alreadyExists) {
                    buildings.add(event.data());
                    validHarbors = maritimeTradeService.getValidHarbors(harbors, buildings);
                    for (String s : validHarbors) {
                        // do not show the same resource again
                        if (alreadyDisplayedHarbors.contains(s)) {
                            continue;
                        }

                        // show resource user can trade with
                        ImageView resource = new ImageView();
                        Text text = new Text("2:1");
                        if (s == null) {
                            resource.setImage(new Image(Constants.QUESTION_PATH));
                            text.setText("3:1");
                            validResources.getChildren().remove(bankRatioBox);

                        } else {
                            switch (s) {
                                case "grain" -> resource.setImage(imageRepository.TWO_D_GRAIN);
                                case "brick" -> resource.setImage(imageRepository.TWO_D_BRICK);
                                case "ore" -> resource.setImage(imageRepository.TWO_D_ORE);
                                case "lumber" -> resource.setImage(imageRepository.TWO_D_LUMBER);
                                case "wool" -> resource.setImage(imageRepository.TWO_D_WOOL);
                            }
                        }
                        resource.setFitHeight(30);
                        resource.setFitWidth(30);
                        resource.setPreserveRatio(true);
                        text.getStyleClass().add("trade-text");

                        HBox box = new HBox(10, resource, text);
                        box.setPrefWidth(100);
                        box.setPrefHeight(25);
                        box.setMinWidth(100);
                        box.setMinHeight(25);
                        box.setMaxWidth(100);
                        box.setMaxHeight(25);
                        box.setAlignment(Pos.CENTER);
                        Platform.runLater(() -> validResources.getChildren().add(box));
                        alreadyDisplayedHarbors.add(s);

                    }
                }
            }
        });
    }

    @OnRender
    public void render() {
        // set style
        maritimeTradeBackground.fitWidthProperty().bind(resourceContainer.widthProperty());
        maritimeTradeBackground.fitHeightProperty().bind(resourceContainer.heightProperty());
        maritimeTradeBackground.setImage(imageRepository.DOMESTIC_BANNER);

        closeMaritimeTrade.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        closeMaritimeTrade.getStyleClass().add("close-trade-button");

        if (tokenStorage.getAvatar() != null) {
            ownAvatar.setImage(new Image(tokenStorage.getAvatar()));
        } else {
            ownAvatar.setImage(new Image(Constants.QUESTION_PATH));
        }

        closeMaritimeTrade.setOnMouseClicked(this::leaveTradeMenu);


    }

    public void sendOffer() {

        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, new ResourceCountDto(grainCount.getValue(), brickCount.getValue(), oreCount.getValue(), lumberCount.getValue(), woolCount.getValue()), BANK_ID).subscribe(response -> {
            if (response.isSuccessful()) {
                Platform.runLater(() -> {
                    Label label = new Label("Trade was successful");
                    label.setTextFill(Color.BLACK);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    pop.show(tradeButton);
                });
            }
            Platform.runLater(() -> {
                String errorMessage;
                try {
                    errorMessage = Objects.requireNonNull(response.errorBody()).string();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                Label label = new Label(message);
                label.setTextFill(Color.RED);
                PopOver pop = new PopOver(label);
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                pop.show(tradeButton);
            });
        });
        disposables.add(sub);

    }

    public void leaveTradeMenu(MouseEvent event) {
        node1.setEffect(null);
        node2.setEffect(null);
        node2.setDisable(false);
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
        }
        resetStatus();
    }

    public void backToTradeMenu() {
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
            if (tradeMenuComponent != null) {
                if (!parent.getChildren().contains(tradeMenuComponent)) {
                    parent.getChildren().add(tradeMenuComponent);
                }
                tradeMenuComponent.toFront();
            }
        }
        resetStatus();
    }

    private void resetStatus() {
        brickCount.onNext(0);
        grainCount.onNext(0);
        oreCount.onNext(0);
        lumberCount.onNext(0);
        woolCount.onNext(0);
    }

    public void giveBrick() {
        Integer value = brickCount.getValue();
        if (value != null && value > -4) {
            brickCount.onNext(value - 1);
        }
    }

    public void receiveBrick() {
        Integer value = brickCount.getValue();
        if (value != null && value < 1) {
            brickCount.onNext(value + 1);
        }
    }

    public void giveGrain() {
        Integer value = grainCount.getValue();
        if (value != null && value > -4) {
            grainCount.onNext(value - 1);
        }
    }

    public void receiveGrain() {
        Integer value = grainCount.getValue();
        if (value != null && value < 1) {
            grainCount.onNext(value + 1);
        }
    }

    public void giveOre() {
        Integer value = oreCount.getValue();
        if (value != null && value > -4) {
            oreCount.onNext(value - 1);
        }
    }

    public void receiveOre() {
        Integer value = oreCount.getValue();
        if (value != null && value < 1) {
            oreCount.onNext(value + 1);
        }
    }

    public void giveLumber() {
        Integer value = lumberCount.getValue();
        if (value != null && value > -4) {
            lumberCount.onNext(value - 1);
        }
    }

    public void receiveLumber() {
        Integer value = lumberCount.getValue();
        if (value != null && value < 1) {
            lumberCount.onNext(value + 1);
        }
    }

    public void giveWool() {
        Integer value = woolCount.getValue();
        if (value != null && value > -4) {
            woolCount.onNext(value - 1);
        }
    }

    public void receiveWool() {
        Integer value = woolCount.getValue();
        if (value != null && value < 1) {
            woolCount.onNext(value + 1);
        }
    }

    private void updateBrick() {
        Disposable sub = brickCount.subscribe(val -> Platform.runLater(() -> {
            if (val > 0) {
                giveBrickText.setText("");
                receiveBrickText.setText(String.valueOf(val));
            } else if (val < 0) {
                giveBrickText.setText(String.valueOf(val));
                receiveBrickText.setText("");
            } else {
                giveBrickText.setText("");
                receiveBrickText.setText("");
            }
            updateTradeButtonVisibility();
        }));
        disposables.add(sub);
    }

    private void updateGrain() {
        Disposable sub = grainCount.subscribe(val -> Platform.runLater(() -> {
            if (val > 0) {
                giveGrainText.setText("");
                receiveGrainText.setText(String.valueOf(val));
            } else if (val < 0) {
                giveGrainText.setText(String.valueOf(val));
                receiveGrainText.setText("");
            } else {
                giveGrainText.setText("");
                receiveGrainText.setText("");
            }
            updateTradeButtonVisibility();
        }));
        disposables.add(sub);
    }

    private void updateOre() {
        Disposable sub = oreCount.subscribe(val -> Platform.runLater(() -> {
            if (val > 0) {
                giveOreText.setText("");
                receiveOreText.setText(String.valueOf(val));
            } else if (val < 0) {
                giveOreText.setText(String.valueOf(val));
                receiveOreText.setText("");
            } else {
                giveOreText.setText("");
                receiveOreText.setText("");
            }
            updateTradeButtonVisibility();
        }));
        disposables.add(sub);
    }

    private void updateLumber() {
        Disposable sub = lumberCount.subscribe(val -> Platform.runLater(() -> {
            if (val > 0) {
                giveLumberText.setText("");
                receiveLumberText.setText(String.valueOf(val));
            } else if (val < 0) {
                giveLumberText.setText(String.valueOf(val));
                receiveLumberText.setText("");
            } else {
                giveLumberText.setText("");
                receiveLumberText.setText("");
            }
            updateTradeButtonVisibility();
        }));
        disposables.add(sub);
    }

    private void updateWool() {
        Disposable sub = woolCount.subscribe(val -> Platform.runLater(() -> {
            if (val > 0) {
                giveWoolText.setText("");
                receiveWoolText.setText(String.valueOf(val));
            } else if (val < 0) {
                giveWoolText.setText(String.valueOf(val));
                receiveWoolText.setText("");
            } else {
                giveWoolText.setText("");
                receiveWoolText.setText("");
            }
            updateTradeButtonVisibility();
        }));
        disposables.add(sub);
    }

    private void updateTradeButtonVisibility() {

        boolean tradeIsValid = false;

        Integer brick = brickCount.getValue();
        Integer grain = grainCount.getValue();
        Integer ore = oreCount.getValue();
        Integer lumber = lumberCount.getValue();
        Integer wool = woolCount.getValue();

        boolean oneIsOne_exceptBrick = (grain == 1 && ore == 0 && lumber == 0 && wool == 0)
                || (ore == 1 && grain == 0 && lumber == 0 && wool == 0)
                || (lumber == 1 && grain == 0 && ore == 0 && wool == 0)
                || (wool == 1 && grain == 0 && ore == 0 && lumber == 0);

        boolean oneIsOne_exceptGrain = (brick == 1 && ore == 0 && lumber == 0 && wool == 0)
                || (ore == 1 && brick == 0 && lumber == 0 && wool == 0)
                || (lumber == 1 && brick == 0 && ore == 0 && wool == 0)
                || (wool == 1 && brick == 0 && ore == 0 && lumber == 0);

        boolean oneIsOne_exceptOre = (brick == 1 && grain == 0 && lumber == 0 && wool == 0)
                || (grain == 1 && brick == 0 && lumber == 0 && wool == 0)
                || (lumber == 1 && brick == 0 && grain == 0 && wool == 0)
                || (wool == 1 && brick == 0 && grain == 0 && lumber == 0);

        boolean oneIsOne_exceptLumber = (brick == 1 && grain == 0 && ore == 0 && wool == 0)
                || (grain == 1 && brick == 0 && ore == 0 && wool == 0)
                || (ore == 1 && brick == 0 && grain == 0 && wool == 0)
                || (wool == 1 && brick == 0 && grain == 0 && ore == 0);

        boolean oneIsOne_exceptWool = (brick == 1 && grain == 0 && ore == 0 && lumber == 0)
                || (grain == 1 && brick == 0 && ore == 0 && lumber == 0)
                || (ore == 1 && brick == 0 && grain == 0 && lumber == 0)
                || (lumber == 1 && brick == 0 && grain == 0 && ore == 0);

        if (
                ((brick == -2 && alreadyDisplayedHarbors.contains("brick")) ||
                        (brick == -3 && alreadyDisplayedHarbors.contains(null)) ||
                        (brick == -4)) &&
                        oneIsOne_exceptBrick
        ) {
            tradeIsValid = true;
        } else if (
                ((grain == -2 && alreadyDisplayedHarbors.contains("grain")) ||
                        (grain == -3 && alreadyDisplayedHarbors.contains(null)) ||
                        (grain == -4)) &&
                        oneIsOne_exceptGrain
        ) {
            tradeIsValid = true;
        } else if (
                ((ore == -2 && alreadyDisplayedHarbors.contains("ore")) ||
                        (ore == -3 && alreadyDisplayedHarbors.contains(null)) ||
                        (ore == -4)) &&
                        oneIsOne_exceptOre
        ) {
            tradeIsValid = true;
        } else if (
                ((lumber == -2 && alreadyDisplayedHarbors.contains("lumber")) ||
                        (lumber == -3 && alreadyDisplayedHarbors.contains(null)) ||
                        (lumber == -4)) &&
                        oneIsOne_exceptLumber
        ) {
            tradeIsValid = true;
        } else if (
                ((wool == -2 && alreadyDisplayedHarbors.contains("wool")) ||
                        (wool == -3 && alreadyDisplayedHarbors.contains(null)) ||
                        (wool == -4)) &&
                        oneIsOne_exceptWool
        ) {
            tradeIsValid = true;
        }

        tradeButtonContainer.setVisible(tradeIsValid);
        tradeButtonContainer.setDisable(!tradeIsValid);
    }

    public void setRootNode(Node node1, Node node2, TradeMenuComponent tradeMenuComponent) {
        this.node1 = node1;
        this.node2 = node2;
        this.tradeMenuComponent = tradeMenuComponent;
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
        disposables.dispose();
    }

}
