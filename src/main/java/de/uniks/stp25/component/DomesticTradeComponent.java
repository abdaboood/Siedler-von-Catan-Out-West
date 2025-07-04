package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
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
import java.util.ArrayList;
import java.util.List;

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

    public ArrayList<PlayerDto> chosenPlayers = new ArrayList<>();
    private final List<ListCell<PlayerDto>> styledCells = new ArrayList<>();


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

                Platform.runLater(() -> {
                    players.setAll(filteredPlayers);
                });
            } else {
                System.err.println(response.code());
            }
        }, error -> {
            System.err.println(error.getMessage());
        }));
    }


    @OnRender
    public void render() {
        domesticTradeBackground.fitWidthProperty().bind(resourceContainer.widthProperty());
        domesticTradeBackground.fitHeightProperty().bind(resourceContainer.heightProperty());
        domesticTradeBackground.setImage(imageRepository.DOMESTIC_BANNER);

        // set style
        tradeUserList.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        tradeUserList.getStyleClass().add("inGameMembers-list");

        closeDomesticTrade.getStylesheets().add("de/uniks/stp25/styles/styles.css");
        closeDomesticTrade.getStyleClass().add("close-trade-button");

        //TODO: lösche diese zeile:
        System.out.println(tokenStorage.getGameId() + " " + tokenStorage.getAccessToken());

        // set AvatarImage
        if (tokenStorage.getAvatar() != null) {
            ownAvatar.setImage(new Image(tokenStorage.getAvatar()));
        } else {
            ownAvatar.setImage(new Image(Constants.QUESTION_PATH));
        }

        // show user for trading
        tradeUserList.setItems(players);
        tradeUserList.setCellFactory(list -> {
            ListCell<PlayerDto> cell = new ComponentListCell<>(app, () -> tradeUserComponentProvider.get());
            cell.setOnMouseClicked(event -> {

                // save chosen player
                PlayerDto player = cell.getItem();
                if (!chosenPlayers.contains(player)) {
                    chosenPlayers.add(player);
                    cell.setStyle(cell.getStyle() + "; -fx-effect: dropshadow(gaussian, deepskyblue, 10, 0.5, 0, 0);");
                    styledCells.add(cell);
                } else {
                    chosenPlayers.remove(player);
                    cell.setStyle("");
                    styledCells.remove(cell);
                }

                tradeButtonContainer.setVisible(!chosenPlayers.isEmpty());
                tradeButtonContainer.setDisable(chosenPlayers.isEmpty());
            });

            return cell;
        });

        closeDomesticTrade.setOnMouseClicked(this::leaveTradeMenu);

    }

    public void sendOffer() {

        // get own resources
        Disposable sub = pioneersApi.getPlayer(tokenStorage.getGameId(), tokenStorage.getUserId()).subscribe(response -> {
            if (response.isSuccessful()) {
                ResourceDto resourceDto = response.body().resources();

                // check if user has enough resource to trade
                if (resourceDto.brick() >= (brickCount.getValue() * -1)
                        && resourceDto.grain() >= (grainCount.getValue() * -1)
                        && resourceDto.ore() >= (oreCount.getValue() * -1)
                        && resourceDto.lumber() >= (lumberCount.getValue() * -1)
                        && resourceDto.wool() >= (woolCount.getValue() * -1)) {

                    System.out.println("Anzahl geschafft");
                    // send initial tradeOffer to chosenPlayer
                    System.out.println(chosenPlayers.size());
                    System.out.println(chosenPlayers);
                    for (PlayerDto player : chosenPlayers) {
                        //TODO: probleme hier -> er schafft die if schleife nicht
                        System.out.println("Ist nicht leer");
                        if (!player.userId().equals(tokenStorage.getUserId())) {
                            System.out.println("postMove geschafft");
                            Disposable sub2 = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, new ResourceCountDto((grainCount.getValue() * -1), (brickCount.getValue() * -1), (oreCount.getValue() * -1), (lumberCount.getValue() * -1), (woolCount.getValue() * -1)), player.userId()).subscribe(response2 -> {
                                if (response2.isSuccessful()) {
                                    PopOver pop = new PopOver(new Label("Initial Trade started"));
                                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                                    Platform.runLater(() -> pop.show(tradeButton));
                                } else {
                                    System.out.println(response2.message());
                                    Label label = new Label(response2.message());
                                    label.setTextFill(Color.RED);
                                    PopOver pop = new PopOver(label);
                                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                                    Platform.runLater(() -> pop.show(tradeButton));
                                }
                            });
                            disposables.add(sub2);
                        } else {
                            System.out.println("Genau hier stimmt was nicht");
                        }
                    }
                } else {
                    System.out.println("You don't have enough Resources");
                    Label label = new Label("You don't have enough Resources");
                    label.setTextFill(Color.RED);
                    PopOver pop = new PopOver(label);
                    pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                    Platform.runLater(() -> pop.show(tradeButton));
                }
            }
        });
        disposables.add(sub);


        //TODO:
        // buttons anzeigen bei ausgewählten spielern

        // resetStatus for next trade
        //resetStatus();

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
        // TODO: Go back to Menu
        node1.setEffect(null);
        node2.setEffect(null);
        node2.setDisable(false);
        if (this.getParent() instanceof StackPane parent) {
            parent.getChildren().remove(this);
        }
        resetStatus();

    }

    private void resetStatus() {
        brickCount.onNext(0);
        grainCount.onNext(0);
        oreCount.onNext(0);
        lumberCount.onNext(0);
        woolCount.onNext(0);
        chosenPlayers.clear();
        for (ListCell<PlayerDto> cell : styledCells) {
            cell.setStyle("");
        }
        styledCells.clear();

    }

    public void setRootNode(Node node1, Node node2) {
        this.node1 = node1;
        this.node2 = node2;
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
        }));
        disposables.add(sub);
    }


    @OnDestroy
    public void destroy() {
        disposables.dispose();
        resetStatus();
    }
}
