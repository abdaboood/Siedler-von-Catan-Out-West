package de.uniks.stp25.component;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.InGameImageRepository;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.io.IOException;
import java.util.*;
import java.util.stream.Stream;

import static de.uniks.stp25.util.InGameImageRepository.*;

@Component(view = "YearOfPlentyCard.fxml")
public class YearOfPlentyCardComponent extends StackPane {
    @Param("style")
    public String style;

    @FXML ImageView woolImage, brickImage, grainImage, lumberImage, oreImage;
    @FXML Label countWood, countBrick, countGrain, countSheep, countOre;
    @FXML ImageView addWoodImg, removeWoodImg;
    @FXML ImageView addBrickImg, removeBrickImg;
    @FXML ImageView addGrainImg, removeGrainImg;
    @FXML ImageView addSheepImg, removeSheepImg;
    @FXML ImageView addOreImg, removeOreImg;
    @FXML
    private Pane backgroundPane;
    @FXML
    public ImageView takeButton;

    private final Map<Resource, Integer> selectedResources = new EnumMap<>(Resource.class);

    @Inject InGameImageRepository inGameImageRepository;
    @Inject TokenStorage tokenStorage;
    @Inject PioneersApi pioneersApi;
    @Inject Subscriber subscriber;

    private DevelopmentCardsScreenComponent devScreen;
    private Runnable onFinished;

    public enum Resource { WOOD, BRICK, GRAIN, SHEEP, ORE }

    @Inject
    public YearOfPlentyCardComponent() {
    }
    private final CompositeDisposable disposables = new CompositeDisposable();


    @FXML
    public void initialize() {
        for (Resource res : Resource.values()) {
            selectedResources.put(res, 0);
        }
        Stream.of(countWood, countBrick, countGrain, countSheep, countOre)
                .forEach(label -> label.getStyleClass().add("textL"));
        updateLabels();
        setBackgroundImage();
        takeButton.setImage(new Image(TAKE));

        // Plus-Minus Icons setzen
        addWoodImg.setImage(new Image(InGameImageRepository.PLUS_ICON));
        removeWoodImg.setImage(new Image(InGameImageRepository.MINUS_ICON));
        addBrickImg.setImage(new Image(InGameImageRepository.PLUS_ICON));
        removeBrickImg.setImage(new Image(InGameImageRepository.MINUS_ICON));
        addGrainImg.setImage(new Image(InGameImageRepository.PLUS_ICON));
        removeGrainImg.setImage(new Image(InGameImageRepository.MINUS_ICON));
        addSheepImg.setImage(new Image(InGameImageRepository.PLUS_ICON));
        removeSheepImg.setImage(new Image(InGameImageRepository.MINUS_ICON));
        addOreImg.setImage(new Image(InGameImageRepository.PLUS_ICON));
        removeOreImg.setImage(new Image(InGameImageRepository.MINUS_ICON));

        // Klick-Verhalten
        addWoodImg.setOnMouseClicked(e -> addResource(Resource.WOOD));
        removeWoodImg.setOnMouseClicked(e -> removeResource(Resource.WOOD));
        addBrickImg.setOnMouseClicked(e -> addResource(Resource.BRICK));
        removeBrickImg.setOnMouseClicked(e -> removeResource(Resource.BRICK));
        addGrainImg.setOnMouseClicked(e -> addResource(Resource.GRAIN));
        removeGrainImg.setOnMouseClicked(e -> removeResource(Resource.GRAIN));
        addSheepImg.setOnMouseClicked(e -> addResource(Resource.SHEEP));
        removeSheepImg.setOnMouseClicked(e -> removeResource(Resource.SHEEP));
        addOreImg.setOnMouseClicked(e -> addResource(Resource.ORE));
        removeOreImg.setOnMouseClicked(e -> removeResource(Resource.ORE));
    }

    private void addResource(Resource type) {
        if (getTotalSelected() >= 2) return;
        selectedResources.put(type, selectedResources.get(type) + 1);
        updateLabels();
    }

    private void removeResource(Resource type) {
        int current = selectedResources.get(type);
        if (current > 0) {
            selectedResources.put(type, current - 1);
            updateLabels();
        }
    }

    private int getTotalSelected() {
        return selectedResources.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void updateLabels() {
        countWood.setText(String.valueOf(selectedResources.get(Resource.WOOD)));
        countBrick.setText(String.valueOf(selectedResources.get(Resource.BRICK)));
        countGrain.setText(String.valueOf(selectedResources.get(Resource.GRAIN)));
        countSheep.setText(String.valueOf(selectedResources.get(Resource.SHEEP)));
        countOre.setText(String.valueOf(selectedResources.get(Resource.ORE)));

        int total = getTotalSelected();
        boolean canAdd = total < 2;

        // Disable alle + Buttons
        addWoodImg.setDisable(!canAdd);
        addBrickImg.setDisable(!canAdd);
        addGrainImg.setDisable(!canAdd);
        addSheepImg.setDisable(!canAdd);
        addOreImg.setDisable(!canAdd);

        // Nur - Buttons aktiv lassen, die einen Wert > 0 haben
        removeWoodImg.setDisable(selectedResources.get(Resource.WOOD) == 0);
        removeBrickImg.setDisable(selectedResources.get(Resource.BRICK) == 0);
        removeGrainImg.setDisable(selectedResources.get(Resource.GRAIN) == 0);
        removeSheepImg.setDisable(selectedResources.get(Resource.SHEEP) == 0);
        removeOreImg.setDisable(selectedResources.get(Resource.ORE) == 0);
    }

    @OnRender
    public void setup() {
        resetSelectedResources();
        updateLabels();
    }
    private void resetSelectedResources() {
        selectedResources.replaceAll((res, v) -> 0);
    }

    @FXML
    public void takeButtonOnClicked() {
        if (getTotalSelected() != 2) {
            showTakeButtonPopOver("Please choose exactly 2 resources.");
            return;
        }

        Map<String, Integer> chosenResources = new HashMap<>();
        selectedResources.forEach((res, count) -> {
            if (count > 0) {
                String key = switch (res) {
                    case WOOD -> "lumber";
                    case SHEEP -> "wool";
                    default -> res.name().toLowerCase();
                };
                chosenResources.put(key, count);
            }
        });

        if (chosenResources.values().stream().mapToInt(i -> i).sum() != 2) {
            return;
        }

        Disposable sub = pioneersApi.postMonopolyMove(
                tokenStorage.getGameId(),
                "year-of-plenty",
                null,
                null,
                chosenResources,
                null,
                "year-of-plenty"
        ).subscribe(response2 -> {
            if (response2.isSuccessful()) {
                Platform.runLater(() -> {
                    if (devScreen != null) devScreen.exit();
                    ((StackPane) getParent()).getChildren().remove(this);
                    if (onFinished != null) onFinished.run();
                });
            } else {
                try {
                    String errorMessage = Objects.requireNonNull(response2.errorBody()).string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    System.out.println("❌ Error: " + message);
                } catch (IOException e) {
                    System.err.println("❌ Failed to parse error response: " + e.getMessage());
                }
            }
        });

        disposables.add(sub);
    }

    private void setBackgroundImage() {
        Image image = new Image(InGameImageRepository.YEAR_OF_PLENTY_BACKGROUND);

        BackgroundImage backgroundImage = new BackgroundImage(
                image,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(700, 300, true, true, true, false)
        );

        backgroundPane.setBackground(new Background(backgroundImage));
        backgroundPane.setMaxWidth(700);
        backgroundPane.setMaxHeight(300);
        backgroundPane.toBack();
    }



    public void setDevScreen(DevelopmentCardsScreenComponent screen) {
        this.devScreen = screen;
    }

    public void setOnFinished(Runnable onFinished) {
        this.onFinished = onFinished;
    }
    private void showTakeButtonPopOver(String message) {
        Label label = new Label(message);
        label.setTextFill(Color.BLACK);
        label.setStyle("-fx-font-size: 12px; -fx-padding: 5;");

        PopOver pop = new PopOver(label);
        pop.setArrowLocation(PopOver.ArrowLocation.BOTTOM_RIGHT);
        pop.setDetachable(false);
        pop.setAutoHide(true);
        pop.setHideOnEscape(true);
        pop.show(takeButton);
    }
    public void setImages(String style) {
        lumberImage.setImage(inGameImageRepository.getResource(LUMBER_RESOURCE, style));
        oreImage.setImage(inGameImageRepository.getResource(ORE_RESOURCE, style));
        woolImage.setImage(inGameImageRepository.getResource(WOOL_RESOURCE, style));
        grainImage.setImage(inGameImageRepository.getResource(GRAIN_RESOURCE, style));
        brickImage.setImage(inGameImageRepository.getResource(BRICK_RESOURCE, style));
    }

    @OnDestroy
    public void destroy() {
        disposables.dispose();
    }
}


