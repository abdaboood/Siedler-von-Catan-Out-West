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

    // tiles (Strings match with server designation)
    public static final String DESERT_TILE = "desert";
    public static final String FIELDS_TILE = "fields";
    public static final String FOREST_TILE = "forest";
    public static final String HILLS_TILE = "hills";
    public static final String MOUNTAINS_TILE = "mountains";
    public static final String PASTURE_TILE = "pasture";

    // resources (Strings match with server designation)
    public static final String BRICK_RESOURCE = "brick";
    public static final String GRAIN_RESOURCE = "grain";
    public static final String LUMBER_RESOURCE = "lumber";
    public static final String ORE_RESOURCE = "ore";
    public static final String WOOL_RESOURCE = "wool";

    // buildings (Strings match with server designation)
    public static final String CITY_BUILDING = "city";
    public static final String ROAD_BUILDING = "road";
    public static final String SETTLEMENT_BUILDING = "settlement";

    // robber and number tokens
    public static final String ROBBER = "robber";
    public static final String TOKEN = "token";

    // default
    private final Image DEFAULT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/question.png")).toString());

    // background
    private final Image TWO_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/boardBackground.png")).toString());
    private final Image THREE_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/boardBackground.png")).toString());

    // tile images
    private final Image TWO_D_DESERT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/desert.png")).toString());
    private final Image THREE_D_DESERT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/desert.png")).toString());
    private final Image TWO_D_FIELDS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/fields.png")).toString());
    private final Image THREE_D_FIELDS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/fields.png")).toString());
    private final Image TWO_D_FOREST = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/forest.png")).toString());
    private final Image THREE_D_FOREST = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/forest.png")).toString());
    private final Image TWO_D_HILLS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/hills.png")).toString());
    private final Image THREE_D_HILLS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/hills.png")).toString());
    private final Image TWO_D_MOUNTAINS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/mountains.png")).toString());
    private final Image THREE_D_MOUNTAINS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/mountains.png")).toString());
    private final Image TWO_D_PASTURE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/pasture.png")).toString());
    private final Image THREE_D_PASTURE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/pasture.png")).toString());

    // resource images
    private final Image TWO_D_BRICK = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/brick.png")).toString());
    private final Image THREE_D_BRICK = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/brick.png")).toString());
    private final Image TWO_D_GRAIN = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/grain.png")).toString());
    private final Image THREE_D_GRAIN = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/grain.png")).toString());
    private final Image TWO_D_LUMBER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/lumber.png")).toString());
    private final Image THREE_D_LUMBER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/lumber.png")).toString());
    private final Image TWO_D_ORE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/ore.png")).toString());
    private final Image THREE_D_ORE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/ore.png")).toString());
    private final Image TWO_D_WOOL = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/wool.png")).toString());
    private final Image THREE_D_WOOL = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/wool.png")).toString());

    // building images
    private final Image TWO_D_CITY = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/city.png")).toString());
    private final Image THREE_D_CITY = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/city.png")).toString());
    private final Image TWO_D_ROAD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/road.png")).toString());
    private final Image THREE_D_ROAD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/road.png")).toString());
    private final Image TWO_D_SETTLEMENT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/settlement.png")).toString());
    private final Image THREE_D_SETTLEMENT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/settlement.png")).toString());

    @Inject
    public InGameImageRepository() {
    }

    /**
     * Returns the tile image of the selected type in the selected style
     *
     * @param type  the type of tile, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getTile(String type, String style) {
        switch (type) {
            case DESERT_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_DESERT;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_DESERT;
                    }
                }
            }
            case FIELDS_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_FIELDS;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_FIELDS;
                    }
                }
            }
            case FOREST_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_FOREST;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_FOREST;
                    }
                }
            }
            case HILLS_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_HILLS;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_HILLS;
                    }
                }
            }
            case MOUNTAINS_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_MOUNTAINS;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_MOUNTAINS;
                    }
                }
            }
            case PASTURE_TILE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_PASTURE;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_PASTURE;
                    }
                }
            }
        }
        return DEFAULT;
    }

    /**
     * Returns the building image of the selected type in the selected style
     *
     * @param type  the type of building, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getBuilding(String type, String style) {
        switch (type) {
            case CITY_BUILDING -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_CITY;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_CITY;
                    }
                }
            }
            case ROAD_BUILDING -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_ROAD;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_ROAD;
                    }
                }
            }
            case SETTLEMENT_BUILDING -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_SETTLEMENT;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_SETTLEMENT;
                    }
                }
            }
        }
        return DEFAULT;
    }

    /**
     * Returns the resource image of the selected type in the selected style
     *
     * @param type  the type of resource, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getResource(String type, String style) {
        switch (type) {
            case BRICK_RESOURCE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_BRICK;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_BRICK;
                    }
                }
            }
            case GRAIN_RESOURCE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_GRAIN;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_GRAIN;
                    }
                }
            }
            case LUMBER_RESOURCE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_LUMBER;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_LUMBER;
                    }
                }
            }
            case ORE_RESOURCE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_ORE;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_ORE;
                    }
                }
            }
            case WOOL_RESOURCE -> {
                switch (style) {
                    case TWO_D_STYLE -> {
                        return TWO_D_WOOL;
                    }
                    case THREE_D_STYLE -> {
                        return THREE_D_WOOL;
                    }
                }
            }
        }
        return DEFAULT;
    }

    /**
     * Returns the misc image of the selected type in the selected style
     *
     * @param type  the type of misc image, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
//    public Image getMiscImage(String type, String style) {
//        switch (type) {
//            case ROBBER -> {
//                switch (style) {
//                    case TWO_D_STYLE -> {
//                        return TWO_D_ROBBER;
//                    }
//                    case THREE_D_STYLE -> {
//                        return THREE_D_ROBBER;
//                    }
//                }
//            }
//            // Weitere misc images können hier hinzugefügt werden
//        }
//        return DEFAULT;
//    }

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

    public Image getMiscImage(String type, String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/" + type + ".png";
        try {
            return new Image(Objects.requireNonNull(Main.class.getResource(path)).toString());
        } catch (Exception e) {
            System.err.println("Could not load misc image: " + path);
            return DEFAULT;
        }
    }
}
