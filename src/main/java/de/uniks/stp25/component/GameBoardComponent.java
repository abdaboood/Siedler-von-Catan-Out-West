package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Layout;
import de.uniks.stp25.hex.Point;
import de.uniks.stp25.model.GameBoardModel;
import de.uniks.stp25.service.GameBoardService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.ComponentState;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.application.Platform;
import javafx.beans.InvalidationListener;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.*;

@Component(view = "GameBoard.fxml")
public class GameBoardComponent extends Pane {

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

    private final Map<String, Image> imageCache = new HashMap<>();
    private ComponentState state = ComponentState.UNINITIALIZED;
    public String gameId;
    private String currentStyle = InGameImageRepository.TWO_D_STYLE;
    private Layout hexLayout;

    @Inject
    public GameBoardComponent() {
        setupSizeListeners();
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
// In GameBoardComponent.java - Ersetze serverSideToDirection()

    private int serverSideToDirection(double serverSide) {
        switch ((int) serverSide) {
            case 3:  // 3 Uhr
                return 0; // EAST ✅
            case 7:  // 7 Uhr
                return 2; // SOUTHWEST ✅ (KORRIGIERT: war 3)
            case 11: // 11 Uhr
                return 4; // NORTHWEST ✅
            default:
                System.err.println("⚠️ UNBEKANNTE SERVER-SEITE: " + serverSide);
                return 0;
        }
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
        gameBoardService.enableDummyMode();

        // KORREKTUR: Rufe loadAllGameBoardData auf, um die Daten inkl. Logging zu laden
        subscriber.subscribe(
                gameBoardService.loadAllGameBoardData(),
                success -> {
                    if (success) {
                        Platform.runLater(() -> {
                            state = ComponentState.READY;
                            redrawBoard();
                        });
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
        double logicalHexRadius = TileConfig.BASE_HEX_RADIUS_PX * layoutParams.scale;
        hexLayout = new Layout(Layout.pointy, new Point(logicalHexRadius, logicalHexRadius), new Point(layoutParams.offsetX, layoutParams.offsetY));

        renderTiles(model, layoutParams.scale);
        renderBuildings(model, layoutParams.scale);
        renderRobber(model.getRobberPosition(), layoutParams.scale);
    }

    private void renderTiles(GameBoardModel model, double scale) {
        for (Map.Entry<Hex, TileDto> entry : model.getTilesByHexCoords().entrySet()) {
            renderTileImage(entry.getKey(), entry.getValue(), scale);
        }
    }

    private void renderTileImage(Hex hex, TileDto tile, double scale) {
        Point center = hexLayout.hexToPixel(hex);
        try {
            ImageView imageView = new ImageView(getCachedTileImage(tile.type()));
            double visualTileHeight = (TileConfig.BASE_HEX_RADIUS_PX * 2) * scale * TileConfig.VISUAL_TILE_SCALE_FACTOR;
            imageView.setFitHeight(visualTileHeight);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setLayoutX(center.getX() - imageView.getLayoutBounds().getWidth() / 2);
            imageView.setLayoutY(center.getY() - visualTileHeight / 2);
            this.getChildren().add(imageView);
            if (shouldRenderToken(tile)) {
                renderNumberToken(tile, center, scale);
            }
        } catch (Exception e) {
            renderFallbackTile(center, scale);
        }
    }

    private void renderBuildings(GameBoardModel model, double scale) {
        for (Map.Entry<Set<Hex>, BuildingDto> entry : model.getSettlementsByVertexId().entrySet()) {
            renderBuildingImage(entry.getValue(), calculateVertexCenter(entry.getKey()), scale);
        }

        for (Map.Entry<Set<Hex>, BuildingDto> entry : model.getRoadsByEdgeId().entrySet()) {
            renderRoadImage(entry.getValue(), entry.getKey(), scale);
        }
    }

    private void renderRoadImage(BuildingDto road, Set<Hex> edgeId, double scale) {
        Point center = calculateEdgeCenter(edgeId);

        int internalDirection = serverSideToDirection(road.side());
        double rotationAngle = calculateRoadRotation(internalDirection);

        double roadLength = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_LENGTH_FACTOR * scale;
        double roadWidth = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_WIDTH_FACTOR * scale;

        javafx.scene.shape.Rectangle roadRect = new javafx.scene.shape.Rectangle(roadLength, roadWidth);
        roadRect.setStroke(javafx.scene.paint.Color.BLACK);

        String expectedColorName = "";
        if (rotationAngle == 90.0) {
            roadRect.setFill(javafx.scene.paint.Color.LIMEGREEN);
            expectedColorName = "GRÜN";
        } else if (rotationAngle == 30.0) {
            roadRect.setFill(javafx.scene.paint.Color.DEEPSKYBLUE);
            expectedColorName = "BLAU";
        } else if (rotationAngle == 150.0) {
            roadRect.setFill(javafx.scene.paint.Color.ORANGERED);
            expectedColorName = "ORANGE";
        } else {
            roadRect.setFill(javafx.scene.paint.Color.MAGENTA);
            expectedColorName = "MAGENTA(ERROR)";
        }

        roadRect.setLayoutX(center.getX() - roadLength / 2);
        roadRect.setLayoutY(center.getY() - roadWidth / 2);

        javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
        rotate.setAngle(rotationAngle);
        rotate.setPivotX(roadLength / 2);
        rotate.setPivotY(roadWidth / 2);
        roadRect.getTransforms().add(rotate);

        this.getChildren().add(roadRect);
    }

    private double calculateRoadRotation(double direction) {
        switch ((int) direction) {
            case 0:
            case 3:
                return 90.0;
            case 1:
            case 4:
                return 150.0;
            case 2:
            case 5:
                return 30.0;
            default:
                return 0.0;
        }
    }


    private void renderFallbackRoad(Set<Hex> edgeId, double scale) {
        Point center = calculateEdgeCenter(edgeId);

        if (edgeId.size() == 2) {
            List<Hex> hexList = new ArrayList<>(edgeId);
            Point p1 = hexLayout.hexToPixel(hexList.get(0));
            Point p2 = hexLayout.hexToPixel(hexList.get(1));

            Line roadLine = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            roadLine.setStroke(Color.SADDLEBROWN);
            roadLine.setStrokeWidth(8 * scale);
            roadLine.setStrokeLineCap(StrokeLineCap.ROUND);

            this.getChildren().add(roadLine);

            Text debugText = new Text(center.getX(), center.getY(), "R");
            debugText.setFill(Color.WHITE);
            debugText.setFont(Font.font("Arial", FontWeight.BOLD, 10 * scale));
            this.getChildren().add(debugText);
        } else {
            Circle c = new Circle(center.getX(), center.getY(), 10 * scale);
            c.setFill(Color.SADDLEBROWN);
            this.getChildren().add(c);
        }
    }

    private void renderBuildingImage(BuildingDto building, Point center, double scale) {
        try {
            ImageView imageView = new ImageView(getCachedBuildingImage(building.type()));
            double buildingSize = TileConfig.BASE_HEX_RADIUS_PX * 0.9 * scale;
            imageView.setFitHeight(buildingSize);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.setLayoutX(center.getX() - buildingSize / 2);
            imageView.setLayoutY(center.getY() - buildingSize / 2);
            this.getChildren().add(imageView);
        } catch (Exception e) {
            renderFallbackBuilding(center, scale);
        }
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

    private void renderNumberToken(TileDto tile, Point center, double scale) {
        Text tokenText = new Text(String.valueOf(tile.numberToken()));
        tokenText.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, TileConfig.TOKEN_FONT_SIZE_BASE * scale));
        tokenText.setFill(Color.BLACK);
        StackPane tokenWrapper = new StackPane(tokenText);
        double tokenSize = (TileConfig.BASE_HEX_RADIUS_PX * 2 * scale) * TileConfig.TOKEN_SIZE_FACTOR;
        tokenWrapper.setPrefSize(tokenSize, tokenSize);
        tokenWrapper.setMaxSize(tokenSize, tokenSize);
        tokenWrapper.setLayoutX(center.getX() - tokenSize / 2);
        tokenWrapper.setLayoutY(center.getY() - tokenSize / 2);
        String tokenStyle = String.format("-fx-background-color: %s; -fx-background-radius: 50; -fx-border-color: black; -fx-border-width: %.1f; -fx-border-radius: 50;",
                TileConfig.TOKEN_BACKGROUND_COLOR, TileConfig.TOKEN_BORDER_WIDTH * scale);
        tokenWrapper.setStyle(tokenStyle);
        tokenWrapper.setEffect(new DropShadow(8 * scale, 1, 1, Color.BLACK.deriveColor(0, 1, 1, 0.5)));
        this.getChildren().add(tokenWrapper);
    }

    private Point calculateVertexCenter(Set<Hex> vertexHexes) {
        if (vertexHexes == null || vertexHexes.size() != 3) return new Point(0, 0);
        double totalX = 0, totalY = 0;
        for (Hex hex : vertexHexes) {
            Point p = hexLayout.hexToPixel(hex);
            totalX += p.getX();
            totalY += p.getY();
        }
        return new Point(totalX / 3.0, totalY / 3.0);
    }
    public void testDummyBuildings() {
        System.out.println("\n🧪 TESTE DUMMY-GEBÄUDE");
        System.out.println("======================");

        if (gameBoardService != null) {
            // Aktiviere Dummy-Modus
            gameBoardService.enableDummyMode();

            // Warte kurz und prüfe Ergebnis
            Platform.runLater(() -> {
                GameBoardModel model = gameBoardService.getGameBoardModel();
                if (model != null) {
                    System.out.println("\n📊 TEST-ERGEBNIS:");
                    System.out.println("  Settlements: " + model.getSettlementsByVertexId().size());
                    System.out.println("  Roads: " + model.getRoadsByEdgeId().size());

                    if (model.getSettlementsByVertexId().size() > 0 || model.getRoadsByEdgeId().size() > 0) {
                        System.out.println("✅ ERFOLG: Dummy-Gebäude wurden erstellt!");

                        // Trigger re-render
                        redrawBoard();
                    } else {
                        System.out.println("❌ FEHLER: Keine Dummy-Gebäude erstellt");
                    }
                }
            });
        } else {
            System.err.println("❌ GameBoardService ist null!");
        }
    }

    private Point calculateEdgeCenter(Set<Hex> edgeHexes) {
        if (edgeHexes == null || edgeHexes.size() != 2) return new Point(0, 0);
        double totalX = 0, totalY = 0;
        for (Hex hex : edgeHexes) {
            Point p = hexLayout.hexToPixel(hex);
            totalX += p.getX();
            totalY += p.getY();
        }
        return new Point(totalX / 2.0, totalY / 2.0);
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
        double scaleX = paneSize.width / bounds.width;
        double scaleY = paneSize.height / bounds.height;
        double scale = Math.min(scaleX, scaleY) * TileConfig.BOARD_PADDING_FACTOR;
        double offsetX = (paneSize.width - (bounds.width * scale)) / 2.0 - (bounds.minX * scale);
        double offsetY = (paneSize.height - (bounds.height * scale)) / 2.0 - (bounds.minY * scale);
        return new LayoutParameters(scale, offsetX, offsetY);
    }

    private Image getCachedTileImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle, k -> inGameImageRepository.getTile(type, currentStyle));
    }

    private Image getCachedBuildingImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle + "_building", k -> inGameImageRepository.getBuilding(type, currentStyle));
    }

    private Image getCachedMiscImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle + "_misc", k -> inGameImageRepository.getMiscImage(type, currentStyle));
    }

    private boolean shouldRenderToken(TileDto tile) {
        return tile.numberToken() != 0 && !"desert".equalsIgnoreCase(tile.type());
    }

    private void renderFallbackTile(Point center, double scale) {
        Circle c = new Circle(center.getX(), center.getY(), (TileConfig.BASE_HEX_RADIUS_PX) * scale);
        c.setStroke(Color.RED);
        this.getChildren().add(c);
    }

    private void renderFallbackBuilding(Point center, double scale) {
        Circle c = new Circle(center.getX(), center.getY(), 15 * scale);
        c.setStroke(Color.BLUE);
        this.getChildren().add(c);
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

    }

    private static final class TileConfig {
        public static final double ROAD_LENGTH_FACTOR = 1.0;
        public static final double ROAD_WIDTH_FACTOR = 0.3;
        static final double BASE_HEX_RADIUS_PX = 40.0;
        static final double BOARD_PADDING_FACTOR = 1.0;
        static final double VISUAL_TILE_SCALE_FACTOR = 1.45;
        static final double TOKEN_SIZE_FACTOR = 0.4;
        static final double TOKEN_FONT_SIZE_BASE = 24.0;
        static final String TOKEN_BACKGROUND_COLOR = "#F5DEB3";
        static final double TOKEN_BORDER_WIDTH = 2.0;
    }

    private record Dimension(double width, double height) {
    }

    private record BoundingBox(double minX, double minY, double width, double height) {
    }

    private record LayoutParameters(double scale, double offsetX, double offsetY) {
    }
}
