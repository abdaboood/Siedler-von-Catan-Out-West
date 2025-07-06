//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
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
//@SuppressWarnings("ALL")
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class GamesApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private GamesApi.GamesRetrofitService gamesRetrofitService;
//
//    @Mock
//    private Response<GameDto> mockGameResponse;
//
//    @Mock
//    private Response<List<GameDto>> mockGamesListResponse;
//
//    private GamesApi gamesApi;
//
//    @BeforeEach
//    void setUp() {
//        lenient().when(retrofit.create(GamesApi.GamesRetrofitService.class))
//                .thenReturn(gamesRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//
//        // Setup default mock responses
//        lenient().when(gamesRetrofitService.createGame(anyString(), any()))
//                .thenReturn(Observable.just(mockGameResponse));
//        lenient().when(gamesRetrofitService.getAllGames(anyString()))
//                .thenReturn(Observable.just(mockGamesListResponse));
//        lenient().when(gamesRetrofitService.getGame(anyString(), anyString()))
//                .thenReturn(Observable.just(mockGameResponse));
//        lenient().when(gamesRetrofitService.deleteGame(anyString(), anyString()))
//                .thenReturn(Observable.just(mockGameResponse));
//        lenient().when(gamesRetrofitService.patchGame(anyString(), anyString(), any()))
//                .thenReturn(Observable.just(mockGameResponse));
//
//        gamesApi = new GamesApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(gamesApi);
//        verify(retrofit).create(GamesApi.GamesRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new GamesApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new GamesApi(retrofit, null));
//    }
//
//    // ==================== CREATE GAME TESTS ====================
//
//    @Test
//    void testCreateGame_Success() {
//        GameSettingsDto settings = new GameSettingsDto(5, 12);
//
//        Observable<Response<GameDto>> result = gamesApi.createGame("TestGame", "password123", settings, true);
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(gamesRetrofitService).createGame(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGame_WithEmptyName_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(3, 10);
//
//        Observable<Response<GameDto>> result = gamesApi.createGame("", "password123", settings, false);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).createGame(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGame_WithNullPassword_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(3, 10);
//
//        Observable<Response<GameDto>> result = gamesApi.createGame("TestGame", null, settings, true);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).createGame(eq("Bearer test-token"), any());
//    }
//
//
//
//    @Test
//    void testCreateGame_WithDifferentStartedValues() {
//        GameSettingsDto settings = new GameSettingsDto(4, 8);
//
//        gamesApi.createGame("Game1", "pass1", settings, true);
//        gamesApi.createGame("Game2", "pass2", settings, false);
//
//        verify(gamesRetrofitService, times(2)).createGame(eq("Bearer test-token"), any());
//    }
//
//    // ==================== GET ALL GAMES TESTS ====================
//
//    @Test
//    void testGetAllGames_Success() {
//        Observable<Response<List<GameDto>>> result = gamesApi.getAllGames("access-token");
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).getAllGames("Bearer access-token");
//    }
//
//    @Test
//    void testGetAllGames_WithEmptyToken_ReturnsObservable() {
//        Observable<Response<List<GameDto>>> result = gamesApi.getAllGames("");
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).getAllGames("Bearer ");
//    }
//
//    @Test
//    void testGetAllGames_WithNullToken_ReturnsObservable() {
//        Observable<Response<List<GameDto>>> result = gamesApi.getAllGames(null);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).getAllGames("Bearer null");
//    }
//
//    @Test
//    void testGetAllGames_DifferentTokens_ReturnsObservable() {
//        gamesApi.getAllGames("token1");
//        gamesApi.getAllGames("token2");
//        gamesApi.getAllGames("very-long-token-with-special-chars@123");
//
//        verify(gamesRetrofitService).getAllGames("Bearer token1");
//        verify(gamesRetrofitService).getAllGames("Bearer token2");
//        verify(gamesRetrofitService).getAllGames("Bearer very-long-token-with-special-chars@123");
//    }
//
//    // ==================== GET GAME TESTS ====================
//
//    @Test
//    void testGetGame_Success() {
//        Observable<Response<GameDto>> result = gamesApi.getGame("game123");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(gamesRetrofitService).getGame("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testGetGame_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<GameDto>> result = gamesApi.getGame("");
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).getGame("Bearer test-token", "");
//    }
//
//
//    // ==================== DELETE GAME TESTS ====================
//
//    @Test
//    void testDeleteGame_Success() {
//        Observable<Response<GameDto>> result = gamesApi.deleteGame("game123");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(gamesRetrofitService).deleteGame("Bearer test-token", "game123");
//    }
//
//    @Test
//    void testDeleteGame_WithEmptyGameId_ReturnsObservable() {
//        Observable<Response<GameDto>> result = gamesApi.deleteGame("");
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).deleteGame("Bearer test-token", "");
//    }
//
//    @Test
//    void testDeleteGame_WithSpecialCharacters_ReturnsObservable() {
//        Observable<Response<GameDto>> result = gamesApi.deleteGame("game@123#test");
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).deleteGame("Bearer test-token", "game@123#test");
//    }
//
//    // ==================== PATCH GAME TESTS ====================
//
//    @Test
//    void testPatchGame_Success() {
//        GameSettingsDto settings = new GameSettingsDto(7, 15);
//
//        Observable<Response<GameDto>> result = gamesApi.patchGame("game123", "user456", "NewName", "newPassword", true, settings);
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(gamesRetrofitService).patchGame(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPatchGame_WithNullOwner_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(3, 10);
//
//        Observable<Response<GameDto>> result = gamesApi.patchGame("game123", null, "NewName", "newPassword", false, settings);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).patchGame(eq("Bearer test-token"), eq("game123"), any());
//    }
//
//    @Test
//    void testPatchGame_WithEmptyValues_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(1, 5);
//
//        Observable<Response<GameDto>> result = gamesApi.patchGame("", "", "", "", null, settings);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).patchGame(eq("Bearer test-token"), eq(""), any());
//    }
//
//    @Test
//    void testPatchGame_WithNullStarted_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(6, 12);
//
//        Observable<Response<GameDto>> result = gamesApi.patchGame("gameId", "userId", "name", "password", null, settings);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).patchGame(eq("Bearer test-token"), eq("gameId"), any());
//    }
//
//
//
//    @Test
//    void testPatchGame_WithSpecialCharacters_ReturnsObservable() {
//        GameSettingsDto settings = new GameSettingsDto(4, 9);
//
//        Observable<Response<GameDto>> result = gamesApi.patchGame("game@123", "user#456", "Name with spaces!", "p@ssw0rd!", false, settings);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).patchGame(eq("Bearer test-token"), eq("game@123"), any());
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_WithEmptyToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        gamesApi.deleteGame("gameId");
//
//        verify(gamesRetrofitService).deleteGame("Bearer ", "gameId");
//    }
//
//    @Test
//    void testTokenHandling_WithNullToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        gamesApi.getGame("gameId");
//
//        verify(gamesRetrofitService).getGame("Bearer null", "gameId");
//    }
//
//    @Test
//    void testTokenHandling_AllMethodsUseToken() {
//        GameSettingsDto settings = new GameSettingsDto(3, 10);
//
//        gamesApi.createGame("TestGame", "password", settings, false);
//        gamesApi.getGame("gameId");
//        gamesApi.deleteGame("gameId");
//        gamesApi.patchGame("gameId", "userId", "name", "password", true, settings);
//
//        // getAllGames uses explicit token parameter, others use tokenStorage
//        verify(tokenStorage, times(4)).getAccessToken();
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(GamesApi.GamesRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        GameSettingsDto settings = new GameSettingsDto(3, 10);
//
//        gamesApi.createGame("TestGame", "password", settings, false);
//        gamesApi.getAllGames("token");
//        gamesApi.getGame("gameId");
//        gamesApi.deleteGame("gameId");
//        gamesApi.patchGame("gameId", "userId", "name", "password", true, settings);
//
//        verify(gamesRetrofitService).createGame(anyString(), any());
//        verify(gamesRetrofitService).getAllGames(anyString());
//        verify(gamesRetrofitService).getGame(anyString(), anyString());
//        verify(gamesRetrofitService).deleteGame(anyString(), anyString());
//        verify(gamesRetrofitService).patchGame(anyString(), anyString(), any());
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testCreateGame_LongStrings_ReturnsObservable() {
//        String longString = "a".repeat(100);
//        GameSettingsDto settings = new GameSettingsDto(2, 6);
//
//        Observable<Response<GameDto>> result = gamesApi.createGame(longString, longString, settings, true);
//
//        assertNotNull(result);
//        verify(gamesRetrofitService).createGame(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testDifferentGameSettings_AreAccepted() {
//        GameSettingsDto settings1 = new GameSettingsDto(1, 5);
//        GameSettingsDto settings2 = new GameSettingsDto(10, 20);
//        GameSettingsDto settings3 = new GameSettingsDto(0, 0);
//
//        gamesApi.createGame("Game1", "pass1", settings1, true);
//        gamesApi.createGame("Game2", "pass2", settings2, false);
//        gamesApi.patchGame("game1", "user1", "newName", "newPass", null, settings3);
//
//        verify(gamesRetrofitService, times(2)).createGame(anyString(), any());
//        verify(gamesRetrofitService, times(1)).patchGame(anyString(), anyString(), any());
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        GameSettingsDto settings1 = new GameSettingsDto(3, 8);
//        GameSettingsDto settings2 = new GameSettingsDto(5, 12);
//
//        // Call each method multiple times
//        gamesApi.createGame("Game1", "pass1", settings1, true);
//        gamesApi.createGame("Game2", "pass2", settings2, false);
//        gamesApi.getAllGames("token1");
//        gamesApi.getAllGames("token2");
//        gamesApi.getGame("game1");
//        gamesApi.getGame("game2");
//        gamesApi.deleteGame("game3");
//        gamesApi.patchGame("game4", "user1", "name", "password", true, settings1);
//
//        // Verify all calls were made
//        verify(gamesRetrofitService, times(2)).createGame(anyString(), any());
//        verify(gamesRetrofitService, times(2)).getAllGames(anyString());
//        verify(gamesRetrofitService, times(2)).getGame(anyString(), anyString());
//        verify(gamesRetrofitService, times(1)).deleteGame(anyString(), anyString());
//        verify(gamesRetrofitService, times(1)).patchGame(anyString(), anyString(), any());
//    }
//
//    @Test
//    void testCreateGame_WithVariousStartedFlags() {
//        GameSettingsDto settings = new GameSettingsDto(4, 10);
//
//        // Test both started states
//        gamesApi.createGame("StartedGame", "pass1", settings, true);
//        gamesApi.createGame("NotStartedGame", "pass2", settings, false);
//
//        verify(gamesRetrofitService, times(2)).createGame(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testPatchGame_WithVariousStartedStates() {
//        GameSettingsDto settings = new GameSettingsDto(3, 8);
//
//        // Test all possible started states
//        gamesApi.patchGame("game1", "user1", "name1", "pass1", true, settings);
//        gamesApi.patchGame("game2", "user2", "name2", "pass2", false, settings);
//        gamesApi.patchGame("game3", "user3", "name3", "pass3", null, settings);
//
//        verify(gamesRetrofitService, times(3)).patchGame(eq("Bearer test-token"), anyString(), any());
//    }
//}