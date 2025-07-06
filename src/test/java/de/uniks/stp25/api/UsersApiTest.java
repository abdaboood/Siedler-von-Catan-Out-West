//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.LoginResultDto;
//import de.uniks.stp25.api.dto.User;
//import de.uniks.stp25.api.dto.UserDto;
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
//public class UsersApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private UsersApi.UsersRetrofitService usersRetrofitService;
//
//    @Mock
//    private Observable<Response<UserDto>> mockUserResponseObservable;
//
//    @Mock
//    private Observable<Response<LoginResultDto>> mockLoginResultResponseObservable;
//
//    @Mock
//    private Observable<Response<List<User>>> mockUsersListResponseObservable;
//
//    private UsersApi usersApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(UsersApi.UsersRetrofitService.class))
//                .thenReturn(usersRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//
//        // Setup default mock responses
//        lenient().when(usersRetrofitService.getUser(anyString(), anyString()))
//                .thenReturn(mockUserResponseObservable);
//        lenient().when(usersRetrofitService.patchUser(anyString(), anyString(), any()))
//                .thenReturn(mockLoginResultResponseObservable);
//        lenient().when(usersRetrofitService.getUsers(anyString()))
//                .thenReturn(mockUsersListResponseObservable);
//
//        usersApi = new UsersApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(usersApi);
//        verify(retrofit).create(UsersApi.UsersRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new UsersApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new UsersApi(retrofit, null));
//    }
//
//    // ==================== GET USER TESTS ====================
//
//    @Test
//    void testGetUser_Success() {
//        Observable<Response<UserDto>> result = usersApi.getUser("access-token", "user123");
//
//        assertNotNull(result);
//        assertEquals(mockUserResponseObservable, result);
//        verify(usersRetrofitService).getUser("Bearer access-token", "user123");
//    }
//
//    @Test
//    void testGetUser_WithValidParameters_ReturnsObservable() {
//        Observable<Response<UserDto>> result = usersApi.getUser("token456", "user789");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(usersRetrofitService).getUser("Bearer token456", "user789");
//    }
//
//    @Test
//    void testGetUser_WithEmptyAccessToken_ReturnsObservable() {
//        Observable<Response<UserDto>> result = usersApi.getUser("", "user123");
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUser("Bearer ", "user123");
//    }
//
//    @Test
//    void testGetUser_WithNullAccessToken_ReturnsObservable() {
//        Observable<Response<UserDto>> result = usersApi.getUser(null, "user123");
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUser("Bearer null", "user123");
//    }
//
//    @Test
//    void testGetUser_WithEmptyUserId_ReturnsObservable() {
//        Observable<Response<UserDto>> result = usersApi.getUser("access-token", "");
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUser("Bearer access-token", "");
//    }
//
//    @Test
//    void testGetUser_WithNullUserId_ReturnsNull() {
//        Observable<Response<UserDto>> result = usersApi.getUser("access-token", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testGetUser_WithBothNullParameters_ReturnsNull() {
//        Observable<Response<UserDto>> result = usersApi.getUser(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== PATCH USER TESTS ====================
//
//    @Test
//    void testPatchUser_Success() {
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser("user123", "NewName", "online", "avatar.png", "newPassword");
//
//        assertNotNull(result);
//        assertEquals(mockLoginResultResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testPatchUser_WithValidParameters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser("user456", "UpdatedUser", "away", "new_avatar.jpg", "secret123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user456"), any());
//    }
//
//    @Test
//    void testPatchUser_WithNullValues_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser("user123", null, null, null, null);
//
//        assertNotNull(result);
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testPatchUser_WithEmptyValues_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser("user123", "", "", "", "");
//
//        assertNotNull(result);
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testPatchUser_WithNullUserId_ReturnsNull() {
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser(null, "Name", "online", "avatar.png", "password");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testPatchUser_PartialUpdate_ReturnsObservable() {
//        // Only update name and status, leave avatar and password null
//        Observable<Response<LoginResultDto>> result = usersApi.patchUser("user123", "OnlyNameChanged", "offline", null, null);
//
//        assertNotNull(result);
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testPatchUser_DifferentStatuses_ReturnsObservable() {
//        usersApi.patchUser("user1", "User1", "online", "avatar1.png", "pass1");
//        usersApi.patchUser("user2", "User2", "offline", "avatar2.png", "pass2");
//        usersApi.patchUser("user3", "User3", "away", "avatar3.png", "pass3");
//        usersApi.patchUser("user4", "User4", "busy", "avatar4.png", "pass4");
//
//        verify(usersRetrofitService, times(4)).patchUser(eq("Bearer test-token"), anyString(), any());
//    }
//
//    // ==================== GET USERS TESTS ====================
//
//    @Test
//    void testGetUsers_Success() {
//        Observable<Response<List<User>>> result = usersApi.getUsers("access-token");
//
//        assertNotNull(result);
//        assertEquals(mockUsersListResponseObservable, result);
//        verify(usersRetrofitService).getUsers("Bearer access-token");
//    }
//
//    @Test
//    void testGetUsers_WithValidParameter_ReturnsObservable() {
//        Observable<Response<List<User>>> result = usersApi.getUsers("token789");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(usersRetrofitService).getUsers("Bearer token789");
//    }
//
//    @Test
//    void testGetUsers_WithEmptyAccessToken_ReturnsObservable() {
//        Observable<Response<List<User>>> result = usersApi.getUsers("");
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUsers("Bearer ");
//    }
//
//    @Test
//    void testGetUsers_WithNullAccessToken_ReturnsObservable() {
//        Observable<Response<List<User>>> result = usersApi.getUsers(null);
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUsers("Bearer null");
//    }
//
//    @Test
//    void testGetUsers_WithLongToken_ReturnsObservable() {
//        String longToken = "very-long-access-token-" + "x".repeat(100);
//
//        Observable<Response<List<User>>> result = usersApi.getUsers(longToken);
//
//        assertNotNull(result);
//        verify(usersRetrofitService).getUsers("Bearer " + longToken);
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_GetUserUsesExplicitToken() {
//        usersApi.getUser("explicit-token", "user123");
//
//        verify(usersRetrofitService).getUser("Bearer explicit-token", "user123");
//        // Should NOT use tokenStorage for getUser
//        verify(tokenStorage, never()).getAccessToken();
//    }
//
//    @Test
//    void testTokenHandling_GetUsersUsesExplicitToken() {
//        usersApi.getUsers("explicit-token");
//
//        verify(usersRetrofitService).getUsers("Bearer explicit-token");
//        // Should NOT use tokenStorage for getUsers
//        verify(tokenStorage, never()).getAccessToken();
//    }
//
//    @Test
//    void testTokenHandling_PatchUserUsesTokenStorage() {
//        usersApi.patchUser("user123", "Name", "online", "avatar.png", "password");
//
//        verify(tokenStorage).getAccessToken();
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testTokenHandling_PatchUserWithEmptyTokenStorage_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        usersApi.patchUser("user123", "Name", "online", "avatar.png", "password");
//
//        verify(usersRetrofitService).patchUser(eq("Bearer "), eq("user123"), any());
//    }
//
//    @Test
//    void testTokenHandling_PatchUserWithNullTokenStorage_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        usersApi.patchUser("user123", "Name", "online", "avatar.png", "password");
//
//        verify(usersRetrofitService).patchUser(eq("Bearer null"), eq("user123"), any());
//    }
//
//    @Test
//    void testTokenHandling_MixedTokenUsage() {
//        // These methods use explicit tokens
//        usersApi.getUser("token1", "user1");
//        usersApi.getUsers("token2");
//
//        // This method uses tokenStorage
//        usersApi.patchUser("user2", "Name", "online", "avatar.png", "password");
//
//        verify(usersRetrofitService).getUser("Bearer token1", "user1");
//        verify(usersRetrofitService).getUsers("Bearer token2");
//        verify(tokenStorage, times(1)).getAccessToken(); // Only for patchUser
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user2"), any());
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(UsersApi.UsersRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        usersApi.getUser("token1", "user1");
//        usersApi.patchUser("user2", "Name", "online", "avatar.png", "password");
//        usersApi.getUsers("token3");
//
//        verify(usersRetrofitService).getUser(anyString(), anyString());
//        verify(usersRetrofitService).patchUser(anyString(), anyString(), any());
//        verify(usersRetrofitService).getUsers(anyString());
//    }
//
//    @Test
//    void testRetrofitServiceCalls_CorrectParameters() {
//        usersApi.getUser("access-token", "user123");
//        usersApi.patchUser("user456", "UpdatedName", "away", "new_avatar.png", "newPass");
//        usersApi.getUsers("list-token");
//
//        verify(usersRetrofitService).getUser("Bearer access-token", "user123");
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user456"), any());
//        verify(usersRetrofitService).getUsers("Bearer list-token");
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testGetUser_SpecialCharactersInParameters_ReturnsObservable() {
//        usersApi.getUser("token@123#test", "user$456%xyz");
//
//        verify(usersRetrofitService).getUser("Bearer token@123#test", "user$456%xyz");
//    }
//
//    @Test
//    void testPatchUser_SpecialCharactersInFields_ReturnsObservable() {
//        usersApi.patchUser("user@123", "Name with spaces!", "status#special", "avatar/path.png", "p@ssw0rd!");
//
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user@123"), any());
//    }
//
//    @Test
//    void testPatchUser_LongValues_ReturnsObservable() {
//        String longName = "Name" + "x".repeat(100);
//        String longStatus = "status" + "y".repeat(50);
//        String longAvatar = "avatar" + "z".repeat(75);
//        String longPassword = "password" + "a".repeat(80);
//
//        usersApi.patchUser("user123", longName, longStatus, longAvatar, longPassword);
//
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("user123"), any());
//    }
//
//    @Test
//    void testGetUsers_DifferentTokenFormats_ReturnsObservable() {
//        usersApi.getUsers("simple-token");
//        usersApi.getUsers("token.with.dots");
//        usersApi.getUsers("token_with_underscores");
//        usersApi.getUsers("TOKEN-WITH-DASHES");
//
//        verify(usersRetrofitService).getUsers("Bearer simple-token");
//        verify(usersRetrofitService).getUsers("Bearer token.with.dots");
//        verify(usersRetrofitService).getUsers("Bearer token_with_underscores");
//        verify(usersRetrofitService).getUsers("Bearer TOKEN-WITH-DASHES");
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        // Call each method multiple times
//        usersApi.getUser("token1", "user1");
//        usersApi.getUser("token2", "user2");
//        usersApi.patchUser("user3", "Name3", "online", "avatar3.png", "pass3");
//        usersApi.patchUser("user4", "Name4", "offline", "avatar4.png", "pass4");
//        usersApi.getUsers("token5");
//        usersApi.getUsers("token6");
//
//        // Verify all calls were made
//        verify(usersRetrofitService, times(2)).getUser(anyString(), anyString());
//        verify(usersRetrofitService, times(2)).patchUser(anyString(), anyString(), any());
//        verify(usersRetrofitService, times(2)).getUsers(anyString());
//
//        // Verify tokenStorage was only used for patchUser calls
//        verify(tokenStorage, times(2)).getAccessToken();
//    }
//
//    @Test
//    void testSameUser_DifferentMethods_ReturnsObservable() {
//        usersApi.getUser("token1", "sameUser");
//        usersApi.patchUser("sameUser", "UpdatedName", "away", "new_avatar.png", "newPassword");
//
//        verify(usersRetrofitService).getUser("Bearer token1", "sameUser");
//        verify(usersRetrofitService).patchUser(eq("Bearer test-token"), eq("sameUser"), any());
//    }
//
//    @Test
//    void testPatchUser_OnlyUpdateSpecificFields() {
//        // Test updating only name
//        usersApi.patchUser("user1", "NewName", null, null, null);
//
//        // Test updating only status
//        usersApi.patchUser("user2", null, "busy", null, null);
//
//        // Test updating only avatar
//        usersApi.patchUser("user3", null, null, "cool_avatar.jpg", null);
//
//        // Test updating only password
//        usersApi.patchUser("user4", null, null, null, "securePassword123");
//
//        verify(usersRetrofitService, times(4)).patchUser(eq("Bearer test-token"), anyString(), any());
//    }
//
//    @Test
//    void testDifferentUserStatuses_ValidStatuses() {
//        String[] statuses = {"online", "offline", "away", "busy", "invisible", "dnd"};
//
//        for (int i = 0; i < statuses.length; i++) {
//            usersApi.patchUser("user" + i, "User" + i, statuses[i], "avatar" + i + ".png", "pass" + i);
//        }
//
//        verify(usersRetrofitService, times(statuses.length)).patchUser(eq("Bearer test-token"), anyString(), any());
//    }
//
//    // ==================== OBSERVABLE RETURN TYPE TESTS ====================
//
//    @Test
//    void testAllMethods_ReturnCorrectObservableTypes() {
//        Observable<Response<UserDto>> userResult = usersApi.getUser("token1", "user1");
//        Observable<Response<LoginResultDto>> patchResult = usersApi.patchUser("user2", "Name", "online", "avatar.png", "password");
//        Observable<Response<List<User>>> usersResult = usersApi.getUsers("token3");
//
//        assertNotNull(userResult);
//        assertNotNull(patchResult);
//        assertNotNull(usersResult);
//
//        // Verify that all return Observable<Response<XxxDto>>
//        assertInstanceOf(Observable.class, userResult);
//        assertInstanceOf(Observable.class, patchResult);
//        assertInstanceOf(Observable.class, usersResult);
//
//        // Verify correct mock observables are returned
//        assertEquals(mockUserResponseObservable, userResult);
//        assertEquals(mockLoginResultResponseObservable, patchResult);
//        assertEquals(mockUsersListResponseObservable, usersResult);
//    }
//
//    @Test
//    void testReturnTypes_DifferentResponseTypes() {
//        // getUser returns Observable<Response<UserDto>>
//        Observable<Response<UserDto>> userResult = usersApi.getUser("token", "user1");
//        assertNotNull(userResult);
//
//        // patchUser returns Observable<Response<LoginResultDto>> (different from UserDto!)
//        Observable<Response<LoginResultDto>> patchResult = usersApi.patchUser("user1", "Name", "online", "avatar.png", "password");
//        assertNotNull(patchResult);
//
//        // getUsers returns Observable<Response<List<User>>> (List wrapper)
//        Observable<Response<List<User>>> usersResult = usersApi.getUsers("token");
//        assertNotNull(usersResult);
//    }
//}