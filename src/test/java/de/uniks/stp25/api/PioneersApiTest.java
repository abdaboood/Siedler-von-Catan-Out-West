//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.*;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//import retrofit2.Response;
//import retrofit2.Retrofit;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@SuppressWarnings({"ReactiveStreamsUnusedPublisher", "DataFlowIssue"})
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class PioneersApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private PioneersApi.PioneersRetrofitService pioneersRetrofitService;
//
//    @Mock
//    private Observable<Response<MapDto>> mockMapResponseObservable;
//
//    @Mock
//    private Observable<Response<List<PlayerDto>>> mockPlayersListResponseObservable;
//
//    @Mock
//    private Observable<Response<PlayerDto>> mockPlayerResponseObservable;
//
//    @Mock
//    private Observable<Response<StateDto>> mockStateResponseObservable;
//
//    @Mock
//    private Observable<Response<List<BuildingDto>>> mockBuildingsListResponseObservable;
//
//    @Mock
//    private Observable<Response<BuildingDto>> mockBuildingResponseObservable;
//
//    @Mock
//    private Observable<Response<MoveDto>> mockMoveResponseObservable;
//
//    @Mock
//    private Observable<Response<List<MoveDto>>> mockMovesListResponseObservable;
//
//    @Mock
//    private Observable<Response<MoveDto>>       mockSingleMoveResponseObservable;
//
//    private PioneersApi pioneersApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(PioneersApi.PioneersRetrofitService.class))
//                .thenReturn(pioneersRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//
//        // Setup default mock responses
//        lenient().when(pioneersRetrofitService.getMap(anyString(), anyString()))
//                .thenReturn(mockMapResponseObservable);
//        lenient().when(pioneersRetrofitService.getPlayers(anyString(), anyString()))
//                .thenReturn(mockPlayersListResponseObservable);
//        lenient().when(pioneersRetrofitService.getPlayer(anyString(), anyString(), anyString()))
//                .thenReturn(mockPlayerResponseObservable);
//        lenient().when(pioneersRetrofitService.getState(anyString(), anyString()))
//                .thenReturn(mockStateResponseObservable);
//        lenient().when(pioneersRetrofitService.getBuildings(anyString(), anyString()))
//                .thenReturn(mockBuildingsListResponseObservable);
//        lenient().when(pioneersRetrofitService.getBuilding(anyString(), anyString(), anyString()))
//                .thenReturn(mockBuildingResponseObservable);
//        lenient().when(pioneersRetrofitService.postMove(anyString(), anyString(), any()))
//                .thenReturn(mockMoveResponseObservable);
//        lenient().when(pioneersRetrofitService.getMoves(anyString(), anyString(), anyString()))
//                .thenReturn(mockMovesListResponseObservable);
//        lenient().when(pioneersRetrofitService.getMove(anyString(), anyString(), anyString()))
//                .thenReturn(mockSingleMoveResponseObservable);
//
//        pioneersApi = new PioneersApi(retrofit, tokenStorage);
//    }
//    // ==================== GET MOVES TESTS ====================
//
//    @Test
//    void testGetMoves_Success() {
//        Observable<Response<List<MoveDto>>> result = pioneersApi.getMoves("game123", "user456");
//
//        assertNotNull(result);
//        assertEquals(mockMovesListResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService)
//                .getMoves("Bearer test-token", "game123", "user456");
//    }
//
//    @Test
//    void testGetMoves_WithNullGameId_ReturnsNull() {
//        Observable<Response<List<MoveDto>>> result = pioneersApi.getMoves(null, "user456");
//        assertNull(result);
//    }
//
//    @Test
//    void testGetMoves_WithNullUserId_ReturnsNull() {
//        Observable<Response<List<MoveDto>>> result = pioneersApi.getMoves("game123", null);
//        assertNull(result);
//    }
//    // ==================== GET MOVES TESTS ====================
//
//    // ==================== GET MOVE TESTS ====================
//
//    @Test
//    void testGetMove_Success() {
//        Observable<Response<MoveDto>> result = pioneersApi.getMove("game123", "move789");
//
//        assertNotNull(result);
//        assertEquals(mockSingleMoveResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService)
//                .getMove("Bearer test-token", "game123", "move789");
//    }
//
//    @Test
//    void testGetMove_WithNullGameId_ReturnsNull() {
//        Observable<Response<MoveDto>> result = pioneersApi.getMove(null, "move789");
//        assertNull(result);
//    }
//
//    @Test
//    void testGetMove_WithNullMoveId_ReturnsNull() {
//        Observable<Response<MoveDto>> result = pioneersApi.getMove("game123", null);
//        assertNull(result);
//    }
//    // ==================== GET MOVE TESTS ====================
//
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(pioneersApi);
//        verify(retrofit).create(PioneersApi.PioneersRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new PioneersApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new PioneersApi(retrofit, null));
//    }
//
//    // ==================== GET MAP TESTS ====================
//
//    @Test
//    void testGetMap_Success() {
//        Observable<Response<MapDto>> result = pioneersApi.getMap("game123");
//
//        assertNotNull(result);
//        assertEquals(mockMapResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getMap("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testGetMap_WithValidParameter_ReturnsObservable() {
//        Observable<Response<MapDto>> result = pioneersApi.getMap("game456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getMap("Bearer test-token", "game456");
//    }
//
//    @Test
//    void testGetMap_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<MapDto>> result = pioneersApi.getMap("");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getMap("Bearer test-token", "");
//    }
//
//    @Test
//    void testGetMap_WithNullGameId_ReturnsNull() {
//        Observable<Response<MapDto>> result = pioneersApi.getMap(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET PLAYERS TESTS ====================
//
//    @Test
//    void testGetPlayers_Success() {
//        Observable<Response<List<PlayerDto>>> result = pioneersApi.getPlayers("game123");
//
//        assertNotNull(result);
//        assertEquals(mockPlayersListResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getPlayers("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testGetPlayers_WithValidParameter_ReturnsObservable() {
//        Observable<Response<List<PlayerDto>>> result = pioneersApi.getPlayers("game456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getPlayers("Bearer test-token", "game456");
//    }
//
//    @Test
//    void testGetPlayers_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<List<PlayerDto>>> result = pioneersApi.getPlayers("");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getPlayers("Bearer test-token", "");
//    }
//
//    @Test
//    void testGetPlayers_WithNullGameId_ReturnsNull() {
//        Observable<Response<List<PlayerDto>>> result = pioneersApi.getPlayers(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET PLAYER TESTS ====================
//
//    @Test
//    void testGetPlayer_Success() {
//        Observable<Response<PlayerDto>> result = pioneersApi.getPlayer("game123", "user456");
//
//        assertNotNull(result);
//        assertEquals(mockPlayerResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getPlayer("Bearer test-token", "game123", "user456");
//    }
//
//    @Test
//    void testGetPlayer_WithValidParameters_ReturnsObservable() {
//        Observable<Response<PlayerDto>> result = pioneersApi.getPlayer("game789", "user123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getPlayer("Bearer test-token", "game789", "user123");
//    }
//
//    @Test
//    void testGetPlayer_WithEmptyParameters_ReturnsObservable() {
//        Observable<Response<PlayerDto>> result = pioneersApi.getPlayer("", "");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getPlayer("Bearer test-token", "", "");
//    }
//
//    @Test
//    void testGetPlayer_WithNullGameId_ReturnsNull() {
//        Observable<Response<PlayerDto>> result = pioneersApi.getPlayer(null, "user123");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testGetPlayer_WithNullUserId_ReturnsNull() {
//        Observable<Response<PlayerDto>> result = pioneersApi.getPlayer("game123", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET STATE TESTS ====================
//
//    @Test
//    void testGetState_Success() {
//        Observable<Response<StateDto>> result = pioneersApi.getState("game123");
//
//        assertNotNull(result);
//        assertEquals(mockStateResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getState("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testGetState_WithValidParameter_ReturnsObservable() {
//        Observable<Response<StateDto>> result = pioneersApi.getState("game456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getState("Bearer test-token", "game456");
//    }
//
//    @Test
//    void testGetState_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<StateDto>> result = pioneersApi.getState("");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getState("Bearer test-token", "");
//    }
//
//    @Test
//    void testGetState_WithNullGameId_ReturnsNull() {
//        Observable<Response<StateDto>> result = pioneersApi.getState(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET BUILDINGS TESTS ====================
//
//    @Test
//    void testGetBuildings_Success() {
//        Observable<Response<List<BuildingDto>>> result = pioneersApi.getBuildings("game123");
//
//        assertNotNull(result);
//        assertEquals(mockBuildingsListResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getBuildings("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testGetBuildings_WithValidParameter_ReturnsObservable() {
//        Observable<Response<List<BuildingDto>>> result = pioneersApi.getBuildings("game456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getBuildings("Bearer test-token", "game456");
//    }
//
//    @Test
//    void testGetBuildings_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<List<BuildingDto>>> result = pioneersApi.getBuildings("");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getBuildings("Bearer test-token", "");
//    }
//
//    @Test
//    void testGetBuildings_WithNullGameId_ReturnsNull() {
//        Observable<Response<List<BuildingDto>>> result = pioneersApi.getBuildings(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET BUILDING TESTS ====================
//
//    @Test
//    void testGetBuilding_Success() {
//        Observable<Response<BuildingDto>> result = pioneersApi.getBuilding("game123", "building456");
//
//        assertNotNull(result);
//        assertEquals(mockBuildingResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).getBuilding("Bearer test-token", "game123", "building456");
//    }
//
//    @Test
//    void testGetBuilding_WithValidParameters_ReturnsObservable() {
//        Observable<Response<BuildingDto>> result = pioneersApi.getBuilding("game789", "building123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).getBuilding("Bearer test-token", "game789", "building123");
//    }
//
//    @Test
//    void testGetBuilding_WithEmptyParameters_ReturnsObservable() {
//        Observable<Response<BuildingDto>> result = pioneersApi.getBuilding("", "");
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).getBuilding("Bearer test-token", "", "");
//    }
//
//    @Test
//    void testGetBuilding_WithNullGameId_ReturnsNull() {
//        Observable<Response<BuildingDto>> result = pioneersApi.getBuilding(null, "building123");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testGetBuilding_WithNullBuildingId_ReturnsNull() {
//        Observable<Response<BuildingDto>> result = pioneersApi.getBuilding("game123", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== POST MOVE (FULL VERSION) TESTS ====================
//
//    @Test
//    void testPostMove_FullVersion_Success() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 2, -3, 4, "settlement");
//        RobberDto robber = new RobberDto(1.0, 2.0, -3.0, "player1");
//        ResourceDto resources = new ResourceDto(1, 2, 3, 4, 5, 6);
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove("game123", "build", building, robber, resources, "partner1");
//
//        assertNotNull(result);
//        assertEquals(mockMoveResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPostMove_FullVersion_WithValidParameters_ReturnsObservable() {
//        CreateBuildingDto building = new CreateBuildingDto(0, 0, 0, 1, "road");
//        RobberDto robber = new RobberDto(2.0, 1.0, -3.0, "player2");
//        ResourceDto resources = new ResourceDto(2, 1, 0, 3, 1, 4);
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove("game456", "founding-settlement-1", building, robber, resources, "partner2");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game456"), any());
//    }
//
//    @Test
//    void testPostMove_FullVersion_WithNullValues_ReturnsObservable() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "city");
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove("game123", "build", building, null, null, null);
//
//        assertNotNull(result);
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPostMove_FullVersion_WithNullGameId_ReturnsNull() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove(null, "build", building, null, null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== POST MOVE (SIMPLE VERSION) TESTS ====================
//
//    @Test
//    void testPostMove_SimpleVersion_Success() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 2, -3, 4, "settlement");
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove("game123", "build", building);
//
//        assertNotNull(result);
//        assertEquals(mockMoveResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPostMove_SimpleVersion_WithValidParameters_ReturnsObservable() {
//        CreateBuildingDto building = new CreateBuildingDto(0, 1, -1, 2, "road");
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove("game456", "founding-road-1", building);
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game456"), any());
//    }
//
//    @Test
//    void testPostMove_SimpleVersion_WithDifferentActions_ReturnsObservable() {
//        CreateBuildingDto building = new CreateBuildingDto(2, 1, -3, 1, "city");
//
//        pioneersApi.postMove("game123", "founding-settlement-1", building);
//        pioneersApi.postMove("game123", "founding-settlement-2", building);
//        pioneersApi.postMove("game123", "founding-road-1", building);
//        pioneersApi.postMove("game123", "founding-road-2", building);
//        pioneersApi.postMove("game123", "roll", building);
//
//        verify(pioneersRetrofitService, times(5)).postMove(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPostMove_SimpleVersion_WithNullGameId_ReturnsNull() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        Observable<Response<MoveDto>> result = pioneersApi.postMove(null, "build", building);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== DUMMY VALUES VERIFICATION TESTS ====================
//
//    @Test
//    void testDummyValues_AreUsedInSimplePostMove() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 2, -3, 4, "settlement");
//
//        pioneersApi.postMove("game123", "build", building);
//
//        // Verify that the simple version uses dummy values (null for robber, resources, partner)
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_WithEmptyToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        pioneersApi.getMap("game123");
//
//        verify(pioneersRetrofitService).getMap(eq("Bearer "), eq("game123"));
//    }
//
//    @Test
//    void testTokenHandling_WithNullToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        pioneersApi.getPlayers("game123");
//
//        verify(pioneersRetrofitService).getPlayers("Bearer null", "game123");
//    }
//
//    @Test
//    void testTokenHandling_AllMethodsUseToken() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        pioneersApi.getMap("game1");
//        pioneersApi.getPlayers("game2");
//        pioneersApi.getPlayer("game3", "user1");
//        pioneersApi.getState("game4");
//        pioneersApi.getBuildings("game5");
//        pioneersApi.getBuilding("game6", "building1");
//        pioneersApi.postMove("game7", "build", building);
//
//        verify(tokenStorage, times(7)).getAccessToken();
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(PioneersApi.PioneersRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        pioneersApi.getMap("game1");
//        pioneersApi.getPlayers("game2");
//        pioneersApi.getPlayer("game3", "user1");
//        pioneersApi.getState("game4");
//        pioneersApi.getBuildings("game5");
//        pioneersApi.getBuilding("game6", "building1");
//        pioneersApi.postMove("game7", "build", building);
//
//        verify(pioneersRetrofitService).getMap(anyString(), anyString());
//        verify(pioneersRetrofitService).getPlayers(anyString(), anyString());
//        verify(pioneersRetrofitService).getPlayer(anyString(), anyString(), anyString());
//        verify(pioneersRetrofitService).getState(anyString(), anyString());
//        verify(pioneersRetrofitService).getBuildings(anyString(), anyString());
//        verify(pioneersRetrofitService).getBuilding(anyString(), anyString(), anyString());
//        verify(pioneersRetrofitService).postMove(anyString(), anyString(), any());
//    }
//
//    // ==================== OVERLOADED METHODS TESTS ====================
//
//    @Test
//    void testOverloadedMethods_BothPostMoveVersionsWork() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//        RobberDto robber = new RobberDto(1.0, 2.0, -3.0, "player1");
//        ResourceDto resources = new ResourceDto(1, 2, 3, 4, 5, 6);
//
//        pioneersApi.postMove("game1", "build", building);
//        pioneersApi.postMove("game2", "build", building, robber, resources, "partner");
//
//        verify(pioneersRetrofitService, times(2)).postMove(anyString(), anyString(), any());
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testGetMethods_SpecialCharactersInIds_ReturnsObservable() {
//        pioneersApi.getMap("game@123#test");
//        pioneersApi.getPlayer("game$456", "user%789");
//        pioneersApi.getBuilding("game&abc", "building*xyz");
//
//        verify(pioneersRetrofitService).getMap("Bearer test-token", "game@123#test");
//        verify(pioneersRetrofitService).getPlayer("Bearer test-token", "game$456", "user%789");
//        verify(pioneersRetrofitService).getBuilding("Bearer test-token", "game&abc", "building*xyz");
//    }
//
//    @Test
//    void testPostMove_DifferentBuildingTypes_ReturnsObservable() {
//        pioneersApi.postMove("game1", "build", new CreateBuildingDto(1, 1, -2, 0, "settlement"));
//        pioneersApi.postMove("game2", "build", new CreateBuildingDto(2, 1, -3, 1, "city"));
//        pioneersApi.postMove("game3", "build", new CreateBuildingDto(0, 2, -2, 2, "road"));
//
//        verify(pioneersRetrofitService, times(3)).postMove(eq("Bearer test-token"), anyString(), any());
//    }
//
//    @Test
//    void testGetMethods_LongIds_ReturnsObservable() {
//        String longGameId = "game" + "x".repeat(100);
//        String longUserId = "user" + "y".repeat(100);
//        String longBuildingId = "building" + "z".repeat(100);
//
//        pioneersApi.getMap(longGameId);
//        pioneersApi.getPlayer(longGameId, longUserId);
//        pioneersApi.getBuilding(longGameId, longBuildingId);
//
//        verify(pioneersRetrofitService).getMap("Bearer test-token", longGameId);
//        verify(pioneersRetrofitService).getPlayer("Bearer test-token", longGameId, longUserId);
//        verify(pioneersRetrofitService).getBuilding("Bearer test-token", longGameId, longBuildingId);
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        // Call each method multiple times
//        pioneersApi.getMap("game1");
//        pioneersApi.getMap("game2");
//        pioneersApi.getPlayers("game3");
//        pioneersApi.getPlayers("game4");
//        pioneersApi.getPlayer("game5", "user1");
//        pioneersApi.getPlayer("game6", "user2");
//        pioneersApi.getState("game7");
//        pioneersApi.getBuildings("game8");
//        pioneersApi.getBuilding("game9", "building1");
//        pioneersApi.postMove("game10", "build", building);
//
//        // Verify all calls were made
//        verify(pioneersRetrofitService, times(2)).getMap(anyString(), anyString());
//        verify(pioneersRetrofitService, times(2)).getPlayers(anyString(), anyString());
//        verify(pioneersRetrofitService, times(2)).getPlayer(anyString(), anyString(), anyString());
//        verify(pioneersRetrofitService, times(1)).getState(anyString(), anyString());
//        verify(pioneersRetrofitService, times(1)).getBuildings(anyString(), anyString());
//        verify(pioneersRetrofitService, times(1)).getBuilding(anyString(), anyString(), anyString());
//        verify(pioneersRetrofitService, times(1)).postMove(anyString(), anyString(), any());
//    }
//
//    @Test
//    void testSameGameId_DifferentMethods_ReturnsObservable() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        pioneersApi.getMap("sameGame");
//        pioneersApi.getPlayers("sameGame");
//        pioneersApi.getPlayer("sameGame", "user1");
//        pioneersApi.getState("sameGame");
//        pioneersApi.getBuildings("sameGame");
//        pioneersApi.getBuilding("sameGame", "building1");
//        pioneersApi.postMove("sameGame", "build", building);
//
//        verify(pioneersRetrofitService).getMap(eq("Bearer test-token"), eq("sameGame"));
//        verify(pioneersRetrofitService).getPlayers(eq("Bearer test-token"), eq("sameGame"));
//        verify(pioneersRetrofitService).getPlayer(eq("Bearer test-token"), eq("sameGame"), eq("user1"));
//        verify(pioneersRetrofitService).getState(eq("Bearer test-token"), eq("sameGame"));
//        verify(pioneersRetrofitService).getBuildings(eq("Bearer test-token"), eq("sameGame"));
//        verify(pioneersRetrofitService).getBuilding(eq("Bearer test-token"), eq("sameGame"), eq("building1"));
//        verify(pioneersRetrofitService).postMove(eq("Bearer test-token"), eq("sameGame"), any());
//    }
//
//    // ==================== OBSERVABLE RETURN TYPE TESTS ====================
//
//    @Test
//    void testAllMethods_ReturnCorrectObservableTypes() {
//        CreateBuildingDto building = new CreateBuildingDto(1, 1, -2, 0, "settlement");
//
//        Observable<Response<MapDto>> mapResult = pioneersApi.getMap("game1");
//        Observable<Response<List<PlayerDto>>> playersResult = pioneersApi.getPlayers("game2");
//        Observable<Response<PlayerDto>> playerResult = pioneersApi.getPlayer("game3", "user1");
//        Observable<Response<StateDto>> stateResult = pioneersApi.getState("game4");
//        Observable<Response<List<BuildingDto>>> buildingsResult = pioneersApi.getBuildings("game5");
//        Observable<Response<BuildingDto>> buildingResult = pioneersApi.getBuilding("game6", "building1");
//        Observable<Response<MoveDto>> moveResult = pioneersApi.postMove("game7", "build", building);
//
//        assertNotNull(mapResult);
//        assertNotNull(playersResult);
//        assertNotNull(playerResult);
//        assertNotNull(stateResult);
//        assertNotNull(buildingsResult);
//        assertNotNull(buildingResult);
//        assertNotNull(moveResult);
//
//        // Verify that all return Observable<Response<XxxDto>>
//        assertInstanceOf(Observable.class, mapResult);
//        assertInstanceOf(Observable.class, playersResult);
//        assertInstanceOf(Observable.class, playerResult);
//        assertInstanceOf(Observable.class, stateResult);
//        assertInstanceOf(Observable.class, buildingsResult);
//        assertInstanceOf(Observable.class, buildingResult);
//        assertInstanceOf(Observable.class, moveResult);
//    }
//}