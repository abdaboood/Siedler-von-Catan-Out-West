package de.uniks.stp25.component;

import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import javafx.application.Platform;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OwnResourcesComponentSetImagesTest {

    private OwnResourcesComponent component;

    @BeforeAll
    static void initJavaFx() {
        try {
            Platform.startup(() -> { });
        } catch (IllegalStateException ignored) {
            // bereits initialisiert
        }
    }

    @BeforeEach
    void setUp() {
        component = new OwnResourcesComponent();

        // FXML-Controls manuell initialisieren
        component.brickImageView  = new ImageView();
        component.lumberImageView = new ImageView();
        component.oreImageView    = new ImageView();
        component.woolImageView   = new ImageView();
        component.grainImageView  = new ImageView();

        // Manuell nur die imageViews-Map befüllen (ohne Labels)
        Map<OwnResourcesComponent.ResourceType, ImageView> map =
                new EnumMap<>(OwnResourcesComponent.ResourceType.class);
        map.put(OwnResourcesComponent.ResourceType.BRICK,  component.brickImageView);
        map.put(OwnResourcesComponent.ResourceType.LUMBER, component.lumberImageView);
        map.put(OwnResourcesComponent.ResourceType.ORE,    component.oreImageView);
        map.put(OwnResourcesComponent.ResourceType.WOOL,   component.woolImageView);
        map.put(OwnResourcesComponent.ResourceType.GRAIN,  component.grainImageView);
        component.imageViews = map;

        // root-Pane (für setImages nicht relevant, nur um NullPointer zu vermeiden)
        component.ownResourceComponentRoot = new GridPane();
    }

    @Test
    void testSetImagesLoads2DPaths() {
        component.setImages(InGameImageRepository.TWO_D_STYLE);

        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.BRICK)
                .getImage().getUrl().contains(Constants.BRICK_2D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.LUMBER)
                .getImage().getUrl().contains(Constants.LUMBER_2D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.ORE)
                .getImage().getUrl().contains(Constants.ORE_2D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.WOOL)
                .getImage().getUrl().contains(Constants.WOOL_2D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.GRAIN)
                .getImage().getUrl().contains(Constants.GRAIN_2D_PATH));
    }

    @Test
    void testSetImagesLoads3DPaths() {
        component.setImages(InGameImageRepository.THREE_D_STYLE);

        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.BRICK)
                .getImage().getUrl().contains(Constants.BRICK_3D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.LUMBER)
                .getImage().getUrl().contains(Constants.LUMBER_3D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.ORE)
                .getImage().getUrl().contains(Constants.ORE_3D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.WOOL)
                .getImage().getUrl().contains(Constants.WOOL_3D_PATH));
        assertTrue(component.imageViews.get(OwnResourcesComponent.ResourceType.GRAIN)
                .getImage().getUrl().contains(Constants.GRAIN_3D_PATH));
    }

    @Test
    @DisplayName("setImages() correctly toggles between 2D and 3D styles")
    void testSetImagesToggleBetween2DAnd3D() {
        // initial 2D
        component.setImages(InGameImageRepository.TWO_D_STYLE);
        String url2d = component.imageViews.get(OwnResourcesComponent.ResourceType.BRICK)
                .getImage().getUrl();
        assertTrue(url2d.contains(Constants.BRICK_2D_PATH),
                "Sollte 2D-Pfad geladen haben");

        // dann 3D
        component.setImages(InGameImageRepository.THREE_D_STYLE);
        String url3d = component.imageViews.get(OwnResourcesComponent.ResourceType.BRICK)
                .getImage().getUrl();
        assertTrue(url3d.contains(Constants.BRICK_3D_PATH),
                "Sollte nach Umschalten 3D-Pfad laden");

        // und nochmal zurück zu 2D
        component.setImages(InGameImageRepository.TWO_D_STYLE);
        String url2dAgain = component.imageViews.get(OwnResourcesComponent.ResourceType.BRICK)
                .getImage().getUrl();
        assertTrue(url2dAgain.contains(Constants.BRICK_2D_PATH),
                "Sollte erneut 2D-Pfad laden");
    }
}
