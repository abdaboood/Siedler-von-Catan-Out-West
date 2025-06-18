package de.uniks.stp25.model;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameBoardModel Tests")
public class GameBoardModelTest {

    private GameBoardModel model;

    @Mock
    private MapDto mockMapDto;

    @Mock
    private TileDto mockTileDto1;

    @Mock
    private TileDto mockTileDto2;

    @Mock
    private BuildingDto mockBuildingDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        model = new GameBoardModel();
    }

    @Nested
    @DisplayName("Initialization Tests")
    class InitializationTests {

        @Test
        @DisplayName("Initialize with valid MapDto - sets tiles correctly")
        void testInitializeBoard_WithValidMapDto_SetsTilesCorrectly() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("forest");

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(0.0);
            when(mockTileDto2.z()).thenReturn(0.0);
            when(mockTileDto2.type()).thenReturn("hills");

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockTileDto2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            List<BuildingDto> buildings = Collections.emptyList();

            // Act
            model.initializeBoard(mockMapDto, buildings);

            // Assert
            Map<Hex, TileDto> result = model.getTilesByHexCoords();
            assertEquals(2, result.size());

            Hex hex1 = new Hex(1, -1, 0);
            Hex hex2 = new Hex(0, 0, 0);
            assertTrue(result.containsKey(hex1));
            assertTrue(result.containsKey(hex2));
            assertEquals(mockTileDto1, result.get(hex1));
            assertEquals(mockTileDto2, result.get(hex2));
        }

        @Test
        @DisplayName("Initialize with null MapDto - creates empty board")
        void testInitializeBoard_WithNullMapDto_CreatesEmptyBoard() {
            // Arrange
            List<BuildingDto> buildings = Collections.emptyList();

            // Act
            model.initializeBoard(null, buildings);

            // Assert
            assertTrue(model.getTilesByHexCoords().isEmpty());
            assertTrue(model.getSettlementsByVertexId().isEmpty());
            assertTrue(model.getRoadsByEdgeId().isEmpty());
        }

        @Test
        @DisplayName("Initialize with empty tiles list - creates empty board")
        void testInitializeBoard_WithEmptyTiles_CreatesEmptyBoard() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());
            List<BuildingDto> buildings = Collections.emptyList();

            // Act
            model.initializeBoard(mockMapDto, buildings);

            // Assert
            assertTrue(model.getTilesByHexCoords().isEmpty());
        }

        @Test
        @DisplayName("Initialize with null tiles list - handles gracefully")
        void testInitializeBoard_WithNullTiles_HandlesGracefully() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(null);
            List<BuildingDto> buildings = Collections.emptyList();

            // Act & Assert - should not throw exception
            assertDoesNotThrow(() -> model.initializeBoard(mockMapDto, buildings));
            assertTrue(model.getTilesByHexCoords().isEmpty());
        }

        @Test
        @DisplayName("Initialize clears existing data")
        void testInitializeBoard_ClearsExistingData() {
            // Arrange - first initialization
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("forest");

            List<TileDto> firstTiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(firstTiles);
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Verify first initialization worked
            assertEquals(1, model.getTilesByHexCoords().size());

            // Arrange - second initialization with empty data
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - old data should be cleared
            assertTrue(model.getTilesByHexCoords().isEmpty());
        }
    }

    @Nested
    @DisplayName("Data Management Tests")
    class DataManagementTests {

        @Test
        @DisplayName("Tiles are stored with correct Hex coordinates")
        void testTilesStoredWithCorrectHexCoordinates() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(2.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(-1.0);
            when(mockTileDto1.type()).thenReturn("wheat");

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert
            Hex expectedHex = new Hex(2, -1, -1);
            Map<Hex, TileDto> result = model.getTilesByHexCoords();
            assertTrue(result.containsKey(expectedHex));
            assertEquals(mockTileDto1, result.get(expectedHex));
        }

        @Test
        @DisplayName("Multiple tiles with same coordinates - last one wins")
        void testMultipleTilesSameCoordinates_LastOneWins() {
            // Arrange
            TileDto mockTileDto2 = mock(TileDto.class);

            when(mockTileDto1.x()).thenReturn(0.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("forest");

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(0.0);
            when(mockTileDto2.z()).thenReturn(0.0);
            when(mockTileDto2.type()).thenReturn("hills");

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockTileDto2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert
            Hex hex = new Hex(0, 0, 0);
            Map<Hex, TileDto> result = model.getTilesByHexCoords();
            assertEquals(1, result.size());
            assertEquals(mockTileDto2, result.get(hex)); // Last one should win
        }

        @Test
        @DisplayName("Buildings collections are initialized as empty")
        void testBuildingsCollectionsInitializedEmpty() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert
            assertTrue(model.getSettlementsByVertexId().isEmpty());
            assertTrue(model.getRoadsByEdgeId().isEmpty());
        }
    }

    @Nested
    @DisplayName("Robber Tests")
    class RobberTests {

        @Test
        @DisplayName("Robber placed on desert tile")
        void testRobber_PlacedOnDesertTile() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(-1.0);
            when(mockTileDto1.type()).thenReturn("desert");

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(0.0);
            when(mockTileDto2.z()).thenReturn(0.0);
            when(mockTileDto2.type()).thenReturn("forest");

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockTileDto2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert
            Hex expectedRobberPosition = new Hex(1, 0, -1);
            assertEquals(expectedRobberPosition, model.getRobberPosition());
        }

        @Test
        @DisplayName("Robber is null when no desert found")
        void testRobber_NullWhenNoDesert() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(-1.0);
            when(mockTileDto1.type()).thenReturn("forest");

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(1.0);
            when(mockTileDto2.z()).thenReturn(-1.0);
            when(mockTileDto2.type()).thenReturn("hills");

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockTileDto2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - your implementation leaves robber as null when no desert
            assertNull(model.getRobberPosition());
        }

        @Test
        @DisplayName("Board state with null robber is consistent")
        void testBoardState_WithNullRobber_IsConsistent() {
            // Arrange - no desert tiles
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("forest");

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - all collections should be in consistent state, robber can be null
            assertFalse(model.getTilesByHexCoords().isEmpty());
            assertTrue(model.getSettlementsByVertexId().isEmpty());
            assertTrue(model.getRoadsByEdgeId().isEmpty());
            assertNull(model.getRobberPosition()); // No desert = null robber
        }

        @Test
        @DisplayName("Desert type matching is case insensitive")
        void testDesert_CaseInsensitiveMatching() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(2.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(-1.0);
            when(mockTileDto1.type()).thenReturn("DESERT"); // Uppercase

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert
            Hex expectedRobberPosition = new Hex(2, -1, -1);
            assertEquals(expectedRobberPosition, model.getRobberPosition());
        }

        @Test
        @DisplayName("Multiple deserts - last one is chosen for robber")
        void testMultipleDeserts_LastOneChosenForRobber() {
            // Arrange
            TileDto mockDesert2 = mock(TileDto.class);

            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(-1.0);
            when(mockTileDto1.type()).thenReturn("desert");

            when(mockDesert2.x()).thenReturn(0.0);
            when(mockDesert2.y()).thenReturn(1.0);
            when(mockDesert2.z()).thenReturn(-1.0);
            when(mockDesert2.type()).thenReturn("desert");

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockDesert2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - should be last desert found (your implementation overwrites)
            Hex expectedRobberPosition = new Hex(0, 1, -1);
            assertEquals(expectedRobberPosition, model.getRobberPosition());
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("getTilesByHexCoords returns unmodifiable map")
        void testGetTilesByHexCoords_ReturnsUnmodifiableMap() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(0.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("forest");

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Act
            Map<Hex, TileDto> result = model.getTilesByHexCoords();

            // Assert - should throw exception when trying to modify
            assertThrows(UnsupportedOperationException.class, () -> {
                result.put(new Hex(1, 0, -1), mockTileDto2);
            });
        }

        @Test
        @DisplayName("getSettlementsByVertexId returns unmodifiable map")
        void testGetSettlementsByVertexId_ReturnsUnmodifiableMap() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Act
            Map<Set<Hex>, BuildingDto> result = model.getSettlementsByVertexId();

            // Assert - should throw exception when trying to modify
            assertThrows(UnsupportedOperationException.class, () -> {
                result.put(new HashSet<>(), mockBuildingDto);
            });
        }

        @Test
        @DisplayName("getRoadsByEdgeId returns unmodifiable map")
        void testGetRoadsByEdgeId_ReturnsUnmodifiableMap() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Act
            Map<Set<Hex>, BuildingDto> result = model.getRoadsByEdgeId();

            // Assert - should throw exception when trying to modify
            assertThrows(UnsupportedOperationException.class, () -> {
                result.put(new HashSet<>(), mockBuildingDto);
            });
        }

        @Test
        @DisplayName("Collection getters never return null")
        void testGetters_CollectionsNeverReturnNull() {
            // Arrange - uninitialized model
            // Act & Assert
            assertNotNull(model.getTilesByHexCoords());
            assertNotNull(model.getSettlementsByVertexId());
            assertNotNull(model.getRoadsByEdgeId());
            // Note: getRobberPosition() can be null if no desert is found
        }
    }

    @Nested
    @DisplayName("State Management Tests")
    class StateManagementTests {

        @Test
        @DisplayName("Board state is consistent after initialization")
        void testBoardState_ConsistentAfterInitialization() {
            // Arrange - include a desert tile to ensure robber is set
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("desert");

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - all collections should be in consistent state
            assertFalse(model.getTilesByHexCoords().isEmpty());
            assertTrue(model.getSettlementsByVertexId().isEmpty());
            assertTrue(model.getRoadsByEdgeId().isEmpty());
            assertNotNull(model.getRobberPosition()); // Now we have a desert
        }

        @Test
        @DisplayName("Multiple initializations maintain state consistency")
        void testMultipleInitializations_MaintainStateConsistency() {
            // Arrange - first initialization with desert
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);
            when(mockTileDto1.type()).thenReturn("desert");

            List<TileDto> tiles1 = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles1);
            model.initializeBoard(mockMapDto, Collections.emptyList());

            Hex firstRobberPosition = model.getRobberPosition();
            int firstTileCount = model.getTilesByHexCoords().size();

            // Arrange - second initialization with different tile (no desert)
            TileDto mockTileDto3 = mock(TileDto.class);
            when(mockTileDto3.x()).thenReturn(0.0);
            when(mockTileDto3.y()).thenReturn(0.0);
            when(mockTileDto3.z()).thenReturn(0.0);
            when(mockTileDto3.type()).thenReturn("hills");

            List<TileDto> tiles2 = Arrays.asList(mockTileDto3);
            when(mockMapDto.tiles()).thenReturn(tiles2);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - robber position stays same (not reset), but tiles are replaced
            assertEquals(firstRobberPosition, model.getRobberPosition()); // Robber stays same
            assertEquals(firstTileCount, model.getTilesByHexCoords().size()); // Same count (1)
            assertEquals(1, model.getTilesByHexCoords().size()); // Still 1 tile

            // But it should be a different tile now
            Hex newTileHex = new Hex(0, 0, 0);
            assertTrue(model.getTilesByHexCoords().containsKey(newTileHex));
            assertEquals("hills", model.getTilesByHexCoords().get(newTileHex).type());
        }
    }
}