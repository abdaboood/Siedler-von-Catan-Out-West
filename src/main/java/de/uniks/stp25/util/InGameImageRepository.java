package de.uniks.stp25.util;

import de.uniks.stp25.Main;
import javafx.scene.image.Image;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Objects;

@Singleton
public class InGameImageRepository {

    // style
    public static final String TWO_D_STYLE = "twoD";
    public static final String THREE_D_STYLE = "threeD";

    // tiles


    // resources


    // buildings


    private final Image DEFAULT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/question.png")).toString())
    private final Image TWO_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/boardBackground.png")).toString());
    private final Image THREE_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/boardBackground.png")).toString());

    // TODO Initialize Images

    @Inject
    public InGameImageRepository() {}

    public Image getTile(String type, String style) {
        // TODO Return fitting image
        return DEFAULT;
    }
    public Image getBuilding(String type, String style) {
        // TODO Return fitting image
        return DEFAULT;
    }
    public Image getResource(String type, String style) {
        // TODO Return fitting image
        return DEFAULT;
    }

    /**
     * Returns the background image for the inGameScreen in the selected style
     *
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class
     * @return the requested image
     */
    public Image getBackground(String style) {

        switch (style) {
            case TWO_D_STYLE -> {
                return TWO_D_BACKGROUND;
            }
            case THREE_D_STYLE -> {
                return THREE_D_BACKGROUND;
            }
        }
        return DEFAULT;
    }
}
