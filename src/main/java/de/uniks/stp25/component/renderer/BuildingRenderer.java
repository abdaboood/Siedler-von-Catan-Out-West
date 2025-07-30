package de.uniks.stp25.component.renderer;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.component.BuildingComponent;
import de.uniks.stp25.component.GameBoardComponent;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Layout;
import de.uniks.stp25.hex.Point;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.model.GameBoardModel;
import de.uniks.stp25.service.GameBoardService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.Location;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.TileConfig;
import javafx.application.Platform;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.controlsfx.control.PopOver;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;
import javax.inject.Inject;
import java.util.*;

public class BuildingRenderer {

    private Pane parentPane;
    private InGameImageRepository imageRepository;
    private Layout hexLayout;
    private Map<String, Image> imageCache;
    private String currentStyle;
    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public GameBoardService gameBoardService;
    @Inject
    Subscriber subscriber;
    private GameBoardComponent gameBoardComponent;
    Location location;
    BuildingComponent buildingComponent;
    TokenStorage tokenStorage;

    @Inject
    public BuildingRenderer() {
    }

    public void render(GameBoardModel model, double scale) {
        renderRoads(model, scale);
        renderSettlements(model, scale);
        renderHoverAreas(model, scale);
    }

    public void setGameBoard(GameBoardComponent gameBoardComponent, Pane parentPane, InGameImageRepository imageRepository, Layout hexLayout, Map<String, Image> imageCache, String currentStyle, Location location, BuildingComponent buildingComponent, TokenStorage tokenStorage) {
        this.gameBoardComponent = gameBoardComponent;
        this.parentPane = parentPane;
        this.imageCache = imageCache;
        this.currentStyle = currentStyle;
        this.hexLayout = hexLayout;
        this.imageRepository = imageRepository;
        this.buildingComponent = buildingComponent;
        this.tokenStorage = tokenStorage;
        this.location = location;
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
            // Load road image from the repository
            ImageView roadImageView = new ImageView(getCachedBuildingImage(InGameImageRepository.ROAD_BUILDING));

            // Calculate street size
            double roadLength = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_LENGTH_FACTOR * scale;
            double roadWidth = TileConfig.BASE_HEX_RADIUS_PX * TileConfig.ROAD_WIDTH_FACTOR * scale;

            // Set image properties
            roadImageView.setFitWidth(roadLength);
            roadImageView.setFitHeight(roadWidth);
            roadImageView.setPreserveRatio(false); // Allows stretching for correct proportions
            roadImageView.setSmooth(true);

            // Position the road image centered
            roadImageView.setLayoutX(center.getX() - roadLength / 2);
            roadImageView.setLayoutY(center.getY() - roadWidth / 2);

            // Calculate and set rotation based on road direction
            int internalDirection = gameBoardService.serverSideToDirection(road.side());
            double rotationAngle = calculateRoadRotation(internalDirection);
            if (rotationAngle != 0.0) {
                javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
                rotate.setAngle(rotationAngle);
                rotate.setPivotX(roadLength / 2);
                rotate.setPivotY(roadWidth / 2);
                roadImageView.getTransforms().add(rotate);
            }

            // Optional: Light shade for better visibility
            roadImageView.setEffect(new DropShadow(3 * scale, 0.5, 0.5, Color.BLACK.deriveColor(0, 1, 1, 0.2)));
            roadImageView.setStyle("-fx-background-color: red");

            //set Road Color
            subscriber.subscribe(pioneersApi.getPlayer(this.gameBoardComponent.gameId, road.owner()),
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

            // Add road image to the board
            this.parentPane.getChildren().add(roadImageView);
        } catch (Exception e) {
            // Fallback to the old rectangle display in case of problems
            renderFallbackRoad(edgeId, scale);
        }
    }

    private void renderFallbackRoad(Set<Hex> edgeId, double scale) {
        Point center = calculateEdgeCenter(edgeId);
        if (edgeId.size() == 2) {
            // Use a simple line between the hex centers
            List<Hex> hexList = new ArrayList<>(edgeId);
            Point p1 = hexLayout.hexToPixel(hexList.get(0));
            Point p2 = hexLayout.hexToPixel(hexList.get(1));

            Line roadLine = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
            roadLine.setStroke(Color.SADDLEBROWN);
            roadLine.setStrokeWidth(8 * scale);
            roadLine.setStrokeLineCap(StrokeLineCap.ROUND);

            // Optional shade for better visibility
            roadLine.setEffect(new DropShadow(2 * scale, 0.5, 0.5, Color.BLACK.deriveColor(0, 1, 1, 0.3)));

            this.parentPane.getChildren().add(roadLine);

            // Debug-Text (optional)
            Text debugText = new Text(center.getX(), center.getY(), "R");
            debugText.setFill(Color.WHITE);
            debugText.setFont(Font.font("Arial", FontWeight.BOLD, 10 * scale));
            this.parentPane.getChildren().add(debugText);
        } else {
            // Fallback for invalid Edge IDs
            Circle c = new Circle(center.getX(), center.getY(), 10 * scale);
            c.setFill(Color.SADDLEBROWN);
            c.setStroke(Color.BLACK);
            c.setStrokeWidth(2);
            this.parentPane.getChildren().add(c);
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

            // 🔥 DIRECT STYLE-DEPENDENT CALCULATION
            double buildingSize = TileConfig.BASE_HEX_RADIUS_PX * scale *
                    (InGameImageRepository.TWO_D_STYLE.equals(currentStyle) ? 0.6 : 0.9);

            imageView.setFitHeight(buildingSize);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            Point offset = calculateBuildingOffset(building.type(), currentStyle, scale);
            imageView.setLayoutX(center.getX() - buildingSize / 2 + offset.getX());
            imageView.setLayoutY(center.getY() - buildingSize / 2 + offset.getY());

            //set BuildingColor
            subscriber.subscribe(pioneersApi.getPlayer(this.gameBoardComponent.gameId, building.owner()),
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
            this.parentPane.getChildren().add(imageView);
        } catch (Exception e) {
            renderFallbackBuilding(center, scale);
        }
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

    private Image getCachedBuildingImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle + "_building", k -> imageRepository.getBuilding(type, currentStyle));
    }

    private void renderFallbackBuilding(Point center, double scale) {
        Circle c = new Circle(center.getX(), center.getY(), 15 * scale);
        c.setStroke(Color.BLUE);
        this.parentPane.getChildren().add(c);
    }

    private Point calculateBuildingOffset(String buildingType, String style, double scale) {
        double offsetX = 0.0;
        double offsetY = 0.0;

        // Style-dependent offsets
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
            // 2D-Offsets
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

    // Hover
    private void renderHoverAreas(GameBoardModel model, double scale) {
        renderVertexHovers(model, scale);
        renderEdgeHovers(model, scale);
    }

    private void renderVertexHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allVertices = new HashSet<>(); // check for duplicate

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (gameBoardService.isEdgeTile(hex)) {
                // RAND-TILE: Calculate all 6 vertices (with ghost neighbors)
                for (int vertexIndex = 0; vertexIndex < 6; vertexIndex++) {
                    Set<Hex> vertexId = gameBoardService.calculateVertexWithGhosts(hex, vertexIndex);
                    allVertices.add(vertexId);
                }
            } else {
                // INNEN-TILE: Only server-accepted vertices (sides 0, 6)
                for (int side : new int[]{0, 6}) {
                    Set<Hex> vertexId = gameBoardService.getVertexIdFromBaseHexAndSide(hex, side);
                    allVertices.add(vertexId);
                }
            }
        }

        // Render all unique vertices with server hex mapping
        for (Set<Hex> vertexId : allVertices) {
            HexSidePair serverHexSide = gameBoardService.findServerHexForVertex(vertexId);
            if (serverHexSide != null) {
                Point position = calculateVertexCenter(vertexId);
                renderSingleVertexHoverWithSide(position, scale, serverHexSide.hex(), serverHexSide.side(), vertexId);
            }
        }
    }

    private void renderSingleVertexHoverWithSide(Point position, double scale, Hex baseHex, int side, Set<Hex> vertexId) {
        // create Hover-Circle
        Circle hoverCircle = new Circle();
        hoverCircle.setCenterX(position.getX());
        hoverCircle.setCenterY(position.getY());
        hoverCircle.setRadius(TileConfig.BASE_HEX_RADIUS_PX * 0.3 * scale);

        // Transparent styling
        hoverCircle.setFill(Color.TRANSPARENT);
        hoverCircle.setStroke(Color.TRANSPARENT);
        hoverCircle.setStrokeWidth(0);
        hoverCircle.setVisible(true);

        hoverCircle.setOnMouseEntered(e -> {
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
            this.gameBoardComponent.lastClickedLocation = new HexSidePair(baseHex, side);
            buildingComponent.setup(this.gameBoardComponent.lastClickedLocation);
            location.setLastClickedLocation(this.gameBoardComponent.lastClickedLocation);
            if (tokenStorage.getErrorMessage() != null && !tokenStorage.getErrorMessage().getText().isEmpty()) {
                PopOver pop = new PopOver(tokenStorage.getErrorMessage());
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                Platform.runLater(() -> pop.show(hoverCircle));
            }
        });
        this.parentPane.getChildren().add(hoverCircle);
    }

    private void renderEdgeHovers(GameBoardModel model, double scale) {
        Set<Set<Hex>> allEdges = new HashSet<>(); // Duplikat-Kontrolle

        for (Hex hex : model.getTilesByHexCoords().keySet()) {
            if (gameBoardService.isEdgeTile(hex)) {
                // RAND-TILE: calculate all 6 Edges
                for (int edgeIndex = 0; edgeIndex < 6; edgeIndex++) {
                    Set<Hex> edgeId = gameBoardService.calculateEdgeWithGhosts(hex, edgeIndex);
                    allEdges.add(edgeId);
                }
            } else {
                // INNER-TILE: Only Server-accepted Edges (Sides 3, 7, 11)
                for (int side : new int[]{3, 7, 11}) {
                    Set<Hex> edgeId = gameBoardService.calculateEdgeWithGhosts(hex, gameBoardService.sideToDirection(side));
                    allEdges.add(edgeId);
                }
            }
        }

        // Render all Edges with Server-Hex-Mapping
        for (Set<Hex> edgeId : allEdges) {
            HexSidePair serverHexSide = gameBoardService.findServerHexForEdge(edgeId);
            if (serverHexSide != null) {
                Point position = calculateEdgeCenter(edgeId);
                double rotation = calculateEdgeRotationFromEdgeId(edgeId);
                renderSingleEdgeHoverWithSide(position, rotation, scale, serverHexSide.hex(), serverHexSide.side(), edgeId);
            }
        }
    }

    private double calculateEdgeRotationFromEdgeId(Set<Hex> edgeId) {
        if (edgeId.size() != 2) return 0.0;

        List<Hex> hexList = new ArrayList<>(edgeId);
        Hex hex1 = hexList.get(0);
        Hex hex2 = hexList.get(1);

        // Calculate the direction between the two hexes
        Point p1 = hexLayout.hexToPixel(hex1);
        Point p2 = hexLayout.hexToPixel(hex2);

        double deltaX = p2.getX() - p1.getX();
        double deltaY = p2.getY() - p1.getY();

        // Calculate angles and convert to degrees
        double angleRadians = Math.atan2(deltaY, deltaX);
        double angleDegrees = Math.toDegrees(angleRadians);

        // Normalize to 0-360 degrees and round
        if (angleDegrees < 0) angleDegrees += 360;

        // Simplify to standard hex angle (0°, 60°, 120°)
        if (angleDegrees >= 345 || angleDegrees < 15) return 90.0;      // ~0° → vertikal
        else if (angleDegrees >= 15 && angleDegrees < 75) return 150.0;  // ~60° → schräg
        else if (angleDegrees >= 75 && angleDegrees < 105) return 90.0;  // ~90° → vertikal
        else if (angleDegrees >= 105 && angleDegrees < 165) return 30.0; // ~120° → schräg
        else if (angleDegrees >= 165 && angleDegrees < 195) return 90.0; // ~180° → vertikal
        else if (angleDegrees >= 195 && angleDegrees < 255) return 150.0;// ~240° → schräg
        else if (angleDegrees >= 255 && angleDegrees < 285) return 90.0; // ~270° → vertikal
        else return 30.0; // ~300° → schräg
    }

    private void renderSingleEdgeHoverWithSide(Point position, double rotation, double scale, Hex baseHex, int side, Set<Hex> edgeId) {
        // create Hover-Rectangle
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

        // Rotation
        if (rotation != 0.0) {
            javafx.scene.transform.Rotate rotate = new javafx.scene.transform.Rotate();
            rotate.setAngle(rotation);
            rotate.setPivotX(roadLength / 2);
            rotate.setPivotY(roadWidth / 2);
            hoverRect.getTransforms().add(rotate);
        }

        hoverRect.setOnMouseEntered(e -> {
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
            this.gameBoardComponent.lastClickedLocation = new HexSidePair(baseHex, side);
            buildingComponent.setup(this.gameBoardComponent.lastClickedLocation);
            location.setLastClickedLocation(this.gameBoardComponent.lastClickedLocation);
            if (tokenStorage.getErrorMessage() != null && !tokenStorage.getErrorMessage().getText().isEmpty()) {
                PopOver pop = new PopOver(tokenStorage.getErrorMessage());
                pop.setArrowLocation(PopOver.ArrowLocation.LEFT_CENTER);
                Platform.runLater(() -> pop.show(hoverRect));
                tokenStorage.setErrorMessage(null);
            }
        });
        this.parentPane.getChildren().add(hoverRect);
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

}
