package de.uniks.stp25.component.renderer;

import de.uniks.stp25.api.dto.HarborDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.component.GameBoardComponent;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.hex.Layout;
import de.uniks.stp25.hex.Point;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.TileConfig;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import javax.inject.Inject;
import java.util.Map;

public class HarborRenderer {

    private Pane parentPane;
    private InGameImageRepository imageRepository;
    private Layout hexLayout;
    private Map<String, Image> imageCache;
    private String currentStyle;
    private GameBoardComponent gameBoardComponent;

    @Inject
    public HarborRenderer() {
    }


    public void render(Map<Hex, HarborDto> harbors, double scale) {
        for (Map.Entry<Hex, HarborDto> entry : harbors.entrySet()) {
            renderHarborShape(entry.getKey(), entry.getValue(), scale);
        }
    }

    private void renderHarborShape(Hex hex, HarborDto harbor, double scale) {
        Point center = hexLayout.hexToPixel(hex);
        Point harborPosition = calculateHarborPosition(center, harbor.side(), scale);
        try {
            // Harbor-Image erstellen
            ImageView harborImage = createHarborImageView(harbor, harborPosition, scale);
            parentPane.getChildren().add(harborImage);
        } catch (Exception e) {
            System.err.println("❌ Harbor-Image failed, using fallback: " + e.getMessage());
            renderFallbackHarbor(harborPosition, scale);
        }
    }

    private Point calculateHarborPosition(Point tileCenter, double side, double scale) {
        // Side repräsentiert die Position um das Hex (0-5)
        // Konvertiere zu Radians für trigonometrische Berechnung
        double angleRadians = Math.toRadians(side * 30 + 285);

        // Offset-Distanz vom Tile-Center (Harbor ist außerhalb des Tiles)
        double offsetDistance = TileConfig.BASE_HEX_RADIUS_PX * scale * 1.2; // 1.4x Radius = außerhalb

        // Neue Position berechnen
        double harborX = tileCenter.getX() + Math.cos(angleRadians) * offsetDistance;
        double harborY = tileCenter.getY() + Math.sin(angleRadians) * offsetDistance;
        return new Point(harborX, harborY);
    }

    private void renderFallbackHarbor(Point center, double scale) {
        Circle fallbackCircle = new Circle(center.getX(), center.getY(), 15 * scale);
        fallbackCircle.setFill(Color.CYAN);
        fallbackCircle.setStroke(Color.BLUE);
        fallbackCircle.setStrokeWidth(2.0 * scale);
        parentPane.getChildren().add(fallbackCircle);
    }

    private Image getCachedHarborImage(int side, String type) {
        return imageRepository.updateHarborCache(imageCache, side, type);
    }

    private ImageView createHarborImageView(HarborDto harbor, Point position, double scale) {
        ImageView imageView = new ImageView(getCachedHarborImage((int) harbor.side(), harbor.type()));
        double harborSize = 100 * scale;
        imageView.setFitHeight(harborSize);
        imageView.setFitWidth(harborSize);
        imageView.setPreserveRatio(true);
        double offsetX = scale;
        double offsetY = scale;
        switch ((int) harbor.side()) {
            case 1 -> {
                offsetX *= 5;
                offsetY *= 10;
            }
            case 3 -> {
                offsetX *= 20;
                offsetY *= 10;
            }
            case 5 -> {
                offsetX *= 25;
                offsetY *= 20;
            }
            case 7 -> {
                offsetX *= -5;
                offsetY *= 33;
            }
            case 9 -> {
                offsetX *= -25;
                offsetY *= 35;
            }
            case 11 -> {
                offsetX *= -25;
                offsetY *= 22;
            }
        }
        imageView.setLayoutX(position.getX() + offsetX - harborSize / 2);
        imageView.setLayoutY(position.getY() + offsetY - harborSize / 2);
        return imageView;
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
