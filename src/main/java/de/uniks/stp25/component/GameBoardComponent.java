package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.HarborDto;
import de.uniks.stp25.api.dto.TileDto;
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
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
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

    @Inject
    RobberComponent robberComponent;

    @Inject
    Location location;

    private ComponentState state = ComponentState.UNINITIALIZED;
    private String currentStyle = InGameImageRepository.TWO_D_STYLE;
    private Layout hexLayout;
    private Hex lastClickedHex = null;
    private int lastClickedSide = -1;
    private HexSidePair lastClickedLocation = null;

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

        renderTiles(model, layoutParams.scale());
        renderBuildings(model, layoutParams.scale());
        renderRobber(model.getRobberPosition(), layoutParams.scale());
        renderHarbors(model, layoutParams.scale());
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
        createTileHoverHexagon(hex, tile, center, scale);
    }

    private void renderBuildings(GameBoardModel model, double scale) {
        renderRoads(model, scale);
        renderSettlements(model, scale);
        renderHoverAreas(model, scale);
    }


    /// HOVER HOVER HOVER ///
    private void renderSingleVertexHoverWithSide(Point position, double scale, Hex baseHex, int side, Set<Hex> vertexId) {
        // Hover-Circle erstellen (gleiche Logik wie vorher)
        Circle hoverCircle = new Circle();
        hoverCircle.setCenterX(position.getX());
        hoverCircle.setCenterY(position.getY());
        hoverCircle.setRadius(TileConfig.BASE_HEX_RADIUS_PX * 0.3 * scale);

        // Transparent styling
        hoverCircle.setFill(Color.TRANSPARENT);
        hoverCircle.setStroke(Color.TRANSPARENT);
        hoverCircle.setStrokeWidth(0);
        hoverCircle.setVisible(true);

        // 🔥 SAUBERE DEBUG-NACHRICHTEN mit Side-Info
        hoverCircle.setOnMouseEntered(e -> {
//            System.out.println("🏠 MOUSE ENTERED Vertex: " + baseHex + " Side:" + side);
            hoverCircle.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.6));
            hoverCircle.setStroke(Color.BLUE);
            hoverCircle.setStrokeWidth(2);
        });

        hoverCircle.setOnMouseExited(e -> {
            hoverCircle.setFill(Color.TRANSPARENT);
            hoverCircle.setStroke(Color.TRANSPARENT);
            hoverCircle.setStrokeWidth(0);
        });

        hoverCircle.setOnMouseClicked(e -> {
            lastClickedLocation = new HexSidePair(baseHex, side);
            buildingComponent.setup(lastClickedLocation);
            location.setLastClickedLocation(lastClickedLocation);
            if (tokenStorage.getErrorMessage() != null && !tokenStorage.getErrorMessage().getText().isEmpty()) {
                PopOver pop = new PopOver(tokenStorage.getErrorMessage());
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                Platform.runLater(() -> pop.show(hoverCircle));
            }
//            System.out.println("🛣️ CLICKED Edge: " + baseHex + " Side:" + side);
        });

        this.getChildren().add(hoverCircle);
    }

    private void renderSingleEdgeHoverWithSide(Point position, double rotation, double scale, Hex baseHex, int side, Set<Hex> edgeId) {
        // Hover-Rectangle erstellen (gleiche Logik wie vorher)
        javafx.scene.shape.Rectangle hoverRect = new javafx.scene.shape.Rectangle();
        double roadLength = TileConfig.BASE_HEX_RADIUS_PX * 0.6 * scale;
        double roadWidth = TileConfig.BASE_HEX_RADIUS_PX * 0.2 * scale;

        hoverRect.setWidth(roadLength);
        hoverRect.setHeight(roadWidth);
        hoverRect.setLayoutX(position.getX() - roadLength / 2);
        hoverRect.setLayoutY(position.getY() - roadWidth / 2);
        hoverRect.setFill(Color.TRANSPARENT);
        hoverRect.setStroke(Color.TRANSPARENT);
        hoverRect.setStrokeWidth(0);

        // Rotation anwenden
        if (rotation != 0.0) {
            javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
            rotate.setAngle(rotation);
            rotate.setPivotX(roadLength / 2);
            rotate.setPivotY(roadWidth / 2);
            hoverRect.getTransforms().add(rotate);
        }

        // 🔥 SAUBERE DEBUG-NACHRICHTEN mit Side-Info
        hoverRect.setOnMouseEntered(e -> {
//            System.out.println("🛣️ MOUSE ENTERED Edge: " + baseHex + " Side:" + side);
            hoverRect.setFill(Color.LIGHTGREEN.deriveColor(0, 1, 1, 0.6));
            hoverRect.setStroke(Color.GREEN);
            hoverRect.setStrokeWidth(2);
        });

        hoverRect.setOnMouseExited(e -> {
            hoverRect.setFill(Color.TRANSPARENT);
            hoverRect.setStroke(Color.TRANSPARENT);
            hoverRect.setStrokeWidth(0);
        });

        hoverRect.setOnMouseClicked(e -> {
            lastClickedLocation = new HexSidePair(baseHex, side);
            buildingComponent.setup(lastClickedLocation);
            location.setLastClickedLocation(lastClickedLocation);
            if (tokenStorage.getErrorMessage() != null && !tokenStorage.getErrorMessage().getText().isEmpty()) {
                PopOver pop = new PopOver(tokenStorage.getErrorMessage());
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                Platform.runLater(() -> pop.show(hoverRect));
                tokenStorage.setErrorMessage(null);
            }
//            System.out.println("🛣️ CLICKED Edge: " + baseHex + " Side:" + side);
        });

        this.getChildren().add(hoverRect);
    }

    private void renderHoverAreas(GameBoardModel model, double scale) {
        renderVertexHovers(model, scale);
        renderEdgeHovers(model, scale);
    }

    private void renderEdgeHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allEdges = new HashSet<>(); // Duplikat-Kontrolle

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (gameBoardService.isEdgeTile(hex)) {
                // RAND-TILE: Alle 6 Edges berechnen (mit Ghost-Nachbarn)
                for (int edgeIndex = 0; edgeIndex < 6; edgeIndex++) {
                    Set<Hex> edgeId = gameBoardService.calculateEdgeWithGhosts(hex, edgeIndex);
                    allEdges.add(edgeId);
                }
            } else {
                // INNEN-TILE: Nur Server-akzeptierte Edges (Sides 3, 7, 11)
                for (int side : new int[]{3, 7, 11}) {
                    Set<Hex> edgeId = gameBoardService.calculateEdgeWithGhosts(hex, gameBoardService.sideToDirection(side));
                    allEdges.add(edgeId);
                }
            }
        }

        // Render alle einzigartigen Edges mit Server-Hex-Mapping
//        int edgeCount = 0;
        for (Set<Hex> edgeId : allEdges) {
            HexSidePair serverHexSide = gameBoardService.findServerHexForEdge(edgeId);
            if (serverHexSide != null) { // Sollte immer true sein
//                edgeCount++;
                Point position = calculateEdgeCenter(edgeId);
                double rotation = calculateEdgeRotationFromEdgeId(edgeId);
                renderSingleEdgeHoverWithSide(position, rotation, scale, serverHexSide.hex(), serverHexSide.side(), edgeId);
            }
        }

//        System.out.println("✅ " + edgeCount + " Edge-Hovers gerendert");
    }

    public HexSidePair getLastClickedLocation() {
        return lastClickedLocation;
    }

    /// HOVER HOVER HOVER ///


    private double calculateEdgeRotationFromEdgeId(Set<Hex> edgeId) {
        if (edgeId.size() != 2) return 0.0;

        List<Hex> hexList = new ArrayList<>(edgeId);
        Hex hex1 = hexList.get(0);
        Hex hex2 = hexList.get(1);

        // Berechne Richtung zwischen den beiden Hexes
        Point p1 = hexLayout.hexToPixel(hex1);
        Point p2 = hexLayout.hexToPixel(hex2);

        double deltaX = p2.getX() - p1.getX();
        double deltaY = p2.getY() - p1.getY();

        // Berechne Winkel und konvertiere zu Grad
        double angleRadians = Math.atan2(deltaY, deltaX);
        double angleDegrees = Math.toDegrees(angleRadians);

        // Normalisiere auf 0-360 Grad und runde
        if (angleDegrees < 0) angleDegrees += 360;

        // Vereinfache auf Standard-Hex-Winkel (0°, 60°, 120°)
        if (angleDegrees >= 345 || angleDegrees < 15) return 90.0;      // ~0° → vertikal
        else if (angleDegrees >= 15 && angleDegrees < 75) return 150.0;  // ~60° → schräg
        else if (angleDegrees >= 75 && angleDegrees < 105) return 90.0;  // ~90° → vertikal
        else if (angleDegrees >= 105 && angleDegrees < 165) return 30.0; // ~120° → schräg
        else if (angleDegrees >= 165 && angleDegrees < 195) return 90.0; // ~180° → vertikal
        else if (angleDegrees >= 195 && angleDegrees < 255) return 150.0;// ~240° → schräg
        else if (angleDegrees >= 255 && angleDegrees < 285) return 90.0; // ~270° → vertikal
        else return 30.0; // ~300° → schräg
    }

    public Hex getLastClickedHex() {
        return lastClickedHex;
    }

    public int getLastClickedSide() {
        return lastClickedSide;
    }


    private void renderVertexHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allVertices = new HashSet<>(); // Duplikat-Kontrolle

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (gameBoardService.isEdgeTile(hex)) {
                // RAND-TILE: Alle 6 Vertices berechnen (mit Ghost-Nachbarn)
                for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
                    Set<Hex> vertexId = gameBoardService.calculateVertexWithGhosts(hex, vertexIndex);
                    allVertices.add(vertexId);
                }
            } else {
                // INNEN-TILE: Nur Server-akzeptierte Vertices (Sides 0, 6)
                for (int side : new int[]{0, 6}) {
                    Set<Hex> vertexId = gameBoardService.getVertexIdFromBaseHexAndSide(hex, side);
                    allVertices.add(vertexId);
                }
            }
        }

        // Render alle einzigartigen Vertices mit Server-Hex-Mapping
//        int vertexCount = 0;
        for (Set<Hex> vertexId : allVertices) {
            HexSidePair serverHexSide = gameBoardService.findServerHexForVertex(vertexId);
            if (serverHexSide != null) { // Sollte immer true sein
//                vertexCount++;
                Point position = calculateVertexCenter(vertexId);
                renderSingleVertexHoverWithSide(position, scale, serverHexSide.hex(), serverHexSide.side(), vertexId);
            }
        }

//        System.out.println("✅ " + vertexCount + " Vertex-Hovers gerendert");
    }

    private void renderRoads(GameBoardModel model, double scale) {
        for (Map.Entry<Set<Hex>, BuildingDto> entry : model.getRoadsByEdgeId().entrySet()) {
            renderRoadImage(entry.getValue(), entry.getKey(), scale);
        }
    }

    private void renderSettlements(GameBoardModel model, double scale) {
        for (Map.Entry<Set<Hex>, BuildingDto> entry : model.getSettlementsByVertexId().entrySet()) {
            renderBuildingImage(entry.getValue(), calculateVertexCenter(entry.getKey()), scale);
        }
    }

    private void renderRoadImage(BuildingDto road, Set<Hex> edgeId, double scale) {
        Point center = calculateEdgeCenter(edgeId);

        try {
            // Lade Road-Image aus dem Repository
            ImageView roadImageView = new ImageView(getCachedBuildingImage(InGameImageRepository.ROAD_BUILDING));

            // Berechne Straßen-Größe
            double roadLength = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_LENGTH_FACTOR * scale;
            double roadWidth = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_WIDTH_FACTOR * scale;

            // Setze Image-Eigenschaften
            roadImageView.setFitWidth(roadLength);
            roadImageView.setFitHeight(roadWidth);
            roadImageView.setPreserveRatio(false); // Erlaubt Dehnung für korrekte Proportionen
            roadImageView.setSmooth(true);

            // Positioniere das Road-Image zentriert
            roadImageView.setLayoutX(center.getX() - roadLength / 2);
            roadImageView.setLayoutY(center.getY() - roadWidth / 2);

            // Berechne und setze Rotation basierend auf der Straßenrichtung
            int internalDirection = gameBoardService.serverSideToDirection(road.side());
            double rotationAngle = calculateRoadRotation(internalDirection);

            if (rotationAngle != 0.0) {
                javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
                rotate.setAngle(rotationAngle);
                rotate.setPivotX(roadLength / 2);
                rotate.setPivotY(roadWidth / 2);
                roadImageView.getTransforms().add(rotate);
            }

            // Optional: Leichter Schatten für bessere Sichtbarkeit
            roadImageView.setEffect(new DropShadow(3 * scale, 0.5, 0.5, Color.BLACK.deriveColor(0, 1, 1, 0.2)));
            roadImageView.setStyle("-fx-background-color: red");

            //set Road Color
            subscriber.subscribe(pioneersApi.getPlayer(this.gameId, road.owner()),
                    response -> {
                        if (response.isSuccessful()) {
                            String item = Objects.requireNonNull(response.body()).color();
                            Color color = Color.web(item);

                            InnerShadow innerShadow = new InnerShadow();
                            innerShadow.setChoke(0.3);
                            innerShadow.setColor(color);
                            roadImageView.setEffect(innerShadow);
                        }
                    }, Throwable::printStackTrace);


            // Füge Road-Image zum Board hinzu
            this.getChildren().add(roadImageView);


        } catch (Exception e) {
            // Fallback auf die alte Rectangle-Darstellung bei Problemen
            System.err.println("⚠️ Fehler beim Laden des Road-Images: " + e.getMessage());
            renderFallbackRoad(edgeId, scale);
        }
    }

    private void renderFallbackRoad(Set<Hex> edgeId, double scale) {
        Point center = calculateEdgeCenter(edgeId);

        if (edgeId.size() == 2) {
            // Verwende eine einfache Linie zwischen den Hex-Zentren
            List<Hex> hexList = new ArrayList<>(edgeId);
            Point p1 = hexLayout.hexToPixel(hexList.get(0));
            Point p2 = hexLayout.hexToPixel(hexList.get(1));

            Line roadLine = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            roadLine.setStroke(Color.SADDLEBROWN);
            roadLine.setStrokeWidth(8 * scale);
            roadLine.setStrokeLineCap(StrokeLineCap.ROUND);

            // Optionaler Schatten für bessere Sichtbarkeit
            roadLine.setEffect(new DropShadow(2 * scale, 0.5, 0.5, Color.BLACK.deriveColor(0, 1, 1, 0.3)));

            this.getChildren().add(roadLine);

            // Debug-Text (optional)
            Text debugText = new Text(center.getX(), center.getY(), "R");
            debugText.setFill(Color.WHITE);
            debugText.setFont(Font.font("Arial", FontWeight.BOLD, 10 * scale));
            this.getChildren().add(debugText);
        } else {
            // Fallback für ungültige Edge-IDs
            Circle c = new Circle(center.getX(), center.getY(), 10 * scale);
            c.setFill(Color.SADDLEBROWN);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(2);
            this.getChildren().add(c);
        }
    }

    private double calculateRoadRotation(double direction) {
        return switch ((int) direction) {
            case 0, 3 -> 90.0;
            case 1, 4 -> 150.0;
            case 2, 5 -> 30.0;
            default -> 0.0;
        };
    }

    private void renderBuildingImage(BuildingDto building, Point center, double scale) {
        try {
            ImageView imageView = new ImageView(getCachedBuildingImage(building.type()));


            // 🔥 DIREKTE STYLE-ABHÄNGIGE BERECHNUNG
            double buildingSize = TileConfig.BASE_HEX_RADIUS_PX * scale *
                    (InGameImageRepository.TWO_D_STYLE.equals(currentStyle) ? 0.6 : 0.9);

            imageView.setFitHeight(buildingSize);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            Point offset = calculateBuildingOffset(building.type(), currentStyle, scale);
            imageView.setLayoutX(center.getX() - buildingSize / 2 + offset.getX());
            imageView.setLayoutY(center.getY() - buildingSize / 2 + offset.getY());

            //set BuildingColor
            subscriber.subscribe(pioneersApi.getPlayer(this.gameId, building.owner()),
                    response -> {
                        if (response.isSuccessful()) {
                            String item = Objects.requireNonNull(response.body()).color();
                            Color color = Color.web(item);

                            InnerShadow innerShadow = new InnerShadow();
                            innerShadow.setChoke(0.6);
                            innerShadow.setColor(color);

                            imageView.setEffect(innerShadow);
                        }
                    }, Throwable::printStackTrace);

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

    private void createTileHoverHexagon(Hex hex, TileDto tile, Point center, double scale) {
        // 🔷 Original Hexagon-Punkte holen
        List<Point> originalCorners = hexLayout.polygonCorners(hex);

        // 🔥 VERKLEINERTES HEXAGON erstellen (z.B. 70% der Original-Größe)
        double scaleFactor = 0.7;  // 🎯 Anpassbar: 0.6-0.8 je nach gewünschter Größe

        javafx.scene.shape.Polygon hoverHexagon = new javafx.scene.shape.Polygon();

        // 🔷 Verkleinerte Punkte berechnen (Richtung Center skalieren)
        for (Point originalCorner : originalCorners) {
            // Vektor vom Center zum Original-Eckpunkt
            double deltaX = originalCorner.getX() - center.getX();
            double deltaY = originalCorner.getY() - center.getY();

            // Verkleinerten Punkt berechnen
            double newX = center.getX() + (deltaX * scaleFactor);
            double newY = center.getY() + (deltaY * scaleFactor);

            hoverHexagon.getPoints().addAll(newX, newY);
        }

        // 🎨 STYLING: Transparent by default
        hoverHexagon.setFill(Color.TRANSPARENT);
        hoverHexagon.setStroke(Color.TRANSPARENT);
        hoverHexagon.setStrokeWidth(0);

        // 🖱️ MOUSE-EVENTS
        hoverHexagon.setOnMouseEntered(e -> {
            hoverHexagon.toFront();  // Layer-Fix
//            System.out.println("🔷 MOUSE ENTERED Tile: " + tile.type() + " Token:" + tile.numberToken() + " at " + hex);
            // 💜 LILA SATT UND HELL
            hoverHexagon.setFill(Color.PURPLE.deriveColor(0, 0.7, 1.2, 0.3));
            hoverHexagon.setStroke(Color.PURPLE.deriveColor(0, 1.0, 0.8, 0.9));
            hoverHexagon.setStrokeWidth(3 * scale);
        });

        hoverHexagon.setOnMouseExited(e -> {
            hoverHexagon.setFill(Color.TRANSPARENT);
            hoverHexagon.setStroke(Color.TRANSPARENT);
            hoverHexagon.setStrokeWidth(0);
        });

        hoverHexagon.setOnMouseClicked(e -> {
            lastClickedLocation = new HexSidePair(hex, -1);
            location.setLastClickedLocation(lastClickedLocation);
            location.setTile(tile);
            robberComponent.setLocation(lastClickedLocation);
        });


        // ➕ Verkleinertes Hexagon zum Board hinzufügen
        this.getChildren().add(hoverHexagon);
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
        double scaleX = paneSize.width() / bounds.width();
        double scaleY = paneSize.height() / bounds.height();
        double scale = Math.min(scaleX, scaleY) * TileConfig.BOARD_PADDING_FACTOR;
        double offsetX = (paneSize.width() - (bounds.width() * scale)) / 2.0 - (bounds.minX() * scale);
        double offsetY = (paneSize.height() - (bounds.height() * scale)) / 2.0 - (bounds.minY() * scale);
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

    private Point calculateBuildingOffset(String buildingType, String style, double scale) {
        double offsetX = 0.0;
        double offsetY = 0.0;

        // Style-abhängige Offsets
        if (InGameImageRepository.THREE_D_STYLE.equals(style)) {
            offsetY = switch (buildingType) {
                case InGameImageRepository.SETTLEMENT_BUILDING -> {
                    offsetX = TileConfig.SETTLEMENT_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    yield TileConfig.SETTLEMENT_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                }
                case InGameImageRepository.CITY_BUILDING -> {
                    offsetX = TileConfig.CITY_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    yield TileConfig.CITY_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                }
                case InGameImageRepository.ROAD_BUILDING -> {
                    offsetX = TileConfig.ROAD_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    yield TileConfig.ROAD_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                }
                default -> offsetY;
            };
        } else if (InGameImageRepository.TWO_D_STYLE.equals(style)) {
            // 2D-Offsets (falls später benötigt)
            offsetY = switch (buildingType) {
                case InGameImageRepository.SETTLEMENT_BUILDING -> {
                    offsetX = TileConfig.SETTLEMENT_2D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    yield TileConfig.SETTLEMENT_2D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                }
                case InGameImageRepository.CITY_BUILDING -> {
                    offsetX = TileConfig.CITY_2D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    yield TileConfig.CITY_2D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                }
                default -> offsetY;
            };
        }

        return new Point(offsetX, offsetY);
    }

    public void updateBoardVisualStyle(String style) {
//        System.out.println("🎨 GameBoardComponent: Wechsle Visual Style von " + this.currentStyle + " zu " + style);

        // 1. Style ändern
        this.currentStyle = style;

        // 2. WICHTIG: Image-Cache leeren damit neue Style-Images geladen werden
        imageCache.clear();
//        System.out.println("🗑️ Image-Cache geleert für Style-Wechsel");

        // 3. Board neu rendern mit neuem Style
        if (state == ComponentState.READY) {
//            System.out.println("🔄 Rendere Board neu mit Style: " + style);
            redrawBoard();
        } else {
            System.out.println("⏳ Board nicht bereit, Style wird bei nächstem Render angewendet");
        }

//        System.out.println("✅ Style-Update abgeschlossen!");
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

    //todo make sure delete

    /**
     * Rendert alle Häfen aus dem GameBoardModel
     */
    private void renderHarbors(GameBoardModel model, double scale) {
        System.out.println("🏢 Rendering " + model.getHarborsByHexCoords().size() + " harbors...");

        for (Map.Entry<Hex, HarborDto> entry : model.getHarborsByHexCoords().entrySet()) {
            renderHarborShape(entry.getKey(), entry.getValue(), scale);
        }
    }

    /**
     * Rendert einen einzelnen Hafen als Stern-Shape mit typ-spezifischer Farbe
     */
    private void renderHarborShape(Hex hex, HarborDto harbor, double scale) {
        Point center = hexLayout.hexToPixel(hex);

        Point harborPosition = center;
        try {
            // Harbor-Position basierend auf 'side' adjustieren
            harborPosition = calculateHarborPosition(center, harbor.side(), scale);

            // Stern-Shape erstellen
            Polygon harborStar = createHarborStar(harborPosition, scale);

            // Farbe basierend auf Harbor-Typ setzen
            Color harborColor = getHarborColor(harbor.type());
            harborStar.setFill(harborColor);
            harborStar.setStroke(Color.BLACK);
            harborStar.setStrokeWidth(1.0 * scale);

            // Hover-Effekt hinzufügen
            addHarborHoverEffect(harborStar, harbor);

            // Harbor zur Scene hinzufügen
            this.getChildren().add(harborStar);

            // Debug-Info rendern (optional - später entfernen)
            renderHarborDebugInfo(harborPosition, harbor, scale);

            System.out.println("⭐ Harbor gerendert: " + harbor.type() + " bei " + hex + " (side: " + harbor.side() + ")");

        } catch (Exception e) {
            System.err.println("❌ Fehler beim Rendern von Harbor " + harbor.type() + " bei " + hex + ": " + e.getMessage());
            // Fallback: Einfacher Kreis
            renderFallbackHarbor(harborPosition, scale);
        }
    }

    /**
     * Berechnet die Harbor-Position basierend auf der 'side' aus der HarborDto
     */
    private Point calculateHarborPosition(Point tileCenter, double side, double scale) {
        // Side repräsentiert die Position um das Hex (0-5)
        // Konvertiere zu Radians für trigonometrische Berechnung
        double angleRadians = Math.toRadians(side * 30 + 270);

        // Offset-Distanz vom Tile-Center (Harbor ist außerhalb des Tiles)
        double offsetDistance = TileConfig.BASE_HEX_RADIUS_PX * scale * 1.2; // 1.4x Radius = außerhalb

        // Neue Position berechnen
        double harborX = tileCenter.getX() + Math.cos(angleRadians) * offsetDistance;
        double harborY = tileCenter.getY() + Math.sin(angleRadians) * offsetDistance;

        return new Point(harborX, harborY);
    }

    /**
     * Erstellt einen Stern als Polygon für den Harbor
     */
    private Polygon createHarborStar(Point position, double scale) {
        double radius = 20 * scale; // Stern-Größe
        double innerRadius = radius * 0.5; // Innerer Radius für Stern-Form

        Polygon star = new Polygon();

        // 5-zackiger Stern (10 Punkte: 5 äußere + 5 innere)
        for (int i = 0; i < 10; i++) {
            double angle = Math.toRadians(i * 36 - 90); // -90° um nach oben zu zeigen
            double currentRadius = (i % 2 == 0) ? radius : innerRadius;

            double x = position.getX() + Math.cos(angle) * currentRadius;
            double y = position.getY() + Math.sin(angle) * currentRadius;

            star.getPoints().addAll(x, y);
        }

        return star;
    }

    /**
     * Gibt die Farbe für einen Harbor-Typ zurück
     */
    private Color getHarborColor(String harborType) {
        return switch (harborType.toLowerCase()) {
            case "generic" -> Color.LIGHTGRAY;
            case "wheat", "grain" -> Color.GOLD;
            case "ore" -> Color.DARKGRAY;
            case "brick" -> Color.ORANGERED;
            case "lumber", "wood" -> Color.SADDLEBROWN;
            case "wool", "sheep" -> Color.LIGHTGREEN;
            default -> Color.PURPLE; // Unbekannte Typen
        };
    }

    /**
     * Fügt Hover-Effekte zu Harbor-Shapes hinzu
     */
    private void addHarborHoverEffect(Polygon harborShape, HarborDto harbor) {
        harborShape.setOnMouseEntered(e -> {
            harborShape.setScaleX(1.2);
            harborShape.setScaleY(1.2);
            harborShape.setStroke(Color.YELLOW);
            harborShape.setStrokeWidth(3.0);

            // Tooltip oder Info anzeigen (später implementieren)
            System.out.println("🖱️ Harbor-Hover: " + harbor.type() + " (Handelskurs: " + harbor.side() + ")");
        });

        harborShape.setOnMouseExited(e -> {
            harborShape.setScaleX(1.0);
            harborShape.setScaleY(1.0);
            harborShape.setStroke(Color.BLACK);
            harborShape.setStrokeWidth(1.0);
        });
    }

    /**
     * Debug-Info für Harbor (später entfernen)
     */
    private void renderHarborDebugInfo(Point harborPosition, HarborDto harbor, double scale) {
        // Text mit Harbor-Info
        Text debugText = new Text(harborPosition.getX() + 25 * scale, harborPosition.getY(),
                harbor.type().substring(0, Math.min(4, harbor.type().length())));
        debugText.setFill(Color.WHITE);
        debugText.setFont(Font.font(10 * scale));
        debugText.setStroke(Color.BLACK);
        debugText.setStrokeWidth(0.5);

        this.getChildren().add(debugText);
    }

    /**
     * Fallback-Rendering für Häfen (wenn Stern-Rendering fehlschlägt)
     */
    private void renderFallbackHarbor(Point center, double scale) {
        Circle fallbackCircle = new Circle(center.getX(), center.getY(), 15 * scale);
        fallbackCircle.setFill(Color.CYAN);
        fallbackCircle.setStroke(Color.BLUE);
        fallbackCircle.setStrokeWidth(2.0 * scale);

        this.getChildren().add(fallbackCircle);
    }
}
