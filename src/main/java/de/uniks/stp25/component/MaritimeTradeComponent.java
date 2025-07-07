package de.uniks.stp25.component;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.MaritimeTradeService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.HashSet;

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

    public ObservableList<BuildingDto> buildings = FXCollections.observableArrayList();
    public ObservableList<HarborDto> harbors = FXCollections.observableArrayList();
    public HashSet<String> validHarbors;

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
        //TODO: nur erlauben, von der selben ressource hochzuzählen
        updateBrick();
        updateGrain();
        updateOre();
        updateLumber();
        updateWool();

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

        subscriber.subscribe(eventListener.listen("games." + tokenStorage.getGameId() + ".buildings.*.created", BuildingDto.class), event -> {
            if (event.data().owner().equals(tokenStorage.getUserId()) && !event.data().type().equals("road")) {
                boolean alreadyExists = buildings.stream().anyMatch(b -> b._id().equals(event.data()._id()));
                if (!alreadyExists) {
                    buildings.add(event.data());
                    validHarbors = maritimeTradeService.getValidHarbors(harbors, buildings);
                    for (String s : validHarbors) {
                        //TODO: Erstelle für jeden neuen validen Hafen eine Hbox mit der Bild und der Wertigkeit
                        if (s == null) {
                            System.out.println("Null validHarbor");
                        } else if (s.equals("grain")) {
                            System.out.println("Grain validHarbor");
                        } else if (s.equals("brick")) {
                            System.out.println("Brick validHarbor");
                        } else if (s.equals("ore")) {
                            System.out.println("Ore validHarbor");
                        } else if (s.equals("lumber")) {
                            System.out.println("Lumber validHarbor");
                        } else if (s.equals("wool")) {
                            System.out.println("Wool validHarbor");
                        }
                    }
                }
            }
        });
    }

    @OnRender
    public void render() {
        maritimeTradeBackground.fitWidthProperty().bind(resourceContainer.widthProperty());
        maritimeTradeBackground.fitHeightProperty().bind(resourceContainer.heightProperty());
        maritimeTradeBackground.setImage(imageRepository.DOMESTIC_BANNER);

        closeMaritimeTrade.setOnMouseClicked(this::leaveTradeMenu);


    }

    public void sendOffer() {

        for (HarborDto harborDto : harbors) {
            System.out.println("Harbor: " + harborDto);
        }

        for (BuildingDto buildingDto : buildings) {
            System.out.println("Building: " + buildingDto);
        }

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
        brickCount.onNext(brickCount.getValue() - 1);
    }

    public void receiveBrick() {
        brickCount.onNext(brickCount.getValue() + 1);
    }

    public void giveGrain() {
        grainCount.onNext(grainCount.getValue() - 1);
    }

    public void receiveGrain() {
        grainCount.onNext(grainCount.getValue() + 1);
    }

    public void giveOre() {
        oreCount.onNext(oreCount.getValue() - 1);
    }

    public void receiveOre() {
        oreCount.onNext(oreCount.getValue() + 1);
    }

    public void giveLumber() {
        lumberCount.onNext(lumberCount.getValue() - 1);
    }

    public void receiveLumber() {
        lumberCount.onNext(lumberCount.getValue() + 1);
    }

    public void giveWool() {
        woolCount.onNext(woolCount.getValue() - 1);
    }

    public void receiveWool() {
        woolCount.onNext(woolCount.getValue() + 1);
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
        int[] values = {
                grainCount.getValue() * -1,
                brickCount.getValue() * -1,
                oreCount.getValue() * -1,
                lumberCount.getValue() * -1,
                woolCount.getValue() * -1
        };

        boolean hasPositive = false;
        boolean hasNegative = false;

        for (int v : values) {
            if (v > 0) hasPositive = true;
            if (v < 0) hasNegative = true;
            if (hasPositive && hasNegative) break;
        }

        tradeButtonContainer.setVisible(hasNegative && hasPositive);
        tradeButtonContainer.setDisable(!(hasNegative && hasPositive));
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
