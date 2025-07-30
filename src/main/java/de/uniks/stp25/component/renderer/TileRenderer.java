package de.uniks.stp25.component.renderer;

import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.component.GameBoardComponent;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Layout;
import de.uniks.stp25.hex.Point;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.TileConfig;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

public class TileRenderer {

    private Pane parentPane;
    private InGameImageRepository imageRepository;
    private Layout hexLayout;
    private Map<String, Image> imageCache;
    private String currentStyle;
    private GameBoardComponent gameBoardComponent;

    @Inject
    public TileRenderer() {
    }

    public void render(Map<Hex, TileDto> tiles, double scale) {
        for (Map.Entry<Hex, TileDto> entry : tiles.entrySet()) {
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
            parentPane.getChildren().add(imageView);
            if (shouldRenderToken(tile)) {
                renderNumberToken(tile, center, scale);
            }
        } catch (Exception e) {
            renderFallbackTile(center, scale);
        }
        createTileHoverHexagon(hex, tile, center, scale);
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
        parentPane.getChildren().add(tokenWrapper);
    }

    private Image getCachedTileImage(String type) {
        return imageCache.computeIfAbsent(type + "_" + currentStyle, k -> imageRepository.getTile(type, currentStyle));
    }

    private boolean shouldRenderToken(TileDto tile) {
        return tile.numberToken() != 0 && !"desert".equalsIgnoreCase(tile.type());
    }

    private void renderFallbackTile(Point center, double scale) {
        Circle c = new Circle(center.getX(), center.getY(), (TileConfig.BASE_HEX_RADIUS_PX) * scale);
        c.setStroke(Color.RED);
        parentPane.getChildren().add(c);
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
            gameBoardComponent.lastClickedLocation = new HexSidePair(hex, -1);
            if (gameBoardComponent.hexClickListener != null) {
                gameBoardComponent.hexClickListener.onHexClicked(gameBoardComponent.lastClickedLocation);
            }
        });
        parentPane.getChildren().add(hoverHexagon);
    }

    public void setGameBoard(GameBoardComponent gameBoardComponent, Pane parentPane, InGameImageRepository imageRepository, Layout hexLayout, Map<String, Image> imageCache, String currentStyle) {
        this.gameBoardComponent = gameBoardComponent;
        this.parentPane = parentPane;
        this.imageCache = imageCache;
        this.currentStyle = currentStyle;
        this.hexLayout = hexLayout;
        this.imageRepository = imageRepository;

    }
}