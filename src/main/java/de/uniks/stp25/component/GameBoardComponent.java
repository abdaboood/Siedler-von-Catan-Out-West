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

    private final Map<String, Image> imageCache = new HashMap<>();
    public String gameId;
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
    private ComponentState state = ComponentState.UNINITIALIZED;
    private String currentStyle = InGameImageRepository.TWO_D_STYLE;
    private Layout hexLayout;
    private Hex lastClickedHex = null;
    private int lastClickedSide = -1;

    @Inject
    public GameBoardComponent() {
        setupSizeListeners();
    }

    private boolean isEdgeTile(Hex hex, GameBoardModel model) {
        // Berechne Distanz vom Zentrum: (|q| + |r| + |s|) / 2
        int tileDistance = (Math.abs(hex.q) + Math.abs(hex.r) + Math.abs(hex.s)) / 2;

        // Finde maximale Distanz im Board
        int maxDistance = model.getTilesByHexCoords().keySet().stream()
                .mapToInt(h -> (Math.abs(h.q) + Math.abs(h.r) + Math.abs(h.s)) / 2)
                .max().orElse(0);

        // Rand-Tile = Tile mit maximaler Distanz
        return tileDistance == maxDistance;
    }
// In GameBoardComponent.java - Ersetze serverSideToDirection()

    // ============================================================================
// 🔧 SCHRITT 2: Ghost-Nachbar-Berechnung hinzufügen
// ============================================================================
    private Hex calculateNeighbor(Hex hex, int direction) {
        // Standard Hex-Grid Nachbar-Mathematik
        int[][] directions = {
                {+1, 0, -1},  // 0: EAST
                {+1, -1, 0},  // 1: SOUTHEAST
                {0, -1, +1},  // 2: SOUTHWEST
                {-1, 0, +1},  // 3: WEST
                {-1, +1, 0},  // 4: NORTHWEST
                {0, +1, -1}   // 5: NORTHEAST
        };

        int[] dir = directions[direction];
        return new Hex(hex.q + dir[0], hex.r + dir[1], hex.s + dir[2]);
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
        createTileHoverHexagon(hex, tile, center, scale);
    }

    private void renderBuildings(GameBoardModel model, double scale) {
        // 🛣️ ERST STRASSEN RENDERN (sind im Hintergrund)
        renderRoads(model, scale);

        // 🏠 DANN GEBÄUDE RENDERN (sind im Vordergrund)
        renderSettlements(model, scale);

        renderHoverAreas(model, scale);
    }

    // Diese Methode ersetzt renderSingleVertexHoverAtPosition() mit Set<Hex> Parameter:
    private void renderSingleVertexHover(Point position, double scale, int debugId, Set<Hex> vertexId) {
        // Hover-Circle erstellen (basierend auf bestehender Logik)
        Circle hoverCircle = new Circle();
        hoverCircle.setCenterX(position.getX());
        hoverCircle.setCenterY(position.getY());

        // Größe wie Settlement
        double hoverRadius = TileConfig.BASE_HEX_RADIUS_PX * 0.3 * scale;
        hoverCircle.setRadius(hoverRadius);

        // ⭐ STYLING: Komplett transparent aber da für Mouse-Events
        hoverCircle.setFill(Color.TRANSPARENT);
        hoverCircle.setStroke(Color.TRANSPARENT);
        hoverCircle.setStrokeWidth(0);
        hoverCircle.setVisible(true);

        // Mouse-Events mit vertexId Information
        hoverCircle.setOnMouseEntered(e -> {
            System.out.println("🏠 MOUSE ENTERED Vertex #" + debugId + " " + vertexId + " at " + position);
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
            System.out.println("🏠 MOUSE CLICKED Vertex " + vertexId + " - Settlement hier bauen!");
            // Hier könnte man später die Server-Kommunikation einbauen
        });

        this.getChildren().add(hoverCircle);

        System.out.println("  ✓ Vertex #" + debugId + " " + vertexId + " hover at (" +
                String.format("%.1f", position.getX()) + "," +
                String.format("%.1f", position.getY()) + ")");
    }

    private void renderSingleEdgeHover(Point position, double rotation, double scale, int debugId, Set<Hex> edgeId) {
        // Hover-Rectangle erstellen (basierend auf bestehender Logik)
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

        // Mouse-Events mit edgeId Information
        hoverRect.setOnMouseEntered(e -> {
            System.out.println("🛣️ MOUSE ENTERED Edge #" + debugId + " " + edgeId + " rot=" + rotation + "°");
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
            System.out.println("🛣️ MOUSE CLICKED Edge " + edgeId + " - Road hier bauen!");
            // Hier könnte man später die Server-Kommunikation einbauen
        });

        this.getChildren().add(hoverRect);

        System.out.println("  ✓ Edge #" + debugId + " " + edgeId + " hover at (" +
                String.format("%.1f", position.getX()) + "," +
                String.format("%.1f", position.getY()) + ") rot=" + rotation + "°");
    }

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
            System.out.println("🏠 MOUSE ENTERED Vertex: " + baseHex + " Side:" + side);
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
            lastClickedHex = baseHex;
            lastClickedSide = side;
            System.out.println("🛣️ CLICKED Edge: " + baseHex + " Side:" + side);
        });

        this.getChildren().add(hoverCircle);
    }

    // ============================================================================
// 🔧 NEUE Edge-Hover-Methode mit Side-Info
// ============================================================================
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
            System.out.println("🛣️ MOUSE ENTERED Edge: " + baseHex + " Side:" + side);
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
            lastClickedHex = baseHex;
            lastClickedSide = side;
            System.out.println("🛣️ CLICKED Edge: " + baseHex + " Side:" + side);
        });

        this.getChildren().add(hoverRect);
    }

    private void renderHoverAreas(GameBoardModel model, double scale) {
        System.out.println("🔍 STARTE HOVER-AREAS RENDERING");

        // Settlement-Hovers (Vertices)
        renderVertexHovers(model, scale);

        // ⭐ ROAD-HOVERS (Edges)
        renderEdgeHovers(model, scale);

        System.out.println("✅ HOVER-AREAS RENDERING FERTIG");
    }

    private int sideToVertexIndex(int side) {
        switch (side) {
            case 0:
                return 0;   // Server-Side 0 → Vertex-Index 0
            case 6:
                return 3;   // Server-Side 6 → Vertex-Index 3
            default:
                return 0;
        }
    }

    private void renderEdgeHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allEdges = new HashSet<>(); // Duplikat-Kontrolle

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (isEdgeTile(hex, model)) {
                // RAND-TILE: Alle 6 Edges berechnen (mit Ghost-Nachbarn)
                for (int edgeIndex = 0; edgeIndex < 6; edgeIndex++) {
                    Set<Hex> edgeId = calculateEdgeWithGhosts(hex, edgeIndex);
                    allEdges.add(edgeId);
                }
            } else {
                // INNEN-TILE: Nur Server-akzeptierte Edges (Sides 3, 7, 11)
                for (int side : new int[]{3, 7, 11}) {
                    Set<Hex> edgeId = calculateEdgeWithGhosts(hex, sideToDirection(side));
                    allEdges.add(edgeId);
                }
            }
        }

        // Render alle einzigartigen Edges mit Server-Hex-Mapping
        int edgeCount = 0;
        for (Set<Hex> edgeId : allEdges) {
            HexSidePair serverHexSide = findServerHexForEdge(edgeId);
            if (serverHexSide != null) { // Sollte immer true sein
                edgeCount++;
                Point position = calculateEdgeCenter(edgeId);
                double rotation = calculateEdgeRotationFromEdgeId(edgeId);
                renderSingleEdgeHoverWithSide(position, rotation, scale, serverHexSide.hex, serverHexSide.side, edgeId);
            }
        }

        System.out.println("✅ " + edgeCount + " Edge-Hovers gerendert");
    }

    private Point calculateEdgePositionFromTileCenter(Point tileCenter, int edge, double scale) {
        // 🔥 WEITER RAUSSCHIEBEN: Distanz vom Tile-Center zur Kante vergrößert
        double distanceToEdge = TileConfig.BASE_HEX_RADIUS_PX * 0.88 * scale;  // 🔥 0.8 → 1.1 (37% weiter raus!)

        // Winkel für jede Kante (in Grad)
        double angleInDegrees = edge * 60.0; // 0°, 60°, 120°, 180°, 240°, 300°
        double angleInRadians = Math.toRadians(angleInDegrees);

        // Position berechnen
        double edgeX = tileCenter.getX() + Math.cos(angleInRadians) * distanceToEdge;
        double edgeY = tileCenter.getY() + Math.sin(angleInRadians) * distanceToEdge;

        return new Point(edgeX, edgeY);
    }

    // Komplett neue Hilfsmethode hinzufügen:
    private double calculateEdgeRotation(int edge) {
        // Rotation für jede Kante (in Grad)
        switch (edge) {
            case 0:
                return 90.0;   // Ost (3 Uhr) - vertikal
            case 1:
                return 150.0;   // Südost (5 Uhr) - schräg
            case 2:
                return 30;  // Südwest (7 Uhr) - schräg
            case 3:
                return 90.0;   // West (9 Uhr) - vertikal
            case 4:
                return 150.0;  // Nordwest (11 Uhr) - schräg
            case 5:
                return 30.0;   // Nordost (1 Uhr) - schräg
            default:
                return 0.0;
        }
    }

    // Neue Hilfsmethode hinzufügen:
    private int edgeToSide(int edge) {
        // Mapping von unseren internen Edge-Indizes (0-5) zu Catan-Sides
        switch (edge) {
            case 0:
                return 3;   // Ost (3 Uhr)
            case 1:
                return 5;   // Südost (5 Uhr)
            case 2:
                return 7;   // Südwest (7 Uhr)
            case 3:
                return 9;   // West (9 Uhr)
            case 4:
                return 11;  // Nordwest (11 Uhr)
            case 5:
                return 1;   // Nordost (1 Uhr)
            default:
                return 0;
        }
    }

    private Set<Hex> calculateVertexWithGhosts(Hex baseHex, int vertexIndex) {
        // Berechne die 3 Hexes für einen Vertex (auch Ghost-Hexes)
        Set<Hex> vertexHexes = new HashSet<>();
        vertexHexes.add(baseHex);

        // Vertex-Nachbarn basierend auf Vertex-Index (0-5)
        int[] neighborDirections = getVertexNeighborDirections(vertexIndex);
        for (int direction : neighborDirections) {
            Hex neighbor = calculateNeighbor(baseHex, direction);
            vertexHexes.add(neighbor);
        }

        return vertexHexes;
    }

    private Set<Hex> calculateEdgeWithGhosts(Hex baseHex, int edgeIndex) {
        // Edge = 2 Hexes (baseHex + Nachbar in entsprechender Richtung)
        Hex neighbor = calculateNeighbor(baseHex, edgeIndex);
        return Set.of(baseHex, neighbor);
    }

    // ============================================================================
// 🔧 SCHRITT 6: Utility-Methoden hinzufügen
// ============================================================================
    private int sideToDirection(int side) {
        switch (side) {
            case 3:
                return 0;   // EAST
            case 7:
                return 4;   // SOUTHWEST
            case 11:
                return 2;  // NORTHWEST
            default:
                return 0;
        }
    }

    public Hex getLastClickedHex() {
        return lastClickedHex;
    }

    public int getLastClickedSide() {
        return lastClickedSide;
    }

    private int[] getVertexNeighborDirections(int vertexIndex) {
        // Jeder Vertex hat 2 Nachbar-Richtungen
        switch (vertexIndex) {
            case 0:
                return new int[]{4, 5}; // NORTHWEST, NORTHEAST
            case 1:
                return new int[]{5, 0}; // NORTHEAST, EAST
            case 2:
                return new int[]{0, 1}; // EAST, SOUTHEAST
            case 3:
                return new int[]{1, 2}; // SOUTHEAST, SOUTHWEST
            case 4:
                return new int[]{2, 3}; // SOUTHWEST, WEST
            case 5:
                return new int[]{3, 4}; // WEST, NORTHWEST
            default:
                return new int[]{};
        }
    }

    // ############################################################################
// ABSCHNITT 4: EINZELNE EDGE-HOVER RENDERN
// ############################################################################
    private void renderSingleEdgeHoverAtPosition(Point position, double rotation, double scale, int debugId, String debugName, Hex tileHex, int edge) {
        // ... bestehender Code für Rectangle-Erstellung ...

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

        if (rotation != 0.0) {
            javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
            rotate.setAngle(rotation);
            rotate.setPivotX(roadLength / 2);
            rotate.setPivotY(roadWidth / 2);
            hoverRect.getTransforms().add(rotate);
        }

        // ⭐ ERWEITERTE SIDE-INFORMATION
        int catanSide = edgeToSide(edge);

        hoverRect.setOnMouseEntered(e -> {
            System.out.println("🛣️ MOUSE ENTERED Edge #" + debugId + " Tile=" + tileHex + " SIDE=" + catanSide + " (Edge=" + edge + ") rot=" + rotation + "°");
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
            System.out.println("🛣️ MOUSE CLICKED Tile=" + tileHex + " SIDE=" + catanSide + " - Road hier bauen!");
        });

        this.getChildren().add(hoverRect);

        // ⭐ ERWEITERTE DEBUG-AUSGABE
        System.out.println("  ✓ Edge #" + debugId + " Tile=" + tileHex + " SIDE=" + catanSide + " (" + edge + ") at (" +
                String.format("%.1f", position.getX()) + "," +
                String.format("%.1f", position.getY()) + ") rot=" + rotation + "°");
    }

    private void renderVertexHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allVertices = new HashSet<>(); // Duplikat-Kontrolle

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (isEdgeTile(hex, model)) {
                // RAND-TILE: Alle 6 Vertices berechnen (mit Ghost-Nachbarn)
                for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
                    Set<Hex> vertexId = calculateVertexWithGhosts(hex, vertexIndex);
                    allVertices.add(vertexId);
                }
            } else {
                // INNEN-TILE: Nur Server-akzeptierte Vertices (Sides 0, 6)
                for (int side : new int[]{0, 6}) {
                    Set<Hex> vertexId = model.getVertexIdFromBaseHexAndSide(hex, side);
                    allVertices.add(vertexId);
                }
            }
        }

        // Render alle einzigartigen Vertices mit Server-Hex-Mapping
        int vertexCount = 0;
        for (Set<Hex> vertexId : allVertices) {
            HexSidePair serverHexSide = findServerHexForVertex(vertexId);
            if (serverHexSide != null) { // Sollte immer true sein
                vertexCount++;
                Point position = calculateVertexCenter(vertexId);
                renderSingleVertexHoverWithSide(position, scale, serverHexSide.hex, serverHexSide.side, vertexId);
            }
        }

        System.out.println("✅ " + vertexCount + " Vertex-Hovers gerendert");
    }

// ############################################################################
// ABSCHNITT 2: NEUE POSITIONSBASIERTE RENDER-METHODE
// ############################################################################

    private void renderSingleVertexHoverAtPosition(Point position, double scale, int debugId, String debugName) {
        // Hover-Circle erstellen
        Circle hoverCircle = new Circle();
        hoverCircle.setCenterX(position.getX());
        hoverCircle.setCenterY(position.getY());

        // Größe wie Settlement
        double hoverRadius = TileConfig.BASE_HEX_RADIUS_PX * 0.3 * scale;
        hoverCircle.setRadius(hoverRadius);

        // ⭐ STYLING: Komplett transparent aber da für Mouse-Events
        hoverCircle.setFill(Color.TRANSPARENT);        // 🔥 Transparent statt unsichtbar
        hoverCircle.setStroke(Color.TRANSPARENT);      // 🔥 Auch Rahmen transparent
        hoverCircle.setStrokeWidth(0);                 // Kein Rahmen

        // 🔥 WICHTIG: Bleibt sichtbar (aber transparent) für Mouse-Events
        hoverCircle.setVisible(true);

        // Mouse-Events hinzufügen - jetzt mit Farb-Toggle statt Visibility
        hoverCircle.setOnMouseEntered(e -> {
            System.out.println("🏠 MOUSE ENTERED Vertex #" + debugId + " (" + debugName + ") at " + position);
            // ⭐ Sichtbar machen durch Farbe (nicht Visibility)
            hoverCircle.setFill(Color.LIGHTBLUE.deriveColor(0, 1, 1, 0.6));
            hoverCircle.setStroke(Color.BLUE);
            hoverCircle.setStrokeWidth(2);
        });

        hoverCircle.setOnMouseExited(e -> {
            // ⭐ Wieder transparent machen
            hoverCircle.setFill(Color.TRANSPARENT);
            hoverCircle.setStroke(Color.TRANSPARENT);
            hoverCircle.setStrokeWidth(0);
        });

        hoverCircle.setOnMouseClicked(e -> {
            System.out.println("🏠 MOUSE CLICKED Vertex #" + debugId + " (" + debugName + ") - Hier könnte Settlement gebaut werden!");
        });

        // Hover-Circle zum Board hinzufügen
        this.getChildren().add(hoverCircle);

        System.out.println("  ✓ Vertex #" + debugId + " (" + debugName + ") hover-circle at (" +
                String.format("%.1f", position.getX()) + "," +
                String.format("%.1f", position.getY()) + ") [TRANSPARENT]");
    }

    // Separate Methode für Straßen:
    private void renderRoads(GameBoardModel model, double scale) {
        for (Map.Entry<Set<Hex>, BuildingDto> entry : model.getRoadsByEdgeId().entrySet()) {
            renderRoadImage(entry.getValue(), entry.getKey(), scale);
        }
    }

    // Separate Methode für Settlements/Cities:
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
            int internalDirection = serverSideToDirection(road.side());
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

            // Füge Road-Image zum Board hinzu
            this.getChildren().add(roadImageView);

            // Debug-Ausgabe (optional, kann entfernt werden)
            System.out.println("🛣️ Road gerendert - Rotation: " + rotationAngle + "°, Position: " + center);

        } catch (Exception e) {
            // Fallback auf die alte Rectangle-Darstellung bei Problemen
            System.err.println("⚠️ Fehler beim Laden des Road-Images: " + e.getMessage());
            renderFallbackRoad(edgeId, scale);
        }
    }

// ############################################################################
// ABSCHNITT 2: RENDERFALLBACKROAD METHODE VERBESSERN
// ############################################################################

    // Die aktuelle renderFallbackRoad Methode ist schon vorhanden, aber wir können sie verbessern:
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


// ############################################################################
// ABSCHNITT 3: ALTERNATIVE - NOCH EINFACHER MIT DIREKTER BERECHNUNG
// ############################################################################

// Falls du es noch einfacher magst, hier die Ultra-Simple Version:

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
            System.out.println("🔷 MOUSE ENTERED Tile: " + tile.type() + " Token:" + tile.numberToken() + " at " + hex);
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
            lastClickedHex = hex;
            lastClickedSide = -1; // Tiles haben keine Side
            System.out.println("🔷 CLICKED Tile: " + hex);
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

    // Neue Hilfsmethode um die richtigen Offsets zu berechnen:
    private Point calculateBuildingOffset(String buildingType, String style, double scale) {
        double offsetX = 0.0;
        double offsetY = 0.0;

        // Style-abhängige Offsets
        if (InGameImageRepository.THREE_D_STYLE.equals(style)) {
            switch (buildingType) {
                case InGameImageRepository.SETTLEMENT_BUILDING:
                    offsetX = TileConfig.SETTLEMENT_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    offsetY = TileConfig.SETTLEMENT_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    break;
                case InGameImageRepository.CITY_BUILDING:
                    offsetX = TileConfig.CITY_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    offsetY = TileConfig.CITY_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    break;
                case InGameImageRepository.ROAD_BUILDING:
                    offsetX = TileConfig.ROAD_3D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    offsetY = TileConfig.ROAD_3D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    break;
            }
        } else if (InGameImageRepository.TWO_D_STYLE.equals(style)) {
            // 2D-Offsets (falls später benötigt)
            switch (buildingType) {
                case InGameImageRepository.SETTLEMENT_BUILDING:
                    offsetX = TileConfig.SETTLEMENT_2D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    offsetY = TileConfig.SETTLEMENT_2D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    break;
                case InGameImageRepository.CITY_BUILDING:
                    offsetX = TileConfig.CITY_2D_OFFSET_X * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    offsetY = TileConfig.CITY_2D_OFFSET_Y * TileConfig.BASE_HEX_RADIUS_PX * scale;
                    break;
            }
        }

        return new Point(offsetX, offsetY);
    }


    public void updateBoardVisualStyle(String style) {
        System.out.println("🎨 GameBoardComponent: Wechsle Visual Style von " + this.currentStyle + " zu " + style);

        // 1. Style ändern
        this.currentStyle = style;

        // 2. WICHTIG: Image-Cache leeren damit neue Style-Images geladen werden
        imageCache.clear();
        System.out.println("🗑️ Image-Cache geleert für Style-Wechsel");

        // 3. Board neu rendern mit neuem Style
        if (state == ComponentState.READY) {
            System.out.println("🔄 Rendere Board neu mit Style: " + style);
            redrawBoard();
        } else {
            System.out.println("⏳ Board nicht bereit, Style wird bei nächstem Render angewendet");
        }

        System.out.println("✅ Style-Update abgeschlossen!");
    }

    private HexSidePair findServerHexForVertex(Set<Hex> vertexId) {
        // Für jedes Hex im Vertex (sollten 3 sein)
        for (Hex hex : vertexId) {
            // Prüfe alle gültigen Vertex-Server-Sides (0, 6)
            for (int serverSide : new int[]{0, 6}) {
                // Berechne welchen Vertex diese Hex-Side-Kombination repräsentiert
                Set<Hex> calculatedVertexId;
                if (gameBoardService.getGameBoardModel().getTilesByHexCoords().containsKey(hex)) {
                    // Für existierende Hexes: Nutze Model-Methode
                    calculatedVertexId = gameBoardService.getGameBoardModel().getVertexIdFromBaseHexAndSide(hex, serverSide);
                } else {
                    // Für Ghost-Hexes: Nutze eigene Berechnung
                    int vertexIndex = sideToVertexIndex(serverSide);
                    calculatedVertexId = calculateVertexWithGhosts(hex, vertexIndex);
                }

                // Wenn dieser berechnete Vertex mit dem aktuellen übereinstimmt
                if (calculatedVertexId.equals(vertexId)) {
                    return new HexSidePair(hex, serverSide);
                }
            }
        }
        return null; // Sollte nie passieren
    }

    private HexSidePair findServerHexForEdge(Set<Hex> edgeId) {
        // Für jedes Hex in der Edge (sollten 2 sein)
        for (Hex hex : edgeId) {
            // Prüfe alle gültigen Edge-Server-Sides (3, 7, 11)
            for (int serverSide : new int[]{3, 7, 11}) {
                // Berechne welche Edge diese Hex-Side-Kombination repräsentiert
                int direction = sideToDirection(serverSide);
                Set<Hex> calculatedEdgeId = calculateEdgeWithGhosts(hex, direction);

                // Wenn diese berechnete Edge mit der aktuellen übereinstimmt
                if (calculatedEdgeId.equals(edgeId)) {
                    return new HexSidePair(hex, serverSide);
                }
            }
        }
        return null; // Sollte nie passieren
    }

    private static final class TileConfig {
        public static final double ROAD_LENGTH_FACTOR = 1.0;
        public static final double ROAD_WIDTH_FACTOR = 0.9;  // Dein angepasster Wert
        static final double BASE_HEX_RADIUS_PX = 40.0;
        static final double BOARD_PADDING_FACTOR = 0.9;
        static final double VISUAL_TILE_SCALE_FACTOR = 1.45;
        static final double TOKEN_SIZE_FACTOR = 0.2;
        static final double TOKEN_FONT_SIZE_BASE = 12.0;
        static final String TOKEN_BACKGROUND_COLOR = "#F5DEB3";
        static final double TOKEN_BORDER_WIDTH = 2.0;

        // ⭐ NEUE OFFSET-WERTE FÜR 3D-GEBÄUDE ⭐
        // X-Offset (negativ = nach links, positiv = nach rechts)
        static final double SETTLEMENT_3D_OFFSET_X = -0.37;    // Settlement leicht nach links
        static final double CITY_3D_OFFSET_X = -0.15;         // City etwas mehr nach links
        static final double ROAD_3D_OFFSET_X = 0.0;           // Roads zentriert lassen

        // Y-Offset (negativ = nach oben, positiv = nach unten) - falls später benötigt
        static final double SETTLEMENT_3D_OFFSET_Y = -0.1;
        static final double CITY_3D_OFFSET_Y = 0.0;
        static final double ROAD_3D_OFFSET_Y = 0.0;

        // 2D-Offsets (normalerweise 0, falls 2D auch Korrekturen braucht)
        static final double SETTLEMENT_2D_OFFSET_X = 0.0;
        static final double CITY_2D_OFFSET_X = 0.0;
        static final double SETTLEMENT_2D_OFFSET_Y = 0.0;
        static final double CITY_2D_OFFSET_Y = 0.0;
    }

    private record Dimension(double width, double height) {
    }

    private record BoundingBox(double minX, double minY, double width, double height) {
    }

    private record LayoutParameters(double scale, double offsetX, double offsetY) {
    }

    private static class HexSidePair {
        public final Hex hex;
        public final int side;

        public HexSidePair(Hex hex, int side) {
            this.hex = hex;
            this.side = side;
        }
    }
}
