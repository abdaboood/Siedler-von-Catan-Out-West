package de.uniks.stp25.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TileConfig Tests")
public class TileConfigTest {

    @Nested
    @DisplayName("Road Configuration Tests")
    class RoadConfigurationTests {

        @Test
        @DisplayName("should have valid road length factor")
        void shouldHaveValidRoadLengthFactor() {
            // Assert
            assertEquals(1.0, TileConfig.ROAD_LENGTH_FACTOR);
            assertTrue(TileConfig.ROAD_LENGTH_FACTOR > 0);
        }

        @Test
        @DisplayName("should have valid road width factor")
        void shouldHaveValidRoadWidthFactor() {
            // Assert
            assertEquals(0.9, TileConfig.ROAD_WIDTH_FACTOR);
            assertTrue(TileConfig.ROAD_WIDTH_FACTOR > 0);
            assertTrue(TileConfig.ROAD_WIDTH_FACTOR <= 1.0);
        }
    }

    @Nested
    @DisplayName("Hex and Board Configuration Tests")
    class HexAndBoardConfigurationTests {

        @Test
        @DisplayName("should have valid base hex radius")
        void shouldHaveValidBaseHexRadius() {
            // Assert
            assertEquals(40.0, TileConfig.BASE_HEX_RADIUS_PX);
            assertTrue(TileConfig.BASE_HEX_RADIUS_PX > 0);
        }

        @Test
        @DisplayName("should have valid board padding factor")
        void shouldHaveValidBoardPaddingFactor() {
            // Assert
            assertEquals(0.9, TileConfig.BOARD_PADDING_FACTOR);
            assertTrue(TileConfig.BOARD_PADDING_FACTOR > 0);
            assertTrue(TileConfig.BOARD_PADDING_FACTOR <= 1.0);
        }

        @Test
        @DisplayName("should have valid visual tile scale factor")
        void shouldHaveValidVisualTileScaleFactor() {
            // Assert
            assertEquals(1.45, TileConfig.VISUAL_TILE_SCALE_FACTOR);
            assertTrue(TileConfig.VISUAL_TILE_SCALE_FACTOR > 0);
        }
    }

    @Nested
    @DisplayName("Token Configuration Tests")
    class TokenConfigurationTests {

        @Test
        @DisplayName("should have valid token size factor")
        void shouldHaveValidTokenSizeFactor() {
            // Assert
            assertEquals(0.2, TileConfig.TOKEN_SIZE_FACTOR);
            assertTrue(TileConfig.TOKEN_SIZE_FACTOR > 0);
            assertTrue(TileConfig.TOKEN_SIZE_FACTOR <= 1.0);
        }

        @Test
        @DisplayName("should have valid token font size base")
        void shouldHaveValidTokenFontSizeBase() {
            // Assert
            assertEquals(12.0, TileConfig.TOKEN_FONT_SIZE_BASE);
            assertTrue(TileConfig.TOKEN_FONT_SIZE_BASE > 0);
        }

        @Test
        @DisplayName("should have valid token background color")
        void shouldHaveValidTokenBackgroundColor() {
            // Assert
            assertEquals("#F5DEB3", TileConfig.TOKEN_BACKGROUND_COLOR);
            assertNotNull(TileConfig.TOKEN_BACKGROUND_COLOR);
            assertTrue(TileConfig.TOKEN_BACKGROUND_COLOR.startsWith("#"));
            assertEquals(7, TileConfig.TOKEN_BACKGROUND_COLOR.length()); // #RRGGBB format
        }

        @Test
        @DisplayName("should have valid token border width")
        void shouldHaveValidTokenBorderWidth() {
            // Assert
            assertEquals(2.0, TileConfig.TOKEN_BORDER_WIDTH);
            assertTrue(TileConfig.TOKEN_BORDER_WIDTH > 0);
        }
    }

    @Nested
    @DisplayName("3D Building Offset Tests")
    class ThreeDOffsetTests {

        @Nested
        @DisplayName("Settlement 3D Offset Tests")
        class Settlement3DOffsetTests {

            @Test
            @DisplayName("should have valid settlement 3D X offset")
            void shouldHaveValidSettlement3DXOffset() {
                // Assert
                assertEquals(0.0, TileConfig.SETTLEMENT_3D_OFFSET_X);
            }

            @Test
            @DisplayName("should have valid settlement 3D Y offset")
            void shouldHaveValidSettlement3DYOffset() {
                // Assert
                assertEquals(-0.1, TileConfig.SETTLEMENT_3D_OFFSET_Y);
            }
        }

        @Nested
        @DisplayName("City 3D Offset Tests")
        class City3DOffsetTests {

            @Test
            @DisplayName("should have valid city 3D X offset")
            void shouldHaveValidCity3DXOffset() {
                // Assert
                assertEquals(-0.15, TileConfig.CITY_3D_OFFSET_X);
                assertTrue(TileConfig.CITY_3D_OFFSET_X < 0); // City moves left
            }

            @Test
            @DisplayName("should have valid city 3D Y offset")
            void shouldHaveValidCity3DYOffset() {
                // Assert
                assertEquals(0.0, TileConfig.CITY_3D_OFFSET_Y);
            }
        }

        @Nested
        @DisplayName("Road 3D Offset Tests")
        class Road3DOffsetTests {

            @Test
            @DisplayName("should have valid road 3D X offset")
            void shouldHaveValidRoad3DXOffset() {
                // Assert
                assertEquals(0.0, TileConfig.ROAD_3D_OFFSET_X);
            }

            @Test
            @DisplayName("should have valid road 3D Y offset")
            void shouldHaveValidRoad3DYOffset() {
                // Assert
                assertEquals(0.0, TileConfig.ROAD_3D_OFFSET_Y);
            }
        }

        @Test
        @DisplayName("should have city offset more to the left than settlement")
        void shouldHaveCityOffsetMoreToTheLeftThanSettlement() {
            // Assert - City should be further left than settlement
            assertTrue(TileConfig.CITY_3D_OFFSET_X < TileConfig.SETTLEMENT_3D_OFFSET_X);
        }

        @Test
        @DisplayName("should have road centered horizontally like settlement")
        void shouldHaveRoadCenteredHorizontallyLikeSettlement() {
            // Assert - Both road and settlement should be centered (0.0)
            assertEquals(TileConfig.ROAD_3D_OFFSET_X, TileConfig.SETTLEMENT_3D_OFFSET_X);
        }
    }

    @Nested
    @DisplayName("2D Building Offset Tests")
    class TwoDOffsetTests {

        @Nested
        @DisplayName("Settlement 2D Offset Tests")
        class Settlement2DOffsetTests {

            @Test
            @DisplayName("should have valid settlement 2D X offset")
            void shouldHaveValidSettlement2DXOffset() {
                // Assert
                assertEquals(0.0, TileConfig.SETTLEMENT_2D_OFFSET_X);
            }

            @Test
            @DisplayName("should have valid settlement 2D Y offset")
            void shouldHaveValidSettlement2DYOffset() {
                // Assert
                assertEquals(0.0, TileConfig.SETTLEMENT_2D_OFFSET_Y);
            }
        }

        @Nested
        @DisplayName("City 2D Offset Tests")
        class City2DOffsetTests {

            @Test
            @DisplayName("should have valid city 2D X offset")
            void shouldHaveValidCity2DXOffset() {
                // Assert
                assertEquals(0.0, TileConfig.CITY_2D_OFFSET_X);
            }

            @Test
            @DisplayName("should have valid city 2D Y offset")
            void shouldHaveValidCity2DYOffset() {
                // Assert
                assertEquals(0.0, TileConfig.CITY_2D_OFFSET_Y);
            }
        }

        @Test
        @DisplayName("should have all 2D offsets as zero")
        void shouldHaveAll2DOffsetsAsZero() {
            // Assert - All 2D offsets should be 0.0 (no adjustments for 2D)
            assertEquals(0.0, TileConfig.SETTLEMENT_2D_OFFSET_X);
            assertEquals(0.0, TileConfig.SETTLEMENT_2D_OFFSET_Y);
            assertEquals(0.0, TileConfig.CITY_2D_OFFSET_X);
            assertEquals(0.0, TileConfig.CITY_2D_OFFSET_Y);
        }
    }

    @Nested
    @DisplayName("Direction Constants Tests")
    class DirectionConstantsTests {

        @Test
        @DisplayName("should have valid east direction")
        void shouldHaveValidEastDirection() {
            // Assert
            assertEquals(0, TileConfig.EAST);
        }

        @Test
        @DisplayName("should have valid southeast direction")
        void shouldHaveValidSoutheastDirection() {
            // Assert
            assertEquals(1, TileConfig.SOUTHEAST);
        }

        @Test
        @DisplayName("should have valid southwest direction")
        void shouldHaveValidSouthwestDirection() {
            // Assert
            assertEquals(2, TileConfig.SOUTHWEST);
        }

        @Test
        @DisplayName("should have valid west direction")
        void shouldHaveValidWestDirection() {
            // Assert
            assertEquals(3, TileConfig.WEST);
        }

        @Test
        @DisplayName("should have valid northwest direction")
        void shouldHaveValidNorthwestDirection() {
            // Assert
            assertEquals(4, TileConfig.NORTHWEST);
        }

        @Test
        @DisplayName("should have valid northeast direction")
        void shouldHaveValidNortheastDirection() {
            // Assert
            assertEquals(5, TileConfig.NORTHEAST);
        }

        @Test
        @DisplayName("should have sequential direction values")
        void shouldHaveSequentialDirectionValues() {
            // Assert - Directions should be sequential from 0-5
            assertEquals(0, TileConfig.EAST);
            assertEquals(1, TileConfig.SOUTHEAST);
            assertEquals(2, TileConfig.SOUTHWEST);
            assertEquals(3, TileConfig.WEST);
            assertEquals(4, TileConfig.NORTHWEST);
            assertEquals(5, TileConfig.NORTHEAST);
        }

        @Test
        @DisplayName("should have all directions in valid range")
        void shouldHaveAllDirectionsInValidRange() {
            // Assert - All directions should be between 0-5 (hexagon has 6 sides)
            assertTrue(TileConfig.EAST >= 0 && TileConfig.EAST <= 5);
            assertTrue(TileConfig.SOUTHEAST >= 0 && TileConfig.SOUTHEAST <= 5);
            assertTrue(TileConfig.SOUTHWEST >= 0 && TileConfig.SOUTHWEST <= 5);
            assertTrue(TileConfig.WEST >= 0 && TileConfig.WEST <= 5);
            assertTrue(TileConfig.NORTHWEST >= 0 && TileConfig.NORTHWEST <= 5);
            assertTrue(TileConfig.NORTHEAST >= 0 && TileConfig.NORTHEAST <= 5);
        }

        @Test
        @DisplayName("should have opposite directions correctly paired")
        void shouldHaveOppositeDirectionsCorrectlyPaired() {
            // Assert - Opposite directions should differ by 3
            assertEquals(3, Math.abs(TileConfig.EAST - TileConfig.WEST));
            assertEquals(3, Math.abs(TileConfig.SOUTHEAST - TileConfig.NORTHWEST));
            assertEquals(3, Math.abs(TileConfig.SOUTHWEST - TileConfig.NORTHEAST));
        }
    }

    @Nested
    @DisplayName("Configuration Consistency Tests")
    class ConfigurationConsistencyTests {

        @Test
        @DisplayName("should have reasonable scale factors")
        void shouldHaveReasonableScaleFactors() {
            // Assert - Scale factors should be reasonable for UI
            assertTrue(TileConfig.VISUAL_TILE_SCALE_FACTOR > 1.0); // Should enlarge tiles
            assertTrue(TileConfig.BOARD_PADDING_FACTOR < 1.0); // Should leave padding
            assertTrue(TileConfig.TOKEN_SIZE_FACTOR < 0.5); // Tokens should be small relative to tiles
        }

        @Test
        @DisplayName("should have consistent 3D vs 2D offset philosophy")
        void shouldHaveConsistent3DVs2DOffsetPhilosophy() {
            // Assert - 3D has adjustments, 2D is mostly centered
            assertNotEquals(0.0, TileConfig.CITY_3D_OFFSET_X); // 3D has city adjustment
            assertEquals(0.0, TileConfig.CITY_2D_OFFSET_X); // 2D is centered

            assertNotEquals(0.0, TileConfig.SETTLEMENT_3D_OFFSET_Y); // 3D has settlement adjustment
            assertEquals(0.0, TileConfig.SETTLEMENT_2D_OFFSET_Y); // 2D is centered
        }

        @Test
        @DisplayName("should have logical building size progression")
        void shouldHaveLogicalBuildingSizeProgression() {
            // Assert - City should have more pronounced offset than settlement (bigger building)
            assertTrue(Math.abs(TileConfig.CITY_3D_OFFSET_X) > Math.abs(TileConfig.SETTLEMENT_3D_OFFSET_X));
        }

        @Test
        @DisplayName("should have valid color format")
        void shouldHaveValidColorFormat() {
            // Assert - Color should be valid hex format
            String color = TileConfig.TOKEN_BACKGROUND_COLOR;
            assertNotNull(color);
            assertTrue(color.matches("^#[0-9A-Fa-f]{6}$")); // Hex color pattern
        }

        @Test
        @DisplayName("should have positive physical measurements")
        void shouldHavePositivePhysicalMeasurements() {
            // Assert - All physical measurements should be positive
            assertTrue(TileConfig.BASE_HEX_RADIUS_PX > 0);
            assertTrue(TileConfig.TOKEN_FONT_SIZE_BASE > 0);
            assertTrue(TileConfig.TOKEN_BORDER_WIDTH > 0);
            assertTrue(TileConfig.ROAD_LENGTH_FACTOR > 0);
            assertTrue(TileConfig.ROAD_WIDTH_FACTOR > 0);
        }
    }

    @Nested
    @DisplayName("Mathematical Relationship Tests")
    class MathematicalRelationshipTests {

        @Test
        @DisplayName("should have token size proportional to hex size")
        void shouldHaveTokenSizeProportionalToHexSize() {
            // Calculate token size based on config
            double tokenSize = TileConfig.BASE_HEX_RADIUS_PX * 2 * TileConfig.TOKEN_SIZE_FACTOR;

            // Assert - Token should be reasonable size
            assertTrue(tokenSize > 0);
            assertTrue(tokenSize < TileConfig.BASE_HEX_RADIUS_PX); // Token smaller than hex radius
        }

        @Test
        @DisplayName("should have board padding leave visible border")
        void shouldHaveBoardPaddingLeaveVisibleBorder() {
            // Assert - Padding factor should leave at least 5% border
            assertTrue(TileConfig.BOARD_PADDING_FACTOR <= 0.95);
            assertTrue(TileConfig.BOARD_PADDING_FACTOR >= 0.5); // But not too small
        }

        @Test
        @DisplayName("should have road width smaller than length")
        void shouldHaveRoadWidthSmallerThanLength() {
            // Assert - Road width should be less than or equal to length for visual appeal
            assertTrue(TileConfig.ROAD_WIDTH_FACTOR <= TileConfig.ROAD_LENGTH_FACTOR);
        }

        @Test
        @DisplayName("should have visual scale enhance tile visibility")
        void shouldHaveVisualScaleEnhanceTileVisibility() {
            // Assert - Visual scale should make tiles bigger for better visibility
            assertTrue(TileConfig.VISUAL_TILE_SCALE_FACTOR > 1.0);
            assertTrue(TileConfig.VISUAL_TILE_SCALE_FACTOR < 3.0); // But not ridiculously big
        }
    }
}