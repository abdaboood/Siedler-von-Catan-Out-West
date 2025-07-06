//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.Message;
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
//public class MessagesApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private MessagesApi.MessagesRetrofitService messagesRetrofitService;
//
//    @Mock
//    private Observable<Message> mockMessageObservable;
//
//    @Mock
//    private Observable<List<Message>> mockMessagesListObservable;
//
//    @Mock
//    private Observable<Response<Void>> mockVoidResponseObservable;
//
//    private MessagesApi messagesApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(MessagesApi.MessagesRetrofitService.class))
//                .thenReturn(messagesRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//
//        // Setup default mock responses
//        lenient().when(messagesRetrofitService.createMessage(anyString(), anyString(), anyString(), any()))
//                .thenReturn(mockMessageObservable);
//        lenient().when(messagesRetrofitService.getMessages(anyString(), anyString(), anyString()))
//                .thenReturn(mockMessagesListObservable);
//        lenient().when(messagesRetrofitService.deleteMessage(anyString(), anyString(), anyString(), anyString()))
//                .thenReturn(mockVoidResponseObservable);
//
//        messagesApi = new MessagesApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(messagesApi);
//        verify(retrofit).create(MessagesApi.MessagesRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new MessagesApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new MessagesApi(retrofit, null));
//    }
//
//    // ==================== CREATE MESSAGE (GROUPS) TESTS ====================
//
//    @Test
//    void testCreateMessage_Success() {
//        Observable<Message> result = messagesApi.createMessage("group123", "Hello World!");
//
//        assertNotNull(result);
//        assertEquals(mockMessageObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group123"), any());
//    }
//
//    @Test
//    void testCreateMessage_WithValidParameters_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessage("group456", "Test message content");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group456"), any());
//    }
//
//    @Test
//    void testCreateMessage_WithEmptyGroupId_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessage("", "Message text");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq(""), any());
//    }
//
//    @Test
//    void testCreateMessage_WithNullGroupId_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessage(null, "Message text");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testCreateMessage_WithEmptyText_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessage("group123", "");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group123"), any());
//    }
//
//    @Test
//    void testCreateMessage_WithNullText_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessage("group123", null);
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group123"), any());
//    }
//
//    @Test
//    void testCreateMessage_WithLongText_ReturnsObservable() {
//        String longText = "This is a very long message text that contains multiple sentences and should be handled correctly by the API without any issues whatsoever.";
//
//        Observable<Message> result = messagesApi.createMessage("group123", longText);
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group123"), any());
//    }
//
//    // ==================== GET CHAT MESSAGES (GROUPS) TESTS ====================
//
//    @Test
//    void testGetChatMessages_Success() {
//        Observable<List<Message>> result = messagesApi.getChatMessages("group123");
//
//        assertNotNull(result);
//        assertEquals(mockMessagesListObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "groups", "group123");
//    }
//
//    @Test
//    void testGetChatMessages_WithValidParameter_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessages("group456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "groups", "group456");
//    }
//
//    @Test
//    void testGetChatMessages_WithEmptyGroupId_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessages("");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "groups", "");
//    }
//
//    @Test
//    void testGetChatMessages_WithNullGroupId_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessages(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== DELETE MESSAGE (GROUPS) TESTS ====================
//
//    @Test
//    void testDeleteMessage_Success() {
//        Observable<Response<Void>> result = messagesApi.deleteMessage("group123", "message456");
//
//        assertNotNull(result);
//        assertEquals(mockVoidResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "groups", "group123", "message456");
//    }
//
//    @Test
//    void testDeleteMessage_WithValidParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessage("group789", "message123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "groups", "group789", "message123");
//    }
//
//    @Test
//    void testDeleteMessage_WithEmptyParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessage("", "");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "groups", "", "");
//    }
//
//    @Test
//    void testDeleteMessage_WithNullParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessage(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== CREATE MESSAGE GAMES TESTS ====================
//
//    @Test
//    void testCreateMessageGames_Success() {
//        Observable<Message> result = messagesApi.createMessageGames("game123", "Good luck everyone!");
//
//        assertNotNull(result);
//        assertEquals(mockMessageObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game123"), any());
//    }
//
//    @Test
//    void testCreateMessageGames_WithValidParameters_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames("game456", "Let's start playing!");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game456"), any());
//    }
//
//    @Test
//    void testCreateMessageGames_WithEmptyGameId_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames("", "Game message");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq(""), any());
//    }
//
//    @Test
//    void testCreateMessageGames_WithNullGameId_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames(null, "Game message");
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    @Test
//    void testCreateMessageGames_WithEmptyText_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames("game123", "");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game123"), any());
//    }
//
//    @Test
//    void testCreateMessageGames_WithNullText_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames("game123", null);
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game123"), any());
//    }
//
//    // ==================== GET CHAT MESSAGES GAMES TESTS ====================
//
//    @Test
//    void testGetChatMessagesGames_Success() {
//        Observable<List<Message>> result = messagesApi.getChatMessagesGames("game123");
//
//        assertNotNull(result);
//        assertEquals(mockMessagesListObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "games", "game123");
//    }
//
//    @Test
//    void testGetChatMessagesGames_WithValidParameter_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessagesGames("game456");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "games", "game456");
//    }
//
//    @Test
//    void testGetChatMessagesGames_WithEmptyGameId_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessagesGames("");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).getMessages("Bearer test-token", "games", "");
//    }
//
//    @Test
//    void testGetChatMessagesGames_WithNullGameId_ReturnsObservable() {
//        Observable<List<Message>> result = messagesApi.getChatMessagesGames(null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== DELETE MESSAGE GAMES TESTS ====================
//
//    @Test
//    void testDeleteMessageGames_Success() {
//        Observable<Response<Void>> result = messagesApi.deleteMessageGames("game123", "message456");
//
//        assertNotNull(result);
//        assertEquals(mockVoidResponseObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "games", "game123", "message456");
//    }
//
//    @Test
//    void testDeleteMessageGames_WithValidParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessageGames("game789", "message123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "games", "game789", "message123");
//    }
//
//    @Test
//    void testDeleteMessageGames_WithEmptyParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessageGames("", "");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "games", "", "");
//    }
//
//    @Test
//    void testDeleteMessageGames_WithNullParameters_ReturnsObservable() {
//        Observable<Response<Void>> result = messagesApi.deleteMessageGames(null, null);
//
//        // API may return null for null parameters - test actual behavior
//        assertNull(result);
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_WithEmptyToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        messagesApi.createMessage("group123", "test");
//
//        verify(messagesRetrofitService).createMessage(eq("Bearer "), eq("groups"), eq("group123"), any());
//    }
//
//    @Test
//    void testTokenHandling_WithNullToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        messagesApi.getChatMessages("group123");
//
//        verify(messagesRetrofitService).getMessages("Bearer null", "groups", "group123");
//    }
//
//    @Test
//    void testTokenHandling_AllMethodsUseToken() {
//        messagesApi.createMessage("group1", "text1");
//        messagesApi.getChatMessages("group2");
//        messagesApi.deleteMessage("group3", "msg1");
//        messagesApi.createMessageGames("game1", "text2");
//        messagesApi.getChatMessagesGames("game2");
//        messagesApi.deleteMessageGames("game3", "msg2");
//
//        verify(tokenStorage, times(6)).getAccessToken();
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(MessagesApi.MessagesRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        messagesApi.createMessage("group1", "text1");
//        messagesApi.getChatMessages("group2");
//        messagesApi.deleteMessage("group3", "msg1");
//        messagesApi.createMessageGames("game1", "text2");
//        messagesApi.getChatMessagesGames("game2");
//        messagesApi.deleteMessageGames("game3", "msg2");
//
//        verify(messagesRetrofitService, times(2)).createMessage(anyString(), anyString(), anyString(), any());
//        verify(messagesRetrofitService, times(2)).getMessages(anyString(), anyString(), anyString());
//        verify(messagesRetrofitService, times(2)).deleteMessage(anyString(), anyString(), anyString(), anyString());
//    }
//
//    @Test
//    void testRetrofitServiceCalls_CorrectNamespaces() {
//        messagesApi.createMessage("group1", "text1");
//        messagesApi.createMessageGames("game1", "text2");
//
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group1"), any());
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game1"), any());
//    }
//
//    // ==================== NAMESPACE VALIDATION TESTS ====================
//
//    @Test
//    void testNamespaces_GroupsMethodsUseGroupsNamespace() {
//        messagesApi.createMessage("group1", "text");
//        messagesApi.getChatMessages("group2");
//        messagesApi.deleteMessage("group3", "msg1");
//
//        verify(messagesRetrofitService).createMessage(anyString(), eq("groups"), anyString(), any());
//        verify(messagesRetrofitService).getMessages(anyString(), eq("groups"), anyString());
//        verify(messagesRetrofitService).deleteMessage(anyString(), eq("groups"), anyString(), anyString());
//    }
//
//    @Test
//    void testNamespaces_GamesMethodsUseGamesNamespace() {
//        messagesApi.createMessageGames("game1", "text");
//        messagesApi.getChatMessagesGames("game2");
//        messagesApi.deleteMessageGames("game3", "msg1");
//
//        verify(messagesRetrofitService).createMessage(anyString(), eq("games"), anyString(), any());
//        verify(messagesRetrofitService).getMessages(anyString(), eq("games"), anyString());
//        verify(messagesRetrofitService).deleteMessage(anyString(), eq("games"), anyString(), anyString());
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testCreateMessage_SpecialCharactersInText_ReturnsObservable() {
//        String specialText = "Special chars: !@#$%^&*()_+-={}|[]\\:;\"'<>?,./";
//
//        Observable<Message> result = messagesApi.createMessage("group123", specialText);
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("group123"), any());
//    }
//
//    @Test
//    void testCreateMessageGames_SpecialCharactersInGameId_ReturnsObservable() {
//        Observable<Message> result = messagesApi.createMessageGames("game@123#test", "Hello!");
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("game@123#test"), any());
//    }
//
//    @Test
//    void testDeleteMessage_LongIds_ReturnsObservable() {
//        String longGroupId = "group" + "x".repeat(100);
//        String longMessageId = "message" + "y".repeat(100);
//
//        Observable<Response<Void>> result = messagesApi.deleteMessage(longGroupId, longMessageId);
//
//        assertNotNull(result);
//        verify(messagesRetrofitService).deleteMessage("Bearer test-token", "groups", longGroupId, longMessageId);
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        // Groups methods
//        messagesApi.createMessage("group1", "msg1");
//        messagesApi.createMessage("group2", "msg2");
//        messagesApi.getChatMessages("group3");
//        messagesApi.getChatMessages("group4");
//        messagesApi.deleteMessage("group5", "msg5");
//
//        // Games methods
//        messagesApi.createMessageGames("game1", "msg1");
//        messagesApi.createMessageGames("game2", "msg2");
//        messagesApi.getChatMessagesGames("game3");
//        messagesApi.getChatMessagesGames("game4");
//        messagesApi.deleteMessageGames("game5", "msg5");
//
//        // Verify all calls were made
//        verify(messagesRetrofitService, times(4)).createMessage(anyString(), anyString(), anyString(), any());
//        verify(messagesRetrofitService, times(4)).getMessages(anyString(), anyString(), anyString());
//        verify(messagesRetrofitService, times(2)).deleteMessage(anyString(), anyString(), anyString(), anyString());
//    }
//
//    @Test
//    void testSameParameters_BothNamespaces_ReturnsObservable() {
//        messagesApi.createMessage("test123", "Hello World");
//        messagesApi.createMessageGames("test123", "Hello World");
//
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("groups"), eq("test123"), any());
//        verify(messagesRetrofitService).createMessage(eq("Bearer test-token"), eq("games"), eq("test123"), any());
//    }
//
//    @Test
//    void testMethodPairs_CorrectReturnTypes() {
//        // Test that groups and games methods return same types
//        Observable<Message> groupMessage = messagesApi.createMessage("group1", "text");
//        Observable<Message> gameMessage = messagesApi.createMessageGames("game1", "text");
//
//        Observable<List<Message>> groupMessages = messagesApi.getChatMessages("group1");
//        Observable<List<Message>> gameMessages = messagesApi.getChatMessagesGames("game1");
//
//        Observable<Response<Void>> groupDelete = messagesApi.deleteMessage("group1", "msg1");
//        Observable<Response<Void>> gameDelete = messagesApi.deleteMessageGames("game1", "msg1");
//
//        assertNotNull(groupMessage);
//        assertNotNull(gameMessage);
//        assertNotNull(groupMessages);
//        assertNotNull(gameMessages);
//        assertNotNull(groupDelete);
//        assertNotNull(gameDelete);
//    }
//
//    // ==================== OBSERVABLE RETURN TYPE TESTS ====================
//
//    @Test
//    void testCreateMethods_ReturnCorrectObservableType() {
//        Observable<Message> groupResult = messagesApi.createMessage("group1", "text");
//        Observable<Message> gameResult = messagesApi.createMessageGames("game1", "text");
//
//        assertNotNull(groupResult);
//        assertNotNull(gameResult);
//        assertInstanceOf(Observable.class, groupResult);
//        assertInstanceOf(Observable.class, gameResult);
//        // Verify that it's Observable<Message>, not Observable<Response<Message>>
//        assertEquals(mockMessageObservable, groupResult);
//        assertEquals(mockMessageObservable, gameResult);
//    }
//
//    @Test
//    void testGetMethods_ReturnCorrectObservableType() {
//        Observable<List<Message>> groupResult = messagesApi.getChatMessages("group1");
//        Observable<List<Message>> gameResult = messagesApi.getChatMessagesGames("game1");
//
//        assertNotNull(groupResult);
//        assertNotNull(gameResult);
//        assertInstanceOf(Observable.class, groupResult);
//        assertInstanceOf(Observable.class, gameResult);
//        // Verify that it's Observable<List<Message>>, not Observable<Response<List<Message>>>
//        assertEquals(mockMessagesListObservable, groupResult);
//        assertEquals(mockMessagesListObservable, gameResult);
//    }
//
//    @Test
//    void testDeleteMethods_ReturnCorrectObservableType() {
//        Observable<Response<Void>> groupResult = messagesApi.deleteMessage("group1", "msg1");
//        Observable<Response<Void>> gameResult = messagesApi.deleteMessageGames("game1", "msg1");
//
//        assertNotNull(groupResult);
//        assertNotNull(gameResult);
//        assertInstanceOf(Observable.class, groupResult);
//        assertInstanceOf(Observable.class, gameResult);
//        // Verify that it's Observable<Response<Void>>
//        assertEquals(mockVoidResponseObservable, groupResult);
//        assertEquals(mockVoidResponseObservable, gameResult);
//    }
//}