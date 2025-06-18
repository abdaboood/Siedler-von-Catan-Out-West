package de.uniks.stp25.util;

public class TileConfig {
    public static final double ROAD_LENGTH_FACTOR = 1.0;
    public static final double ROAD_WIDTH_FACTOR = 0.9;  // Dein angepasster Wert
    public static final double BASE_HEX_RADIUS_PX = 40.0;
    public static final double BOARD_PADDING_FACTOR = 0.9;
    public static final double VISUAL_TILE_SCALE_FACTOR = 1.45;
    public static final double TOKEN_SIZE_FACTOR = 0.2;
    public static final double TOKEN_FONT_SIZE_BASE = 12.0;
    public static final String TOKEN_BACKGROUND_COLOR = "#F5DEB3";
    public static final double TOKEN_BORDER_WIDTH = 2.0;

    // ⭐ NEUE OFFSET-WERTE FÜR 3D-GEBÄUDE ⭐
    // X-Offset (negativ = nach links, positiv = nach rechts)
    public static final double SETTLEMENT_3D_OFFSET_X = -0.37;    // Settlement leicht nach links
    public static final double CITY_3D_OFFSET_X = -0.15;         // City etwas mehr nach links
    public static final double ROAD_3D_OFFSET_X = 0.0;           // Roads zentriert lassen

    // Y-Offset (negativ = nach oben, positiv = nach unten) - falls später benötigt
    public static final double SETTLEMENT_3D_OFFSET_Y = -0.1;
    public static final double CITY_3D_OFFSET_Y = 0.0;
    public static final double ROAD_3D_OFFSET_Y = 0.0;

    // 2D-Offsets (normalerweise 0, falls 2D auch Korrekturen braucht)
    public static final double SETTLEMENT_2D_OFFSET_X = 0.0;
    public static final double CITY_2D_OFFSET_X = 0.0;
    public static final double SETTLEMENT_2D_OFFSET_Y = 0.0;
    public static final double CITY_2D_OFFSET_Y = 0.0;

    public static final int EAST = 0;
    public static final int SOUTHEAST = 1;
    public static final int SOUTHWEST = 2;
    public static final int WEST = 3;
    public static final int NORTHWEST = 4;
    public static final int NORTHEAST = 5;
}
