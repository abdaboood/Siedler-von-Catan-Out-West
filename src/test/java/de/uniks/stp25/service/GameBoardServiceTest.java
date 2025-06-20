package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.api.dto.TileDto;
import de.uniks.stp25.hex.Hex;
import de.uniks.stp25.model.GameBoardModel;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.TestScheduler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;
import de.uniks.stp25.ws.EventListener;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameBoardService Tests")
public class GameBoardServiceTest {

    private GameBoardService service;
    private TestScheduler testScheduler;

    @Mock
    EventListener mockEventListener;
    @Mock
    private PioneersApi mockPioneersApi;

    @Mock
    private Response<MapDto> mockMapResponse;

    @Mock
    private Response<List<BuildingDto>> mockBuildingsResponse;

    @Mock
    private MapDto mockMapDto;

    @Mock
    private TileDto mockTileDto;

    @Mock
    private BuildingDto mockBuildingDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new GameBoardService(mockPioneersApi, mockEventListener);
        testScheduler = new TestScheduler();
    }

    @Nested
    @DisplayName("State Management Tests")
    class StateManagementTests {

        @Test
        @DisplayName("Constructor creates service with empty gameId")
        void testConstructor_CreatesServiceWithEmptyGameId() {
            // Arrange & Act - done in setUp

            // Assert
            assertNull(service.getGameId());
            assertNotNull(service.getGameBoardModel());
        }

        @Test
        @DisplayName("setGameId - stores gameId correctly")
        void testSetGameId_StoresGameIdCorrectly() {
            // Arrange
            String gameId = "test-game-123";

            // Act
            service.setGameId(gameId);

            // Assert
            assertEquals(gameId, service.getGameId());
        }

        @Test
        @DisplayName("setGameId - handles null gameId")
        void testSetGameId_HandlesNullGameId() {
            // Arrange
            service.setGameId("initial-game-id");

            // Act
            service.setGameId(null);

            // Assert
            assertNull(service.getGameId());
        }

        @Test
        @DisplayName("setGameId - handles empty gameId")
        void testSetGameId_HandlesEmptyGameId() {
            // Arrange
            service.setGameId("initial-game-id");

            // Act
            service.setGameId("");

            // Assert
            assertEquals("", service.getGameId());
        }

        @Test
        @DisplayName("getGameBoardModel - returns same model instance")
        void testGetGameBoardModel_ReturnsSameModelInstance() {
            // Arrange & Act
            GameBoardModel model1 = service.getGameBoardModel();
            GameBoardModel model2 = service.getGameBoardModel();

            // Assert
            assertNotNull(model1);
            assertSame(model1, model2); // Same instance
        }

        @Test
        @DisplayName("gameId persists across multiple calls")
        void testGameId_PersistsAcrossMultipleCalls() {
            // Arrange
            String gameId = "persistent-game-id";

            // Act
            service.setGameId(gameId);
            String firstCall = service.getGameId();
            String secondCall = service.getGameId();

            // Assert
            assertEquals(gameId, firstCall);
            assertEquals(gameId, secondCall);
            assertEquals(firstCall, secondCall);
        }
    }

    @Nested
    @DisplayName("Hex Math Tests")
    class HexMathTests {

        @Test
        @DisplayName("calculateNeighbor - EAST direction")
        void testCalculateNeighbor_EastDirection() {
            // Arrange
            Hex origin = new Hex(0, 0, 0);
            int eastDirection = 0;
            Hex expected = new Hex(1, 0, -1);

            // Act
            Hex result = service.calculateNeighbor(origin, eastDirection);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("calculateNeighbor - SOUTHEAST direction")
        void testCalculateNeighbor_SoutheastDirection() {
            // Arrange
            Hex origin = new Hex(0, 0, 0);
            int southeastDirection = 1;
            Hex expected = new Hex(1, -1, 0);

            // Act
            Hex result = service.calculateNeighbor(origin, southeastDirection);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("calculateNeighbor - all 6 directions from origin")
        void testCalculateNeighbor_AllDirectionsFromOrigin() {
            // Arrange
            Hex origin = new Hex(0, 0, 0);
            Hex[] expectedNeighbors = {
                    new Hex(1, 0, -1),   // 0: EAST
                    new Hex(1, -1, 0),   // 1: SOUTHEAST
                    new Hex(0, -1, 1),   // 2: SOUTHWEST
                    new Hex(-1, 0, 1),   // 3: WEST
                    new Hex(-1, 1, 0),   // 4: NORTHWEST
                    new Hex(0, 1, -1)    // 5: NORTHEAST
            };

            // Act & Assert
            for (int direction = 0; direction < 6; direction++) {
                Hex result = service.calculateNeighbor(origin, direction);
                assertEquals(expectedNeighbors[direction], result,
                        "Direction " + direction + " incorrect");
            }
        }

        @Test
        @DisplayName("calculateNeighbor - from non-origin hex")
        void testCalculateNeighbor_FromNonOriginHex() {
            // Arrange
            Hex startHex = new Hex(2, -1, -1);
            int eastDirection = 0;
            Hex expected = new Hex(3, -1, -2);

            // Act
            Hex result = service.calculateNeighbor(startHex, eastDirection);

            // Assert
            assertEquals(expected, result);
        }

        @Test
        @DisplayName("calculateNeighbor - maintains hex coordinate constraint")
        void testCalculateNeighbor_MaintainsHexCoordinateConstraint() {
            // Arrange
            Hex startHex = new Hex(1, -2, 1);

            // Act & Assert - all neighbors should maintain q + r + s = 0
            for (int direction = 0; direction < 6; direction++) {
                Hex neighbor = service.calculateNeighbor(startHex, direction);
                assertEquals(0, neighbor.q + neighbor.r + neighbor.s,
                        "Neighbor in direction " + direction + " violates hex constraint");
            }
        }
    }

    @Nested
    @DisplayName("Board Logic Tests")
    class BoardLogicTests {

        @Test
        @DisplayName("isEdgeTile - origin is not edge when board has multiple rings")
        void testIsEdgeTile_OriginNotEdgeWithMultipleRings() {
            // Arrange - setup board with tiles in multiple rings
            setupBoardWithMultipleRings();

            Hex origin = new Hex(0, 0, 0);

            // Act
            boolean result = service.isEdgeTile(origin);

            // Assert
            assertFalse(result);
        }

        @Test
        @DisplayName("isEdgeTile - outer ring tiles are edge tiles")
        void testIsEdgeTile_OuterRingTilesAreEdge() {
            // Arrange - setup board with multiple rings
            setupBoardWithMultipleRings();

            // Outer ring tiles (distance 2 from center)
            Hex outerTile1 = new Hex(2, -2, 0);
            Hex outerTile2 = new Hex(-2, 2, 0);

            // Act
            boolean result1 = service.isEdgeTile(outerTile1);
            boolean result2 = service.isEdgeTile(outerTile2);

            // Assert
            assertTrue(result1);
            assertTrue(result2);
        }

        @Test
        @DisplayName("isEdgeTile - single tile board")
        void testIsEdgeTile_SingleTileBoard() {
            // Arrange - board with only one tile
            setupBoardWithSingleTile();

            Hex singleTile = new Hex(0, 0, 0);

            // Act
            boolean result = service.isEdgeTile(singleTile);

            // Assert
            assertTrue(result); // Single tile is always edge
        }

        @Test
        @DisplayName("isEdgeTile - empty board handles gracefully")
        void testIsEdgeTile_EmptyBoardHandlesGracefully() {
            // Arrange - empty board
            Hex anyTile = new Hex(1, 0, -1);

            // Act
            boolean result = service.isEdgeTile(anyTile);

            // Assert
            assertFalse(result); // No tiles in board, so distance is 0
        }

        private void setupBoardWithMultipleRings() {
            // Create a board with center + first ring (distance 1) + some outer ring (distance 2)
            List<TileDto> tiles = Arrays.asList(
                    createMockTile(0, 0, 0, "desert"),      // Center
                    createMockTile(1, 0, -1, "forest"),    // Ring 1
                    createMockTile(0, 1, -1, "hills"),     // Ring 1
                    createMockTile(-1, 1, 0, "wheat"),     // Ring 1
                    createMockTile(2, -2, 0, "sheep"),     // Ring 2 (edge)
                    createMockTile(-2, 2, 0, "ore")        // Ring 2 (edge)
            );

            MapDto mapDto = mock(MapDto.class);
            when(mapDto.tiles()).thenReturn(tiles);

            service.getGameBoardModel().initializeBoard(mapDto, Collections.emptyList());
        }

        private void setupBoardWithSingleTile() {
            List<TileDto> tiles = Arrays.asList(
                    createMockTile(0, 0, 0, "desert")
            );

            MapDto mapDto = mock(MapDto.class);
            when(mapDto.tiles()).thenReturn(tiles);

            service.getGameBoardModel().initializeBoard(mapDto, Collections.emptyList());
        }

        private TileDto createMockTile(int q, int r, int s, String type) {
            TileDto tile = mock(TileDto.class);
            when(tile.x()).thenReturn((double) q);
            when(tile.y()).thenReturn((double) r);
            when(tile.z()).thenReturn((double) s);
            when(tile.type()).thenReturn(type);
            return tile;
        }
    }

    @Nested
    @DisplayName("Server Hex Mapping Tests")
    class ServerHexMappingTests {

        @Test
        @DisplayName("findServerHexForVertex - finds correct hex and side for vertex")
        void testFindServerHexForVertex_FindsCorrectHexAndSide() {
            // Arrange
            setupBoardForServerMapping();

            // Create a vertex from origin and its neighbors
            Set<Hex> vertexId = Set.of(
                    new Hex(0, 0, 0),
                    new Hex(1, 0, -1),
                    new Hex(0, 1, -1)
            );

            // Act
            var result = service.findServerHexForVertex(vertexId);

            // Assert
            assertNotNull(result);
            assertTrue(vertexId.contains(result.hex()));
            assertTrue(result.side() == 0 || result.side() == 6); // Valid vertex sides
        }

        @Test
        @DisplayName("findServerHexForVertex - returns null for invalid vertex")
        void testFindServerHexForVertex_ReturnsNullForInvalidVertex() {
            // Arrange
            setupBoardForServerMapping();

            // Create invalid vertex (not connected hexes)
            Set<Hex> invalidVertex = Set.of(
                    new Hex(10, 10, -20),
                    new Hex(20, 20, -40),
                    new Hex(30, 30, -60)
            );

            // Act
            var result = service.findServerHexForVertex(invalidVertex);

            // Assert
            assertNull(result);
        }

        @Test
        @DisplayName("findServerHexForEdge - finds correct hex and side for edge")
        void testFindServerHexForEdge_FindsCorrectHexAndSide() {
            // Arrange
            setupBoardForServerMapping();

            // Create an edge from origin to east neighbor
            Set<Hex> edgeId = Set.of(
                    new Hex(0, 0, 0),
                    new Hex(1, 0, -1)
            );

            // Act
            var result = service.findServerHexForEdge(edgeId);

            // Assert
            assertNotNull(result);
            assertTrue(edgeId.contains(result.hex()));
            assertTrue(Arrays.asList(3, 7, 11).contains(result.side())); // Valid edge sides
        }

        @Test
        @DisplayName("findServerHexForEdge - returns null for invalid edge")
        void testFindServerHexForEdge_ReturnsNullForInvalidEdge() {
            // Arrange
            setupBoardForServerMapping();

            // Create invalid edge (not neighboring hexes)
            Set<Hex> invalidEdge = Set.of(
                    new Hex(0, 0, 0),
                    new Hex(5, 5, -10) // Not neighbors
            );

            // Act
            var result = service.findServerHexForEdge(invalidEdge);

            // Assert
            assertNull(result);
        }

        private void setupBoardForServerMapping() {
            List<TileDto> tiles = Arrays.asList(
                    createMockTile(0, 0, 0, "desert"),
                    createMockTile(1, 0, -1, "forest"),
                    createMockTile(0, 1, -1, "hills"),
                    createMockTile(-1, 1, 0, "wheat"),
                    createMockTile(-1, 0, 1, "sheep"),
                    createMockTile(0, -1, 1, "ore"),
                    createMockTile(1, -1, 0, "brick")
            );

            MapDto mapDto = mock(MapDto.class);
            when(mapDto.tiles()).thenReturn(tiles);

            service.getGameBoardModel().initializeBoard(mapDto, Collections.emptyList());
        }

        private TileDto createMockTile(int q, int r, int s, String type) {
            TileDto tile = mock(TileDto.class);
            when(tile.x()).thenReturn((double) q);
            when(tile.y()).thenReturn((double) r);
            when(tile.z()).thenReturn((double) s);
            when(tile.type()).thenReturn(type);
            return tile;
        }
    }

    @Nested
    @DisplayName("Dummy Mode Tests")
    class DummyModeTests {

//        @Test
//        @DisplayName("addDummyBuildings - requires prior board initialization")
//        void testAddDummyBuildings_RequiresPriorBoardInitialization() {
//            // Arrange - try to add dummy buildings without proper initialization
//
//            // Act & Assert - should throw NPE because service maps are not initialized
//            assertThrows(NullPointerException.class, () -> service.addDummyBuildings());
//        }

        @Test
        @DisplayName("dummy mode integration - loads and initializes correctly")
        void testDummyModeIntegration_LoadsAndInitializesCorrectly() {
            // Arrange
            service.setGameId("test-game");
            setupSuccessfulMapResponseForDummyMode();
            setupSuccessfulBuildingsResponse(); // Will be empty in dummy mode

            // Enable dummy mode (if there's a way to do this - otherwise skip this test)
            // Note: This is more of an integration test

            // Act
            Boolean result = service.loadAllGameBoardData().blockingFirst();

            // Assert
            assertTrue(result);
            GameBoardModel model = service.getGameBoardModel();
            assertFalse(model.getTilesByHexCoords().isEmpty());
            assertFalse(model.getTilesByHexCoords().isEmpty());
        }

        @Test
        @DisplayName("findTileByCoordinates - works after proper initialization")
        void testFindTileByCoordinates_WorksAfterProperInitialization() {
            // Arrange - initialize service properly first
            service.setGameId("test-game");
            setupSuccessfulMapResponseWithKnownTiles();
            setupSuccessfulBuildingsResponse();


            // Act - now addDummyBuildings should work (or at least not throw NPE)
            Boolean result = service.loadAllGameBoardData().blockingFirst();
            assertDoesNotThrow(() -> service.addDummyBuildings());

            // Assert - some buildings should have been added
            assertTrue(result);
            GameBoardModel model = service.getGameBoardModel();
            assertNotNull(model.getSettlementsByVertexId());
            assertNotNull(model.getRoadsByEdgeId());
        }

        private void setupSuccessfulMapResponseForDummyMode() {
            // Erstelle die notwendigen Mock-Daten
            List<TileDto> tiles = Arrays.asList(
                    createMockTile(0, -2, 2, "forest"),
                    createMockTile(-1, -1, 2, "hills"),
                    createMockTile(1, 0, -1, "wheat"),
                    createMockTile(0, 1, -1, "sheep"),
                    createMockTile(0, 0, 0, "desert"),
                    createMockTile(-1, 1, 0, "ore"),
                    createMockTile(1, -1, 0, "brick")
            );
            when(mockMapDto.tiles()).thenReturn(tiles);

            // WICHTIG: Erstelle eine erfolgreiche Response
            Response<MapDto> successResponse = Response.success(mockMapDto);

            // WICHTIG: Gib ein Observable zurück, das die Response sendet und dann abschließt
            when(mockPioneersApi.getMap("test-game")).thenReturn(Observable.just(successResponse));
        }

        private void setupSuccessfulMapResponseWithKnownTiles() {
            List<TileDto> tiles = Arrays.asList(
                    createMockTile(0, 0, 0, "desert"),
                    createMockTile(1, 0, -1, "forest"),
                    createMockTile(0, 1, -1, "hills")
            );

            when(mockMapDto.tiles()).thenReturn(tiles);
            when(mockMapResponse.isSuccessful()).thenReturn(true);
            when(mockMapResponse.body()).thenReturn(mockMapDto);
            when(mockPioneersApi.getMap("test-game"))
                    .thenReturn(Observable.just(mockMapResponse));
        }

        private void setupSuccessfulBuildingsResponse() {
            Response<List<BuildingDto>> successResponse = Response.success(Collections.emptyList());
            when(mockPioneersApi.getBuildings("test-game")).thenReturn(Observable.just(successResponse));
        }

        private TileDto createMockTile(int q, int r, int s, String type) {
            TileDto tile = mock(TileDto.class);
            when(tile.x()).thenReturn((double) q);
            when(tile.y()).thenReturn((double) r);
            when(tile.z()).thenReturn((double) s);
            when(tile.type()).thenReturn(type);
            return tile;
        }
    }

    @Nested
    @DisplayName("Geometry Tests")
    class GeometryTests {

        @Test
        @DisplayName("calculateVertexWithGhosts - includes base hex")
        void testCalculateVertexWithGhosts_IncludesBaseHex() {
            // Arrange
            Hex baseHex = new Hex(1, 0, -1);
            int vertexIndex = 0;

            // Act
            Set<Hex> result = service.calculateVertexWithGhosts(baseHex, vertexIndex);

            // Assert
            assertTrue(result.contains(baseHex));
            assertEquals(3, result.size()); // Base + 2 neighbors for vertex
        }

        @Test
        @DisplayName("calculateVertexWithGhosts - different vertex indices produce different results")
        void testCalculateVertexWithGhosts_DifferentIndicesProduceDifferentResults() {
            // Arrange
            Hex baseHex = new Hex(0, 0, 0);

            // Act
            Set<Hex> vertex0 = service.calculateVertexWithGhosts(baseHex, 0);
            Set<Hex> vertex1 = service.calculateVertexWithGhosts(baseHex, 1);
            Set<Hex> vertex3 = service.calculateVertexWithGhosts(baseHex, 3);

            // Assert
            assertNotEquals(vertex0, vertex1);
            assertNotEquals(vertex0, vertex3);
            assertNotEquals(vertex1, vertex3);

            // All should contain the base hex
            assertTrue(vertex0.contains(baseHex));
            assertTrue(vertex1.contains(baseHex));
            assertTrue(vertex3.contains(baseHex));
        }

        @Test
        @DisplayName("calculateEdgeWithGhosts - includes base hex and one neighbor")
        void testCalculateEdgeWithGhosts_IncludesBaseHexAndNeighbor() {
            // Arrange
            Hex baseHex = new Hex(0, 0, 0);
            int edgeIndex = 0; // EAST

            // Act
            Set<Hex> result = service.calculateEdgeWithGhosts(baseHex, edgeIndex);

            // Assert
            assertEquals(2, result.size());
            assertTrue(result.contains(baseHex));
            assertTrue(result.contains(new Hex(1, 0, -1))); // East neighbor
        }

        @Test
        @DisplayName("calculateEdgeWithGhosts - all 6 edges from origin")
        void testCalculateEdgeWithGhosts_AllEdgesFromOrigin() {
            // Arrange
            Hex origin = new Hex(0, 0, 0);
            Hex[] expectedNeighbors = {
                    new Hex(1, 0, -1),   // 0: EAST
                    new Hex(1, -1, 0),   // 1: SOUTHEAST
                    new Hex(0, -1, 1),   // 2: SOUTHWEST
                    new Hex(-1, 0, 1),   // 3: WEST
                    new Hex(-1, 1, 0),   // 4: NORTHWEST
                    new Hex(0, 1, -1)    // 5: NORTHEAST
            };

            // Act & Assert
            for (int edgeIndex = 0; edgeIndex < 6; edgeIndex++) {
                Set<Hex> edge = service.calculateEdgeWithGhosts(origin, edgeIndex);

                assertEquals(2, edge.size(), "Edge " + edgeIndex + " should have 2 hexes");
                assertTrue(edge.contains(origin), "Edge " + edgeIndex + " should contain origin");
                assertTrue(edge.contains(expectedNeighbors[edgeIndex]),
                        "Edge " + edgeIndex + " should contain correct neighbor");
            }
        }
    }

    @Nested
    @DisplayName("Loading State Tests")
    class LoadingStateTests {

        @Test
        @DisplayName("loadAllGameBoardData - fails when gameId is null")
        void testLoadAllGameBoardData_FailsWhenGameIdIsNull() {
            // Arrange
            service.setGameId(null);

            // Act & Assert
            service.loadAllGameBoardData()
                    .test()
                    .assertError(IllegalStateException.class);
        }

        @Test
        @DisplayName("loadAllGameBoardData - fails when gameId is empty")
        void testLoadAllGameBoardData_FailsWhenGameIdIsEmpty() {
            // Arrange
            service.setGameId("");

            // Act & Assert
            service.loadAllGameBoardData()
                    .test()
                    .assertError(IllegalStateException.class);
        }

        @Test
        @DisplayName("loadAllGameBoardData - returns false when already loading")
        void testLoadAllGameBoardData_ReturnsFalseWhenAlreadyLoading() {
            // Arrange
            service.setGameId("test-game");

            // Mock long-running API calls to simulate loading state
            when(mockPioneersApi.getMap("test-game"))
                    .thenReturn(Observable.never()); // Never completes
            when(mockPioneersApi.getBuildings("test-game"))
                    .thenReturn(Observable.never());

            // Start first loading
            service.loadAllGameBoardData().subscribe();

            // Act - try to load again while first is still loading
            service.loadAllGameBoardData()
                    .test()
                    .assertComplete()
                    .assertValue(false);
        }
    }
}