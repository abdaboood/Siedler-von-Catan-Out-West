package de.uniks.stp25.util;

import de.uniks.stp25.Main;
import javafx.scene.image.Image;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Map;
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

    // rob and number tokens
    public static final String ROBBER = "robber";
    public static final String TOKEN = "token";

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
    public static final String VP_BACKGROUND_NAME = "VPBackground";
    public static final String VP_START_NAME = "VPStart";
    public static final String VP_ARROW_NAME = "VPArrow";
    public static final String VP_TARGET_NAME = "VPTarget";

    // banners
    public static final String FOUNDING_PHASE_BEGINS_BANNER_TYPE = "founding phase begins";
    public static final String FOUNDING_PHASE_OVER_BANNER_TYPE = "founding phase over";
    public static final String TURN_ORDER_SET_BANNER_TYPE = "turn order set";
    public static final String LONGEST_ROAD_WIN_BANNER_TYPE = "longest road winer";
    public static final String ROBBER_ACTIVATED_BANNER_TYPE = "rober activated";
    public static final String GAME_OVER_BANNER_TYPE = "game over";
    public static final String LARGEST_ARMY_TYPE = "largest army";

    // trading
    public static final String TRADE_BANNER_Name = "trade banner";
    public static final String DOMESTIC_BANNER_NAME = "domestic banner";
    public static final String ACCEPT_TRADE_STATUS_NAME = "accept trade status";
    public static final String DECLINE_TRADE_STATUS_NAME = "decline trade status";
    public static final String TRADE_STATUS_NAME = "trade status";

    // development cards
    public static final String KNIGHT_CARD_NAME = "knight";
    public static final String MONOPOLY_CARD_NAME = "monopoly";
    public static final String ROAD_BUILDING_CARD_NAME = "road-building";
    public static final String YEAR_OF_PLENTY_CARD_NAME = "year-of-plenty";
    public static final String MARKET_CARD_NAME = "victory-point";
    public static final String BUTTON_CARDS_NAME = "cards button";
    public static final String BUTTON_EXIT_NAME = "exit button";
    public static final String BUTTON_USE_CARD_NAME = "use card button";
    public static final String BUTTON_BUY_CARD_ACTIVE_NAME = "buy card button active";
    public static final String BUTTON_BUY_CARD_DEACTIVATED_NAME = "buy card button deactivated";
    public static final String DEV_CARDS_BACKGROUND_NAME = "dev cards background";
    public static final String NO_DEV_CARDS_BACKGROUND_NAME = "no dev cards background";

    // default
    public final Image DEFAULT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/question.png")).toString());

    // background
    private final Image TWO_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/boardBackground.png")).toString());
    private final Image THREE_D_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/boardBackground.png")).toString());

    // board background
    private final Image TWO_D_BOARD_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/playFieldBackground.png")).toString());
    private final Image THREE_D_BOARD_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/playFieldBackground.png")).toString());

    // info background
    public final Image infoBackground = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/helpInfo.png")).toString());
    // tile images
    public final Image TWO_D_DESERT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/desert.png")).toString());
    public final Image THREE_D_DESERT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/desert.png")).toString());
    public final Image TWO_D_FIELDS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/fields.png")).toString());
    public final Image THREE_D_FIELDS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/fields.png")).toString());
    public final Image TWO_D_FOREST = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/forest.png")).toString());
    public final Image THREE_D_FOREST = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/forest.png")).toString());
    public final Image TWO_D_HILLS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/hills.png")).toString());
    public final Image THREE_D_HILLS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/hills.png")).toString());
    public final Image TWO_D_MOUNTAINS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/mountains.png")).toString());
    public final Image THREE_D_MOUNTAINS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/mountains.png")).toString());
    public final Image TWO_D_PASTURE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/tiles/pasture.png")).toString());
    public final Image THREE_D_PASTURE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/tiles/pasture.png")).toString());

    // resource images
    public final Image TWO_D_BRICK = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/brick.png")).toString());
    public final Image THREE_D_BRICK = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/brick.png")).toString());
    public final Image TWO_D_GRAIN = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/grain.png")).toString());
    public final Image THREE_D_GRAIN = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/grain.png")).toString());
    public final Image TWO_D_LUMBER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/lumber.png")).toString());
    public final Image THREE_D_LUMBER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/lumber.png")).toString());
    public final Image TWO_D_ORE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/ore.png")).toString());
    public final Image THREE_D_ORE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/ore.png")).toString());
    public final Image TWO_D_WOOL = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/resources/wool.png")).toString());
    public final Image THREE_D_WOOL = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/resources/wool.png")).toString());

    // building images
    public final Image TWO_D_CITY = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/city.png")).toString());
    public final Image THREE_D_CITY = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/city.png")).toString());
    public final Image TWO_D_ROAD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/road.png")).toString());
    public final Image THREE_D_ROAD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/road.png")).toString());
    public final Image TWO_D_SETTLEMENT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/buildings/settlement.png")).toString());
    public final Image THREE_D_SETTLEMENT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/buildings/settlement.png")).toString());

    // banner images
    public final Image FOUNDING_PHASE_BEGINS_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/foundingPhaseBeginsBanner.png")).toString());
    public final Image FOUNDING_PHASE_OVER_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/foundingPhaseOverBanner.png")).toString());
    public final Image TURN_ORDER_SET_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/turnOrderSetBanner.png")).toString());
    public final Image LONGEST_ROAD_WIN_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/longestRoad/longestRoadBanner.png")).toString());
    public final Image ROBBER_ACTIVATED_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/R3_icons/backgroundPics/Banner1.png")).toString());
    public final Image GAME_OVER_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/gameOverScreen/gameOverBanner.png")).toString());
    public final Image LARGEST_ARMY_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/largestArmyBanner.png")).toString());

    // trading images
    public final Image TRADE_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/trading/trade_popup.jpg")).toString());
    public final Image DOMESTIC_BANNER = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/trading/tradeScreen.png")).toString());
    public final Image ACCEPT_TRADE_STATUS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/trading/done.png")).toString());
    public final Image DECLINE_TRADE_STATUS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/trading/decline.png")).toString());
    public final Image TRADE_STATUS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/trading/trade.png")).toString());

    // victory points images
    public final Image VP_START = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/victoryPoints/start.png")).toString());
    public final Image VP_ARROW = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/victoryPoints/arrow.png")).toString());
    public final Image VP_TARGET = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/victoryPoints/target.png")).toString());
    public final Image VP_Background = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/victoryPoints/background.png")).toString());

    // development card images
    public final Image KNIGHT_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/knight.jpg")).toString());
    public final Image MONOPOLY_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/monopoly.jpg")).toString());
    public final Image ROAD_BUILDING_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/roadBuilding.jpg")).toString());
    public final Image YEAR_OF_PLENTY_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/yearOfPlenty.jpg")).toString());
    public final Image MARKET_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/market.jpg")).toString());

    // development cards: button images
    public final Image BUTTON_CARDS = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/cardsButton.png")).toString());
    public final Image BUTTON_EXIT = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/exitButton.png")).toString());
    public final Image BUTTON_USE_CARD = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/use.jpg")).toString());
    public final Image BUTTON_BUY_CARD_ACTIVE = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/buyButtonActive.jpg")).toString());
    public final Image BUTTON_BUY_CARD_DEACTIVATED = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/buyButtonDeactivated.png")).toString());

    // development cards: background images
    public final Image RESOURCES_2D = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/resources_needed2D.png")).toString());
    public final Image RESOURCES_3D = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/resources_needed3D.png")).toString());
    public final Image DEV_CARDS_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/devCardsSrcreenBackground.png")).toString());
    public final Image NO_DEV_CARDS_BACKGROUND = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/noCardsBackground.png")).toString());

    // devCards
    public static final String MONOPOLY_BACKGROUND = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/devCards/hintergrund.png")).toString();
    public static final String YEAR_OF_PLENTY_BACKGROUND = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/YearOfPlentyBackground.png")).toString();
    public static final String PLUS_ICON = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/plus.png")).toString();
    public static final String MINUS_ICON = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/minus.png")).toString();
    public static final String TAKE = Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/devCards/take.jpg")).toString();
    // ########## CHANGED SECTION START ##########

    // REMOVED: Old 2D/3D differentiated number token images.
    /*
    private final Image TWO_D_TOKEN_2 = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/twoD/numberTokens/2.png")).toString());
    private final Image THREE_D_TOKEN_2 = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/threeD/numberTokens/2.png")).toString());
    // ... and so on for all other numbers
    */

    // ADDED: A single map to hold all number tokens. It's declared here and initialized in the constructor.
    private final Map<String, Image> numberTokenMap;

    // ########## CHANGED SECTION END ##########

    @Inject
    public InGameImageRepository() {
        // ########## CHANGED SECTION START ##########
        // ADDED: Initialization of the numberTokenMap.
        // This is done once when the Singleton is created.
        // The "threeD" part of the path has been removed as requested.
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
        // ########## CHANGED SECTION END ##########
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

    /**
     * Returns the board background image for the inGameScreen in the selected style
     *
     * @param style the style the image is supposed to be in. Supported inputs are found as static constants in this class
     * @return the requested image
     */
    public Image getBoard(String style) {

        switch (style) {
            case TWO_D_STYLE -> {
                return TWO_D_BOARD_BACKGROUND;
            }
            case THREE_D_STYLE -> {
                return THREE_D_BOARD_BACKGROUND;
            }
        }
        return DEFAULT;
    }

    public Image getVPImage(String name) {
        switch (name) {
            case VP_BACKGROUND_NAME -> {
                return VP_Background;
            }
            case VP_START_NAME -> {
                return VP_START;
            }
            case VP_ARROW_NAME -> {
                return VP_ARROW;
            }
            case VP_TARGET_NAME -> {
                return VP_TARGET;
            }
        }
        return DEFAULT;
    }

    public Image getBanner(String type) {
        switch (type) {
            case FOUNDING_PHASE_BEGINS_BANNER_TYPE -> {
                return FOUNDING_PHASE_BEGINS_BANNER;
            }
            case FOUNDING_PHASE_OVER_BANNER_TYPE -> {
                return FOUNDING_PHASE_OVER_BANNER;
            }
            case TURN_ORDER_SET_BANNER_TYPE -> {
                return TURN_ORDER_SET_BANNER;
            }
            case LONGEST_ROAD_WIN_BANNER_TYPE -> {
                return LONGEST_ROAD_WIN_BANNER;
            }
            case ROBBER_ACTIVATED_BANNER_TYPE -> {
                return ROBBER_ACTIVATED_BANNER;
            }
            case GAME_OVER_BANNER_TYPE -> {
                return GAME_OVER_BANNER;
            }
            case LARGEST_ARMY_TYPE -> {
                return LARGEST_ARMY_BANNER;
            }
        }
        return DEFAULT;
    }

    public Image getTradingImage(String name) {
        switch (name) {
            case TRADE_BANNER_Name -> {
                return TRADE_BANNER;
            }
            case TRADE_STATUS_NAME -> {
                return TRADE_STATUS;
            }
            case DOMESTIC_BANNER_NAME -> {
                return DOMESTIC_BANNER;
            }
            case ACCEPT_TRADE_STATUS_NAME -> {
                return ACCEPT_TRADE_STATUS;
            }
            case DECLINE_TRADE_STATUS_NAME -> {
                return DECLINE_TRADE_STATUS;
            }
        }
        return DEFAULT;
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
        switch (style) {
            case TWO_D_STYLE -> {
                return RESOURCES_2D;
            }
            case THREE_D_STYLE -> {
                return RESOURCES_3D;
            }
        }
        return DEFAULT;
    }

    public Image getDevCardsImages(String style) {
        switch (style) {
            case KNIGHT_CARD_NAME -> {
                return KNIGHT_CARD;
            }
            case MARKET_CARD_NAME -> {
                return MARKET_CARD;
            }
            case ROAD_BUILDING_CARD_NAME -> {
                return ROAD_BUILDING_CARD;
            }
            case YEAR_OF_PLENTY_CARD_NAME -> {
                return YEAR_OF_PLENTY_CARD;
            }
            case MONOPOLY_CARD_NAME -> {
                return MONOPOLY_CARD;
            }
            case BUTTON_CARDS_NAME -> {
                return BUTTON_CARDS;
            }
            case BUTTON_EXIT_NAME -> {
                return BUTTON_EXIT;
            }
            case BUTTON_USE_CARD_NAME -> {
                return BUTTON_USE_CARD;
            }
            case BUTTON_BUY_CARD_ACTIVE_NAME -> {
                return BUTTON_BUY_CARD_ACTIVE;
            }
            case BUTTON_BUY_CARD_DEACTIVATED_NAME -> {
                return BUTTON_BUY_CARD_DEACTIVATED;
            }
            case DEV_CARDS_BACKGROUND_NAME -> {
                return DEV_CARDS_BACKGROUND;
            }
            case NO_DEV_CARDS_BACKGROUND_NAME -> {
                return NO_DEV_CARDS_BACKGROUND;
            }
        }
        return DEFAULT;
    }
}
