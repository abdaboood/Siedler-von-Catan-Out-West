package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;

import javax.inject.Inject;
import javax.inject.Provider;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "DomesticTrade.fxml")
public class DomesticTradeComponent extends VBox {

    @FXML
    public ImageView domesticTradeBackground;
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
    ListView<PlayerDto> tradeUserList;
    @FXML
    public Button closeDomesticTrade;

    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    public InGameImageRepository imageRepository;
    @Inject
    public UsersApi usersApi;
    @Inject
    PioneersApi pioneersApi;
    public ObservableList<PlayerDto> players = FXCollections.observableArrayList();
    @Inject
    Provider<TradeUserComponent> tradeUserComponentProvider;

    private final List<ListCell<PlayerDto>> styledCells = new ArrayList<>();
    private PlayerDto chosenPlayer;
    TradeMenuComponent tradeMenuComponent;


    private final BehaviorSubject<Integer> brickCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> grainCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> oreCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> lumberCount = BehaviorSubject.createDefault(0);
    private final BehaviorSubject<Integer> woolCount = BehaviorSubject.createDefault(0);
    private final CompositeDisposable disposables = new CompositeDisposable();


    @Inject
    public DomesticTradeComponent() {
    }

    @OnInit
    public void init() {
        // update ressourceCount
        updateBrick();
        updateGrain();
        updateOre();
        updateLumber();
        updateWool();

        disposables.add(pioneersApi.getPlayers(tokenStorage.getGameId()).subscribe(response -> {
            if (response.isSuccessful()) {
                List<PlayerDto> playerList = response.body();

                // show every user except me
                List<PlayerDto> filteredPlayers = playerList.stream()
                        .filter(p -> !p.userId().equals(tokenStorage.getUserId()))
                        .toList();

                Platform.runLater(() -> players.setAll(filteredPlayers));
            } else {
                System.err.println(response.message());
            }
        }, error -> System.err.println(error.getMessage())));
    }


    @OnRender
    public void render() {
        domesticTradeBackground.fitWidthProperty().bind(resourceContainer.widthProperty());
        domesticTradeBackground.fitHeightProperty().bind(resourceContainer.heightProperty());
        domesticTradeBackground.setImage(imageRepository.getTradingImage(DOMESTIC_BANNER_NAME));

        // set style
        tradeUserList.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        tradeUserList.getStyleClass().add("inGameMembers-list");

        closeDomesticTrade.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        closeDomesticTrade.getStyleClass().add("close-trade-button");

        // set AvatarImage
        if (tokenStorage.getAvatar() != null) {
            ownAvatar.setImage(new Image(tokenStorage.getAvatar()));
        } else {
            ownAvatar.setImage(imageRepository.getDEFAULT());
        }

        // show user for trading
        tradeUserList.setItems(players);
        tradeUserList.setCellFactory(list -> {
            ListCell<PlayerDto> cell = new ComponentListCell<>(app, () -> tradeUserComponentProvider.get());
            cell.setOnMouseClicked(event -> {

                if (chosenPlayer != null) {
                    // reset chosenPlayer
                    if (chosenPlayer.equals(cell.getItem())) {
                        cell.setStyle("");
                        chosenPlayer = null;
                    } else {
                        // change chosenPlayer
                        for (ListCell<PlayerDto> styledCell : styledCells) {
                            styledCell.setStyle("");
                        }
                        chosenPlayer = cell.getItem();
                        cell.setStyle(cell.getStyle() + "; -fx-effect: dropshadow(gaussian, deepskyblue, 10, 0.5, 0, 0);");
                        styledCells.add(cell);
                    }
                } else {
                    // set initial chosenPlayer
                    chosenPlayer = cell.getItem();
                    cell.setStyle(cell.getStyle() + "; -fx-effect: dropshadow(gaussian, deepskyblue, 10, 0.5, 0, 0);");
                    styledCells.add(cell);
                }
            });
            return cell;
        });

        closeDomesticTrade.setOnMouseClicked(this::leaveTradeMenu);
    }

    public void sendOffer() {

        Disposable sub = pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()).subscribe(response -> {
            if (response.isSuccessful()) {

                // check if user has enough resource to trade
                ResourceDto resourceDto = response.body().resources();
                if (resourceDto.brick() >= (brickCount.getValue() * -1)
                        && resourceDto.grain() >= (grainCount.getValue() * -1)
                        && resourceDto.ore() >= (oreCount.getValue() * -1)
                        && resourceDto.lumber() >= (lumberCount.getValue() * -1)
                        && resourceDto.wool() >= (woolCount.getValue() * -1)) {

                    // send initial tradeOffer to chosenPlayer
                    if (chosenPlayer != null) {
                        Disposable sub2 = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, new ResourceCountDto(grainCount.getValue(), brickCount.getValue(), oreCount.getValue(), lumberCount.getValue(), woolCount.getValue()), chosenPlayer.userId()).subscribe(response2 -> {
                            if (response2.isSuccessful()) {
                                Platform.runLater(() -> {
                                    PopOver pop = new PopOver(new Label("Initial Trade started"));
                                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                                    pop.show(tradeButton);
                                });
                            } else {
                                Platform.runLater(() -> {
                                    String errorMessage;
                                    try {
                                        errorMessage = Objects.requireNonNull(response2.errorBody()).string();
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

                            }
                        });
                        disposables.add(sub2);
                    } else {
                        // send initial tradeOffer to every Player
                        Disposable sub3 = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, new ResourceCountDto(grainCount.getValue(), brickCount.getValue(), oreCount.getValue(), lumberCount.getValue(), woolCount.getValue()), null).subscribe(response3 -> {
                            if (response3.isSuccessful()) {
                                Platform.runLater(() -> {
                                    PopOver pop = new PopOver(new Label("Initial Trade started"));
                                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                                    pop.show(tradeButton);
                                });
                            } else {
                                Platform.runLater(() -> {
                                    String errorMessage;
                                    try {
                                        errorMessage = Objects.requireNonNull(response3.errorBody()).string();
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

                            }
                        });
                        disposables.add(sub3);
                    }
                } else {
                    Platform.runLater(() -> {
                        Label label = new Label("You don't have enough Resources");
                        label.setTextFill(Color.RED);
                        PopOver pop = new PopOver(label);
                        pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                        pop.show(tradeButton);
                    });
                }
            }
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
        chosenPlayer = null;
        for (ListCell<PlayerDto> cell : styledCells) {
            cell.setStyle("");
        }
        styledCells.clear();

    }

    public void setRootNode(Node node1, Node node2, TradeMenuComponent tradeMenuComponent) {
        this.node1 = node1;
        this.node2 = node2;
        this.tradeMenuComponent = tradeMenuComponent; // Speichere die Referenz
    }

    public void giveBrick() {
        Integer value = brickCount.getValue();
        if (value != null) {
            brickCount.onNext(value - 1);
        }
    }

    public void receiveBrick() {
        Integer value = brickCount.getValue();
        if (value != null) {
            brickCount.onNext(value + 1);
        }
    }

    public void giveGrain() {
        Integer value = grainCount.getValue();
        if (value != null) {
            grainCount.onNext(value - 1);
        }
    }

    public void receiveGrain() {
        Integer value = grainCount.getValue();
        if (value != null) {
            grainCount.onNext(value + 1);
        }
    }

    public void giveOre() {
        Integer value = oreCount.getValue();
        if (value != null) {
            oreCount.onNext(value - 1);
        }
    }

    public void receiveOre() {
        Integer value = oreCount.getValue();
        if (value != null) {
            oreCount.onNext(value + 1);
        }
    }

    public void giveLumber() {
        Integer value = lumberCount.getValue();
        if (value != null) {
            lumberCount.onNext(value - 1);
        }
    }

    public void receiveLumber() {
        Integer value = lumberCount.getValue();
        if (value != null) {
            lumberCount.onNext(value + 1);
        }
    }

    public void giveWool() {
        Integer value = woolCount.getValue();
        if (value != null) {
            woolCount.onNext(value - 1);
        }
    }

    public void receiveWool() {
        Integer value = woolCount.getValue();
        if (value != null) {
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
        if (players.isEmpty()) {
            hasPositive = false;
            hasNegative = false;
        }

        tradeButtonContainer.setVisible(hasNegative && hasPositive);
        tradeButtonContainer.setDisable(!(hasNegative && hasPositive));
    }


    @OnDestroy
    public void destroy() {
        disposables.dispose();
        resetStatus();
    }
}
