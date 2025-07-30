package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.component.renderer.BuildingRenderer;
import de.uniks.stp25.component.renderer.HarborRenderer;
import de.uniks.stp25.component.renderer.TileRenderer;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Layout;
import de.uniks.stp25.hex.Point;
import de.uniks.stp25.hex.record.BoundingBox;
import de.uniks.stp25.hex.record.Dimension;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.hex.record.LayoutParameters;
import de.uniks.stp25.model.GameBoardModel;
import de.uniks.stp25.service.GameBoardService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.util.ComponentState;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.TileConfig;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.controller.SubComponent;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.*;

@Component(view = "GameBoard.fxml")
public class GameBoardComponent extends Pane {

    private final Map<String, Image> imageCache = new HashMap<>();
    public String gameId;
    @FXML
    public Pane gameBoardRoot;
    @Inject
    App app;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    PioneersApi pioneersApi;
    @Inject
    Subscriber subscriber;
    @Inject
    GameBoardService gameBoardService;
    @Inject
    InGameImageRepository inGameImageRepository;
    @SubComponent
    @Inject
    BuildingComponent buildingComponent;
    @SubComponent
    @Inject
    RobberComponent robberComponent;
    @Inject
    TileRenderer tileRenderer;
    @Inject
    HarborRenderer harborRenderer;
    @Inject
    BuildingRenderer buildingRenderer;
    @Inject
    Location location;
    private ComponentState state = ComponentState.UNINITIALIZED;
    private String currentStyle = InGameImageRepository.TWO_D_STYLE;
    private Layout hexLayout;
    public HexSidePair lastClickedLocation = null;

    @Inject
    public GameBoardComponent() {
        setupSizeListeners();
    }

    public interface HexClickListener {
        void onHexClicked(HexSidePair location);
    }

    public HexClickListener hexClickListener;

    public void setHexClickListener(HexClickListener listener) {
        this.hexClickListener = listener;
    }

    private void setupSizeListeners() {
        InvalidationListener sizeListener = obs -> {
            if (getWidth() > 0 && getHeight() > 0 && state == ComponentState.READY) {
                redrawBoard();
            }
        };
        widthProperty().addListener(sizeListener);
        heightProperty().addListener(sizeListener);
    }

    public void init() {
        if (state != ComponentState.UNINITIALIZED) return;
        if (gameId == null || gameId.isEmpty()) {
            state = ComponentState.ERROR;
            System.err.println("GameBoardComponent: GameId is not set. Cannot initialize.");
            return;
        }
        state = ComponentState.LOADING;
        gameBoardService.setGameId(gameId);
        subscriber.subscribe(
                gameBoardService.loadAllGameBoardData(),
                success -> {
                    if (success) {
                        Platform.runLater(() -> {
                            state = ComponentState.READY;
                            redrawBoard();
                        });
                        subscriber.subscribe(
                                gameBoardService.getBoardUpdateObservable(),
                                update -> Platform.runLater(this::redrawBoard)
                        );
                    } else {
                        state = ComponentState.ERROR;
                        System.err.println("GameBoardComponent: loadAllGameBoardData reported failure (map was null).");
                    }
                },
                error -> {
                    state = ComponentState.ERROR;
                    System.err.println("GameBoardComponent: Error loading game board data.");
                    error.printStackTrace();
                }
        );
    }

    @OnRender
    public void render() {
        if (state == ComponentState.UNINITIALIZED && gameId != null && !gameId.isEmpty()) {
            init();
        }
    }

    private void redrawBoard() {
        if (state != ComponentState.READY) return;
        GameBoardModel model = gameBoardService.getGameBoardModel();
        if (model == null || model.getTilesByHexCoords().isEmpty()) {
            System.err.println("GameBoardComponent: Cannot redraw board, model is null or empty.");
            return;
        }
        drawGameBoard(model);
    }

    public void drawGameBoard(GameBoardModel model) {
        this.getChildren().clear();
        Dimension paneSize = getPaneSize();
        BoundingBox boardBounds = calculateBoardBounds(model);
        LayoutParameters layoutParams = calculateLayoutParameters(boardBounds, paneSize);
        double logicalHexRadius = TileConfig.BASE_HEX_RADIUS_PX * layoutParams.scale();
        hexLayout = new Layout(Layout.pointy, new Point(logicalHexRadius, logicalHexRadius), new Point(layoutParams.offsetX(), layoutParams.offsetY()));

        // Render tiles
        tileRenderer.setGameBoard(this, this, inGameImageRepository, hexLayout, imageCache, currentStyle);
        tileRenderer.render(model.getTilesByHexCoords(), layoutParams.scale());

        // Render buildings
        buildingRenderer.setGameBoard(this, this, inGameImageRepository, hexLayout, imageCache, currentStyle, location, buildingComponent, tokenStorage);
        buildingRenderer.render(model, layoutParams.scale());

        // Render robber
        renderRobber(model.getRobberPosition(), layoutParams.scale());

        // Render harbors
        harborRenderer.setGameBoard(this,inGameImageRepository, hexLayout, imageCache);
        harborRenderer.render(model.getHarborsByHexCoords(), layoutParams.scale());
    }

    private void renderRobber(Hex position, double scale) {
        if (position == null) return;
        Point center = hexLayout.hexToPixel(position);
        try {
            ImageView imageView = new ImageView(getCachedMiscImage(InGameImageRepository.ROBBER));
            double robberSize = TileConfig.BASE_HEX_RADIUS_PX * 1.3 * scale;
            imageView.setFitHeight(robberSize);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setLayoutX(center.getX() - imageView.getLayoutBounds().getWidth() / 2);
            imageView.setLayoutY(center.getY() - robberSize * 0.7);
            this.getChildren().add(imageView);
        } catch (Exception e) {
            System.err.println("Error rendering robber: " + e.getMessage());
        }
    }

    private BoundingBox calculateBoardBounds(GameBoardModel model) {
        Layout tempLayout = new Layout(Layout.pointy, new Point(TileConfig.BASE_HEX_RADIUS_PX, TileConfig.BASE_HEX_RADIUS_PX), new Point(0, 0));
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;
        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            for (Point p : tempLayout.polygonCorners(hex)) {
                minX = Math.min(minX, p.getX());
                minY = Math.min(minY, p.getY());
                maxX = Math.max(maxX, p.getX());
                maxY = Math.max(maxY, p.getY());
            }
        }
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    private LayoutParameters calculateLayoutParameters(BoundingBox bounds, Dimension paneSize) {
        double scaleX = paneSize.width() / bounds.width();
        double scaleY = paneSize.height() / bounds.height();
        double scale = Math.min(scaleX, scaleY) * TileConfig.BOARD_PADDING_FACTOR;
        double offsetX = (paneSize.width() - (bounds.width() * scale)) / 2.0 - (bounds.minX() * scale);
        double offsetY = (paneSize.height() - (bounds.height() * scale)) / 2.0 - (bounds.minY() * scale);
        return new LayoutParameters(scale, offsetX, offsetY);
    }

    private Image getCachedMiscImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle + "_misc", k -> inGameImageRepository.getMiscImage(type, currentStyle));
    }

    private Dimension getPaneSize() {
        return new Dimension(this.getWidth() > 0 ? this.getWidth() : 800, this.getHeight() > 0 ? this.getHeight() : 600);
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
        getChildren().clear();
        state = ComponentState.UNINITIALIZED;
    }

    public void updateBoardVisualStyle(String style) {
        this.currentStyle = style;
        imageCache.clear();
        if (state == ComponentState.READY) {
            redrawBoard();
        }
    }

    public void redrawBoardBackground(String style) {
        BackgroundImage backgroundImage = new BackgroundImage(
                inGameImageRepository.getBoard(style),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(1.0, 1.0, true, true, false, false)
        );
        gameBoardRoot.setBackground(new Background(backgroundImage));
    }
}
