package de.uniks.stp25.hex;

import de.uniks.stp25.hex.record.BoundingBox;
import de.uniks.stp25.hex.record.Dimension;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.hex.record.LayoutParameters;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Hex Package Tests")
public class HexPackageTest {

    @Nested
    @DisplayName("Hex Class Tests")
    class HexTests {

        @Test
        @DisplayName("Constructor - Valid coordinates")
        void testValidConstructor() {
            // Arrange & Act
            Hex hex = new Hex(1, -1, 0);

            // Assert
            assertEquals(1, hex.q);
            assertEquals(-1, hex.r);
            assertEquals(0, hex.s);
        }

        @Test
        @DisplayName("Constructor - Origin coordinates")
        void testOriginConstructor() {
            // Arrange & Act
            Hex hex = new Hex(0, 0, 0);

            // Assert
            assertEquals(0, hex.q);
            assertEquals(0, hex.r);
            assertEquals(0, hex.s);
        }

        @Test
        @DisplayName("Constructor - Invalid coordinates should throw exception")
        void testInvalidConstructor() {
            // Arrange, Act & Assert
            assertThrows(IllegalArgumentException.class, () -> new Hex(1, 1, 1));
            assertThrows(IllegalArgumentException.class, () -> new Hex(2, 0, 0));
            assertThrows(IllegalArgumentException.class, () -> new Hex(0, 2, 0));
        }

        @Test
        @DisplayName("Add operation - from redblobgames")
        void testHexAdd() {
            // Arrange
            Hex a = new Hex(1, -3, 2);
            Hex b = new Hex(3, -7, 4);
            Hex expected = new Hex(4, -10, 6);

            // Act
            Hex result = a.add(b);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Subtract operation - from redblobgames")
        void testHexSubtract() {
            // Arrange
            Hex a = new Hex(1, -3, 2);
            Hex b = new Hex(3, -7, 4);
            Hex expected = new Hex(-2, 4, -2);

            // Act
            Hex result = a.subtract(b);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Direction - adapted to your implementation")
        void testHexDirection() {
            // Arrange - direction 2 in your implementation
            Hex expected = new Hex(-1, 1, 0);

            // Act
            Hex result = Hex.direction(2);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Direction - all 6 directions (your implementation)")
        void testAllDirections() {
            // Arrange - your actual directions array
            Hex[] expectedDirections = {
                    new Hex(1, 0, -1),   // 0: EAST
                    new Hex(0, 1, -1),   // 1: SOUTHEAST
                    new Hex(-1, 1, 0),   // 2: SOUTHWEST
                    new Hex(-1, 0, 1),   // 3: WEST
                    new Hex(0, -1, 1),   // 4: NORTHWEST
                    new Hex(1, -1, 0)    // 5: NORTHEAST
            };

            // Act & Assert
            for (int i = 0; i < 6; i++) {
                Hex result = Hex.direction(i);
                assertEquals(expectedDirections[i], result, "Direction " + i + " incorrect");
            }
        }

        @Test
        @DisplayName("Neighbor - adapted to your implementation")
        void testHexNeighbor() {
            // Arrange - using your direction 2 = (-1, 1, 0)
            Hex start = new Hex(1, -2, 1);
            Hex expected = new Hex(0, -1, 1);  // start + direction(2)

            // Act
            Hex result = start.neighbor(2);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Distance - from redblobgames")
        void testHexDistance() {
            // Arrange
            Hex a = new Hex(3, -7, 4);
            Hex b = new Hex(0, 0, 0);
            int expected = 7;

            // Act
            int result = a.distance(b);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Distance - same hex")
        void testDistanceSameHex() {
            // Arrange
            Hex hex = new Hex(2, -1, -1);

            // Act
            int result = hex.distance(hex);

            // Assert
            assertEquals(0, result);
        }

        @Test
        @DisplayName("Length - distance to origin")
        void testHexLength() {
            // Arrange
            Hex hex = new Hex(3, -7, 4);
            int expected = 7;

            // Act
            int result = hex.length();

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Equals - same coordinates")
        void testHexEquals() {
            // Arrange
            Hex a = new Hex(1, -1, 0);
            Hex b = new Hex(1, -1, 0);

            // Act & Assert
            assertEquals(a, b);
            assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        @DisplayName("Equals - different coordinates")
        void testHexNotEquals() {
            // Arrange
            Hex a = new Hex(1, -1, 0);
            Hex b = new Hex(2, -1, -1);

            // Act & Assert
            assertNotEquals(a, b);
        }

        @Test
        @DisplayName("Rotation Right - from redblobgames")
        void testHexRotateRight() {
            // Arrange
            Hex hex = new Hex(1, -3, 2);
            Hex expected = new Hex(3, -2, -1);

            // Act
            Hex result = hex.rotateRight();

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("Rotation Left - from redblobgames")
        void testHexRotateLeft() {
            // Arrange
            Hex hex = new Hex(1, -3, 2);
            Hex expected = new Hex(-2, -1, 3);

            // Act
            Hex result = hex.rotateLeft();

            // Assert
            assertEquals(expected, result);
        }
    }

    @Nested
    @DisplayName("Point Class Tests")
    class PointTests {

        @Test
        @DisplayName("Constructor - positive coordinates")
        void testPointConstructor() {
            // Arrange & Act
            Point point = new Point(10.5, 20.3);

            // Assert
            assertEquals(10.5, point.x, 0.001);
            assertEquals(20.3, point.y, 0.001);
        }

        @Test
        @DisplayName("Constructor - zero coordinates")
        void testPointZeroConstructor() {
            // Arrange & Act
            Point point = new Point(0.0, 0.0);

            // Assert
            assertEquals(0.0, point.x);
            assertEquals(0.0, point.y);
        }

        @Test
        @DisplayName("Constructor - negative coordinates")
        void testPointNegativeConstructor() {
            // Arrange & Act
            Point point = new Point(-5.5, -10.2);

            // Assert
            assertEquals(-5.5, point.x, 0.001);
            assertEquals(-10.2, point.y, 0.001);
        }

        @Test
        @DisplayName("Getters work correctly")
        void testPointGetters() {
            // Arrange
            Point point = new Point(15.7, 25.9);

            // Act & Assert
            assertEquals(15.7, point.getX(), 0.001);
            assertEquals(25.9, point.getY(), 0.001);
        }

        @Test
        @DisplayName("ToString returns readable format")
        void testPointToString() {
            // Arrange
            Point point = new Point(10.0, 20.0);

            // Act
            String result = point.toString();

            // Assert
            assertTrue(result.contains("10.0"));
            assertTrue(result.contains("20.0"));
        }
    }

    @Nested
    @DisplayName("Layout Class Tests")
    class LayoutTests {

        @Test
        @DisplayName("hexToPixel - basic conversion")
        void testHexToPixel() {
            // Arrange
            Layout layout = new Layout(Layout.pointy, new Point(10.0, 10.0), new Point(0.0, 0.0));
            Hex hex = new Hex(1, 0, -1);

            // Act
            Point result = layout.hexToPixel(hex);

            // Assert
            assertNotNull(result);
            assertTrue(result.x != 0 || result.y != 0); // Should not be origin
        }

        @Test
        @DisplayName("hexToPixel - origin hex")
        void testHexToPixelOrigin() {
            // Arrange
            Layout layout = new Layout(Layout.pointy, new Point(10.0, 10.0), new Point(50.0, 50.0));
            Hex hex = new Hex(0, 0, 0);

            // Act
            Point result = layout.hexToPixel(hex);

            // Assert
            assertEquals(50.0, result.x, 0.001);
            assertEquals(50.0, result.y, 0.001);
        }

        @Test
        @DisplayName("Roundtrip conversion - pointy orientation")
        void testLayoutRoundtripPointy() {
            // Arrange
            Hex original = new Hex(3, 4, -7);
            Layout layout = new Layout(Layout.pointy, new Point(10.0, 15.0), new Point(35.0, 71.0));

            // Act
            Point pixel = layout.hexToPixel(original);
            Hex roundtrip = layout.pixelToHexRounded(pixel);

            // Assert
            assertEquals(original, roundtrip);
        }

        @Test
        @DisplayName("Roundtrip conversion - flat orientation")
        void testLayoutRoundtripFlat() {
            // Arrange
            Hex original = new Hex(3, 4, -7);
            Layout layout = new Layout(Layout.flat, new Point(10.0, 15.0), new Point(35.0, 71.0));

            // Act
            Point pixel = layout.hexToPixel(original);
            Hex roundtrip = layout.pixelToHexRounded(pixel);

            // Assert
            assertEquals(original, roundtrip);
        }

        @Test
        @DisplayName("Roundtrip - multiple hex coordinates")
        void testLayoutRoundtripMultiple() {
            // Arrange
            Layout layout = new Layout(Layout.pointy, new Point(20.0, 20.0), new Point(100.0, 100.0));
            Hex[] testHexes = {
                    new Hex(0, 0, 0),
                    new Hex(1, 0, -1),
                    new Hex(-1, 1, 0),
                    new Hex(2, -3, 1),
                    new Hex(-5, 2, 3)
            };

            // Act & Assert
            for (Hex original : testHexes) {
                Point pixel = layout.hexToPixel(original);
                Hex roundtrip = layout.pixelToHexRounded(pixel);
                assertEquals(original, roundtrip, "Roundtrip failed for " + original);
            }
        }

        @Test
        @DisplayName("polygonCorners - returns 6 corners")
        void testPolygonCorners() {
            // Arrange
            Layout layout = new Layout(Layout.pointy, new Point(10.0, 10.0), new Point(0.0, 0.0));
            Hex hex = new Hex(0, 0, 0);

            // Act
            ArrayList<Point> corners = layout.polygonCorners(hex);

            // Assert
            assertEquals(6, corners.size());
            assertNotNull(corners.get(0));
            assertNotNull(corners.get(5));
        }
    }

    @Nested
    @DisplayName("Record Classes Tests")
    class RecordTests {

        @Test
        @DisplayName("BoundingBox record")
        void testBoundingBoxRecord() {
            // Arrange & Act
            BoundingBox box = new BoundingBox(10.0, 20.0, 100.0, 200.0);

            // Assert
            assertEquals(10.0, box.minX());
            assertEquals(20.0, box.minY());
            assertEquals(100.0, box.width());
            assertEquals(200.0, box.height());
        }

        @Test
        @DisplayName("Dimension record")
        void testDimensionRecord() {
            // Arrange & Act
            Dimension dim = new Dimension(800.0, 600.0);

            // Assert
            assertEquals(800.0, dim.width());
            assertEquals(600.0, dim.height());
        }

        @Test
        @DisplayName("HexSidePair record")
        void testHexSidePairRecord() {
            // Arrange
            Hex hex = new Hex(1, -1, 0);

            // Act
            HexSidePair pair = new HexSidePair(hex, 3);

            // Assert
            assertEquals(hex, pair.hex());
            assertEquals(3, pair.side());
        }

        @Test
        @DisplayName("LayoutParameters record")
        void testLayoutParametersRecord() {
            // Arrange & Act
            LayoutParameters params = new LayoutParameters(1.5, 100.0, 200.0);

            // Assert
            assertEquals(1.5, params.scale());
            assertEquals(100.0, params.offsetX());
            assertEquals(200.0, params.offsetY());
        }
    }
}