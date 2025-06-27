package de.uniks.stp25.model;

import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.Point3D;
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

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(0.0);
            when(mockTileDto2.z()).thenReturn(0.0);

            List<TileDto> tiles = Arrays.asList(mockTileDto1, mockTileDto2);
            when(mockMapDto.tiles()).thenReturn(tiles);

            List<BuildingDto> buildings = Collections.emptyList();

            // Act
            model.initializeBoard(mockMapDto, buildings);

            // Assert
            Map<Hex, TileDto> result = model.getTilesByHexCoords();
            assertEquals(2, result.size());

            Hex hex1 = new Hex(1, 0, -1);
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

            when(mockTileDto2.x()).thenReturn(0.0);
            when(mockTileDto2.y()).thenReturn(0.0);
            when(mockTileDto2.z()).thenReturn(0.0);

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
        @DisplayName("Robber is initially null after board initialization")
        void testRobber_InitiallyNull() {
            // Arrange
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(0.0);
            when(mockTileDto1.z()).thenReturn(-1.0);

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - Robber is NOT automatically placed anymore
            assertNull(model.getRobberPosition());
        }

        @Test
        @DisplayName("setRobberPosition sets robber correctly")
        void testSetRobberPosition_SetsCorrectly() {
            // Arrange
            Point3D robberPos = new Point3D(2.0, 1.0, -3.0);

            // Act
            model.setRobberPosition(robberPos);

            // Assert
            Hex expectedHex = new Hex(2, 1, -3);
            assertEquals(expectedHex, model.getRobberPosition());
        }

        @Test
        @DisplayName("getRobberPosition returns null when not set")
        void testGetRobberPosition_ReturnsNullWhenNotSet() {
            // Act & Assert
            assertNull(model.getRobberPosition());
        }

        @Test
        @DisplayName("getRobberPosition handles null robberPosition")
        void testGetRobberPosition_HandlesNull() {
            // Arrange
            model.setRobberPosition(null);

            // Act & Assert
            assertNull(model.getRobberPosition());
        }

        @Test
        @DisplayName("Robber position persists across multiple calls")
        void testRobberPosition_Persists() {
            // Arrange
            Point3D robberPos = new Point3D(1.0, 2.0, -3.0);

            // Act
            model.setRobberPosition(robberPos);
            Hex firstCall = model.getRobberPosition();
            Hex secondCall = model.getRobberPosition();

            // Assert
            assertEquals(firstCall, secondCall);
            assertEquals(new Hex(1, 2, -3), firstCall);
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
            // Note: getRobberPosition() CAN be null now
        }
    }

    @Nested
    @DisplayName("State Management Tests")
    class StateManagementTests {

        @Test
        @DisplayName("Board state is consistent after initialization")
        void testBoardState_ConsistentAfterInitialization() {
            // Arrange - include a desert tile
            when(mockTileDto1.x()).thenReturn(1.0);
            when(mockTileDto1.y()).thenReturn(-1.0);
            when(mockTileDto1.z()).thenReturn(0.0);

            List<TileDto> tiles = Arrays.asList(mockTileDto1);
            when(mockMapDto.tiles()).thenReturn(tiles);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - all collections should be in consistent state
            assertFalse(model.getTilesByHexCoords().isEmpty());
            assertTrue(model.getSettlementsByVertexId().isEmpty());
            assertTrue(model.getRoadsByEdgeId().isEmpty());
            assertNull(model.getRobberPosition()); // Robber is NOT automatically set anymore
        }

        @Test
        @DisplayName("Board state with manually set robber")
        void testBoardState_WithManuallySetRobber() {
            // Arrange
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());
            Point3D robberPos = new Point3D(0.0, 0.0, 0.0);

            // Act
            model.initializeBoard(mockMapDto, Collections.emptyList());
            model.setRobberPosition(robberPos);

            // Assert
            assertNotNull(model.getRobberPosition());
            assertEquals(new Hex(0, 0, 0), model.getRobberPosition());
        }

        @Test
        @DisplayName("Multiple initializations do not affect robber position")
        void testMultipleInitializations_RobberPositionUnaffected() {
            // Arrange - set robber position
            Point3D robberPos = new Point3D(1.0, 2.0, -3.0);
            model.setRobberPosition(robberPos);

            // Act - initialize board
            when(mockMapDto.tiles()).thenReturn(Collections.emptyList());
            model.initializeBoard(mockMapDto, Collections.emptyList());

            // Assert - robber position should still be there
            assertNotNull(model.getRobberPosition());
            assertEquals(new Hex(1, 2, -3), model.getRobberPosition());
        }
    }

    @Nested
    @DisplayName("Building Management Tests")
    class BuildingManagementTests {

        @Test
        @DisplayName("addSettlement adds building correctly")
        void testAddSettlement_AddsBuildingCorrectly() {
            // Arrange
            Set<Hex> vertexId = new HashSet<>(Arrays.asList(
                    new Hex(0, 0, 0),
                    new Hex(1, 0, -1),
                    new Hex(0, 1, -1)
            ));

            // Act
            model.addSettlement(vertexId, mockBuildingDto);

            // Assert
            assertTrue(model.isVertexOccupied(vertexId));
            assertEquals(mockBuildingDto, model.getSettlementsByVertexId().get(vertexId));
        }

        @Test
        @DisplayName("addRoad adds building correctly")
        void testAddRoad_AddsBuildingCorrectly() {
            // Arrange
            Set<Hex> edgeId = new HashSet<>(Arrays.asList(
                    new Hex(0, 0, 0),
                    new Hex(1, 0, -1)
            ));

            // Act
            model.addRoad(edgeId, mockBuildingDto);

            // Assert
            assertTrue(model.isEdgeOccupied(edgeId));
            assertEquals(mockBuildingDto, model.getRoadsByEdgeId().get(edgeId));
        }
    }
}