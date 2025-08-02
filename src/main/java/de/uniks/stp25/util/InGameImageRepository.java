package de.uniks.stp25.util;

import de.uniks.stp25.Main;
import javafx.scene.image.Image;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.lang.ref.SoftReference;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Singleton
public class InGameImageRepository {

    // ------ String key constants ------ //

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

    // robber
    public static final String ROBBER = "robber";

    // number tokens
    public static final String TOKEN_2 = "2";
    public static final String TOKEN_3 = "3";
    public static final String TOKEN_4 = "4";
    public static final String TOKEN_5 = "5";
    public static final String TOKEN_6 = "6";
    public static final String TOKEN_8 = "8";
    public static final String TOKEN_9 = "9";
    public static final String TOKEN_10 = "10";
    public static final String TOKEN_11 = "11";
    public static final String TOKEN_12 = "12";

    // victory points
    public static final String VP_BACKGROUND_NAME = "background";
    public static final String VP_START_NAME = "start";
    public static final String VP_ARROW_NAME = "arrow";
    public static final String VP_TARGET_NAME = "target";

    // banners
    public static final String FOUNDING_PHASE_BEGINS_BANNER_TYPE = "foundingPhaseBeginsBanner";
    public static final String FOUNDING_PHASE_OVER_BANNER_TYPE = "foundingPhaseOverBanner";
    public static final String TURN_ORDER_SET_BANNER_TYPE = "turnOrderSetBanner";
    public static final String LONGEST_ROAD_WIN_BANNER_TYPE = "longestRoadBanner";
    public static final String ROBBER_ACTIVATED_BANNER_TYPE = "sevenRolledBanner";
    public static final String GAME_OVER_BANNER_TYPE = "gameOverBanner";
    public static final String LARGEST_ARMY_TYPE = "largestArmyBanner";

    // trading
    public static final String TRADE_POPUP_NAME = "trade_popup";
    public static final String DOMESTIC_BANNER_NAME = "tradeScreen";
    public static final String ACCEPT_TRADE_STATUS_NAME = "done";
    public static final String DECLINE_TRADE_STATUS_NAME = "decline";
    public static final String TRADE_STATUS_NAME = "trade";

    // development cards
    public static final String KNIGHT_CARD_NAME = "knight";
    public static final String MONOPOLY_CARD_NAME = "monopoly";
    public static final String ROAD_BUILDING_CARD_NAME = "road-building";
    public static final String YEAR_OF_PLENTY_CARD_NAME = "year-of-plenty";
    public static final String MARKET_CARD_NAME = "victory-point";
    public static final String BUTTON_CARDS_NAME = "cardsButton";
    public static final String BUTTON_EXIT_NAME = "exitButton";
    public static final String BUTTON_USE_CARD_NAME = "use";
    public static final String BUTTON_BUY_CARD_ACTIVE_NAME = "buyButtonActive";
    public static final String BUTTON_BUY_CARD_DEACTIVATED_NAME = "buyButtonDeactivated";
    public static final String DEV_CARDS_BACKGROUND_NAME = "devCardsScreenBackground";
    public static final String NO_DEV_CARDS_BACKGROUND_NAME = "noCardsBackground";

    // ------ Image constants ------ //

    // default
    public final Image DEFAULT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/question.png")).toString());

    // info background
    public final Image INFO_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/helpInfo.png")).toString());

    // devCards
    public static final String MONOPOLY_BACKGROUND = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/devCards/hintergrund.png")).toString();
    public static final String YEAR_OF_PLENTY_BACKGROUND = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/YearOfPlentyBackground.png")).toString();
    public static final String PLUS_ICON = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/plus.png")).toString();
    public static final String MINUS_ICON = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/minus.png")).toString();
    public static final String TAKE = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/take.jpg")).toString();

    // ------ Map caches ------ //

    private final Map<String, SoftReference<Image>> IMAGE_CACHE = new HashMap<>();

    private final Map<String, Image> numberTokenMap;

    @Inject
    public InGameImageRepository() {
        // This is done once when the Singleton is created.
        numberTokenMap = Map.ofEntries(
                Map.entry(TOKEN_2, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/2.png")).toString())),
                Map.entry(TOKEN_3, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/3.png")).toString())),
                Map.entry(TOKEN_4, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/4.png")).toString())),
                Map.entry(TOKEN_5, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/5.png")).toString())),
                Map.entry(TOKEN_6, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/6.png")).toString())),
                Map.entry(TOKEN_8, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/8.png")).toString())),
                Map.entry(TOKEN_9, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/9.png")).toString())),
                Map.entry(TOKEN_10, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/10.png")).toString())),
                Map.entry(TOKEN_11, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/11.png")).toString())),
                Map.entry(TOKEN_12, new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/numberTokens/12.png")).toString()))
        );
    }

    /**
     * A helper method, that adds the requested to the IMAGE_CACHE or returns the DEFAULT if not able to load
     *
     * @param path the path of the image that shall be loaded. An example would be "/de/uniks/stp25/icons/question.png"
     * @return returns zhe loaded image or the DEFAULT if unable to load
     */
    private Image loadImage(String path) {
        Image img;
        URL url = Main.class.getResource(path);
        if (url == null) {
            // catch wrong paths with default
            System.err.println("WARN: Image not found at: " + path);
            img = DEFAULT;
        } else {
            // create new image and save it in cache
            img = new Image(url.toString());
            IMAGE_CACHE.put(path, new SoftReference<>(img));
        }
        return img;
    }

    /**
     * Returns the tile image of the selected type in the selected style
     *
     * @param type  the type of tile, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getTile(String type, String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/tiles/" + type + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    /**
     * Returns the building image of the selected type in the selected style
     *
     * @param type  the type of building, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getBuilding(String type, String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/buildings/" + type + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    /**
     * Returns the resource image of the selected type in the selected style
     *
     * @param type  the type of resource, that is requested. Supported inputs are found as static constants in this class.
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getResource(String type, String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/resources/" + type + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    /**
     * Returns the number token image of the selected number.
     *
     * @param tokenNumber the number on the token, that is requested. Supported inputs are found as static constants in this class.
     * @return the requested image
     */
    public Image getNumberToken(String tokenNumber) {
        // ########## CHANGED SECTION START ##########
        // REPLACED: The old switch statement is replaced by a much cleaner and more efficient map lookup.
        return numberTokenMap.getOrDefault(tokenNumber, DEFAULT);
        // ########## CHANGED SECTION END ##########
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

    /**
     * Returns the background image for the inGameScreen in the selected style
     *
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class
     * @return the requested image
     */
    public Image getBackground(String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/boardBackground.png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    /**
     * Returns the board background image for the inGameScreen in the selected style
     *
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class
     * @return the requested image
     */
    public Image getBoard(String style) {
        String path = "/de/uniks/stp25/icons/inGame/" + style + "/playFieldBackground.png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    public Image getVPImage(String name) {
        String path = "/de/uniks/stp25/icons/victoryPoints/" + name + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    public Image getBanner(String name) {
        String path = "/de/uniks/stp25/icons/inGame/banner/" + name + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    public Image getTradingImage(String name) {
        String path = "/de/uniks/stp25/icons/trading/" + name + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    public Image getDEFAULT() {
        return DEFAULT;
    }

    public Image updateHarborCache(Map<String, Image> cache, int side, String type) {
        String actualType = (type == null) ? "default" : type;
        String cacheKey = "harbor_" + side + "_" + actualType;
        return cache.computeIfAbsent(cacheKey, key -> {
            // Direkte Image-Erstellung (wie bei anderen Images im Projekt)
            String imagePath = "/de/uniks/stp25/icons/inGame/harbor/" + side + "_" + actualType + ".png";
            return new Image(Objects.requireNonNull(
                    Main.class.getResourceAsStream(imagePath)
            ));
        });
    }

    public Image getDevCardsScreenResourcesStyle(String style) {
        String path = "/de/uniks/stp25/icons/inGame/devCards/resources_needed_" + style + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }

    public Image getDevCardsImages(String name) {
        String path = "/de/uniks/stp25/icons/inGame/devCards/" + name + ".png";

        SoftReference<Image> ref = IMAGE_CACHE.get(path);
        Image img = (ref != null) ? ref.get() : null;

        if (img == null) {
            img = loadImage(path);
        }
        return img;
    }
}
