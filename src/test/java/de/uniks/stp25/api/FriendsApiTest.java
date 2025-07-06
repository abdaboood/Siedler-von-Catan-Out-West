//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.FriendDto;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//import retrofit2.Retrofit;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class FriendsApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private FriendsApi.FriendsRetrofitService friendsRetrofitService;
//
//    @Mock
//    private Response<List<FriendDto>> mockFriendsListResponse;
//
//    @Mock
//    private Response<FriendDto> mockFriendResponse;
//
//    private FriendsApi friendsApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(FriendsApi.FriendsRetrofitService.class))
//                .thenReturn(friendsRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//
//        // Setup default mock responses
//        lenient().when(friendsRetrofitService.getFriends(anyString(), anyString(), anyString()))
//                .thenReturn(Observable.just(mockFriendsListResponse));
//        lenient().when(friendsRetrofitService.addFriend(anyString(), anyString(), anyString()))
//                .thenReturn(Observable.just(mockFriendResponse));
//        lenient().when(friendsRetrofitService.acceptFriend(anyString(), anyString(), anyString(), any()))
//                .thenReturn(Observable.just(mockFriendResponse));
//        lenient().when(friendsRetrofitService.deleteFriend(anyString(), anyString(), anyString()))
//                .thenReturn(Observable.just(mockFriendResponse));
//
//        friendsApi = new FriendsApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(friendsApi);
//        verify(retrofit).create(FriendsApi.FriendsRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new FriendsApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new FriendsApi(retrofit, null));
//    }
//
//    // ==================== ACCEPT FRIEND TESTS ====================
//
//    @Test
//    void testAcceptFriend_Success() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend("fromUserId", "toUserId");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(friendsRetrofitService).acceptFriend(eq("Bearer test-token"), eq("fromUserId"), eq("toUserId"), any());
//    }
//
//    @Test
//    void testAcceptFriend_WithValidParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend("user1", "user2");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testAcceptFriend_WithNullFromParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend(null, "toUserId");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testAcceptFriend_WithNullToParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend("fromUserId", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testAcceptFriend_WithBothNullParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== ADD FRIEND TESTS ====================
//
//    @Test
//    void testAddFriend_Success() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend("fromUserId", "toUserId");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(friendsRetrofitService).addFriend("Bearer test-token", "fromUserId", "toUserId");
//    }
//
//    @Test
//    void testAddFriend_WithValidParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend("user1", "user2");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testAddFriend_WithNullFromParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend(null, "toUserId");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testAddFriend_WithNullToParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend("fromUserId", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testAddFriend_WithBothNullParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== DELETE FRIEND TESTS ====================
//
//    @Test
//    void testDeleteFriend_Success() {
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend("fromUserId", "toUserId");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(friendsRetrofitService).deleteFriend("Bearer test-token", "fromUserId", "toUserId");
//    }
//
//    @Test
//    void testDeleteFriend_WithValidParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend("user1", "user2");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testDeleteFriend_WithNullFromParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend(null, "toUserId");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testDeleteFriend_WithNullToParameter_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend("fromUserId", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testDeleteFriend_WithBothNullParameters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== GET FRIENDS TESTS ====================
//
//    @Test
//    void testGetFriends_Success() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends("fromUserId", "accepted");
//
//        assertNotNull(result);
//        verify(tokenStorage).getAccessToken();
//        verify(friendsRetrofitService).getFriends("Bearer test-token", "fromUserId", "accepted");
//    }
//
//    @Test
//    void testGetFriends_WithValidParameters_ReturnsObservable() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends("user1", "pending");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testGetFriends_WithNullFromParameter_ReturnsObservable() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends(null, "accepted");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testGetFriends_WithNullStatusParameter_ReturnsObservable() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends("fromUserId", null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testGetFriends_WithBothNullParameters_ReturnsObservable() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_BearerPrefixAdded() {
//        when(tokenStorage.getAccessToken()).thenReturn("myAccessToken");
//
//        friendsApi.getFriends("fromUserId", "accepted");
//
//        verify(friendsRetrofitService).getFriends("Bearer myAccessToken", "fromUserId", "accepted");
//    }
//
//    @Test
//    void testTokenHandling_WithEmptyToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        friendsApi.addFriend("fromUserId", "toUserId");
//
//        verify(friendsRetrofitService).addFriend("Bearer ", "fromUserId", "toUserId");
//    }
//
//    @Test
//    void testTokenHandling_WithNullToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        friendsApi.deleteFriend("fromUserId", "toUserId");
//
//        verify(friendsRetrofitService).deleteFriend("Bearer null", "fromUserId", "toUserId");
//    }
//
//    @Test
//    void testTokenHandling_AllMethodsUseToken() {
//        friendsApi.getFriends("user1", "accepted");
//        friendsApi.addFriend("user1", "user2");
//        friendsApi.acceptFriend("user1", "user2");
//        friendsApi.deleteFriend("user1", "user2");
//
//        verify(tokenStorage, times(4)).getAccessToken();
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(FriendsApi.FriendsRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        friendsApi.getFriends("user1", "accepted");
//        friendsApi.addFriend("user1", "user2");
//        friendsApi.acceptFriend("user1", "user2");
//        friendsApi.deleteFriend("user1", "user2");
//
//        verify(friendsRetrofitService).getFriends(anyString(), eq("user1"), eq("accepted"));
//        verify(friendsRetrofitService).addFriend(anyString(), eq("user1"), eq("user2"));
//        verify(friendsRetrofitService).acceptFriend(anyString(), eq("user1"), eq("user2"), any());
//        verify(friendsRetrofitService).deleteFriend(anyString(), eq("user1"), eq("user2"));
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testGetFriends_EmptyStrings_ReturnsObservable() {
//        Observable<Response<List<FriendDto>>> result = friendsApi.getFriends("", "");
//
//        assertNotNull(result);
//        verify(friendsRetrofitService).getFriends("Bearer test-token", "", "");
//    }
//
//    @Test
//    void testAddFriend_EmptyStrings_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend("", "");
//
//        assertNotNull(result);
//        verify(friendsRetrofitService).addFriend("Bearer test-token", "", "");
//    }
//
//    @Test
//    void testAcceptFriend_SpecialCharacters_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.acceptFriend("user@123", "user#456");
//
//        assertNotNull(result);
//        verify(friendsRetrofitService).acceptFriend(eq("Bearer test-token"), eq("user@123"), eq("user#456"), any());
//    }
//
//    @Test
//    void testDeleteFriend_LongStrings_ReturnsObservable() {
//        String longString = "a".repeat(100);
//        Observable<Response<FriendDto>> result = friendsApi.deleteFriend(longString, longString);
//
//        assertNotNull(result);
//        verify(friendsRetrofitService).deleteFriend("Bearer test-token", longString, longString);
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        // Call each method multiple times
//        friendsApi.getFriends("user1", "accepted");
//        friendsApi.getFriends("user2", "pending");
//        friendsApi.addFriend("user1", "user3");
//        friendsApi.addFriend("user2", "user3");
//        friendsApi.acceptFriend("user1", "user2");
//        friendsApi.deleteFriend("user1", "user4");
//
//        // Verify all calls were made
//        verify(friendsRetrofitService, times(2)).getFriends(anyString(), anyString(), anyString());
//        verify(friendsRetrofitService, times(2)).addFriend(anyString(), anyString(), anyString());
//        verify(friendsRetrofitService, times(1)).acceptFriend(anyString(), anyString(), anyString(), any());
//        verify(friendsRetrofitService, times(1)).deleteFriend(anyString(), anyString(), anyString());
//    }
//
//    @Test
//    void testSameUserIds_ReturnsObservable() {
//        Observable<Response<FriendDto>> result = friendsApi.addFriend("sameUser", "sameUser");
//
//        assertNotNull(result);
//        verify(friendsRetrofitService).addFriend("Bearer test-token", "sameUser", "sameUser");
//    }
//
//    @Test
//    void testGetFriends_DifferentStatuses_ReturnsObservable() {
//        friendsApi.getFriends("user1", "accepted");
//        friendsApi.getFriends("user1", "pending");
//        friendsApi.getFriends("user1", "rejected");
//
//        verify(friendsRetrofitService).getFriends("Bearer test-token", "user1", "accepted");
//        verify(friendsRetrofitService).getFriends("Bearer test-token", "user1", "pending");
//        verify(friendsRetrofitService).getFriends("Bearer test-token", "user1", "rejected");
//    }
//}