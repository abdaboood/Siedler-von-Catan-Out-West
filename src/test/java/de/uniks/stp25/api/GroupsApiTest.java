//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.Group;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//import retrofit2.Retrofit;
//
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@SuppressWarnings("ALL")
//@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
//public class GroupsApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private GroupsApi.GroupsRetrofitService groupsRetrofitService;
//
//    @Mock
//    private Observable<Group> mockGroupObservable;
//
//    @Mock
//    private Observable<List<Group>> mockGroupsListObservable;
//
//    private GroupsApi groupsApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(GroupsApi.GroupsRetrofitService.class))
//                .thenReturn(groupsRetrofitService);
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("test-token");
//        lenient().when(tokenStorage.getUserId()).thenReturn("current-user-id");
//
//        // Setup default mock responses
//        lenient().when(groupsRetrofitService.createGroup(anyString(), any()))
//                .thenReturn(mockGroupObservable);
//        lenient().when(groupsRetrofitService.getAllGroups(anyString(), anyString()))
//                .thenReturn(mockGroupsListObservable);
//
//        groupsApi = new GroupsApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(groupsApi);
//        verify(retrofit).create(GroupsApi.GroupsRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new GroupsApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new GroupsApi(retrofit, null));
//    }
//
//    // ==================== CREATE GROUP TESTS ====================
//
//    @Test
//    void testCreateGroup_Success() {
//        List<String> members = Arrays.asList("user1", "user2", "user3");
//
//        Observable<Group> result = groupsApi.createGroup("TestGroup", members);
//
//        assertNotNull(result);
//        assertEquals(mockGroupObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithValidParameters_ReturnsObservable() {
//        List<String> members = Arrays.asList("user1", "user2");
//
//        Observable<Group> result = groupsApi.createGroup("My Group", members);
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithEmptyName_ReturnsObservable() {
//        List<String> members = Arrays.asList("user1");
//
//        Observable<Group> result = groupsApi.createGroup("", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithNullName_ReturnsObservable() {
//        List<String> members = Arrays.asList("user1", "user2");
//
//        Observable<Group> result = groupsApi.createGroup(null, members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithEmptyMembersList_ReturnsObservable() {
//        List<String> members = Arrays.asList();
//
//        Observable<Group> result = groupsApi.createGroup("Empty Group", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithNullMembersList_ReturnsObservable() {
//        Observable<Group> result = groupsApi.createGroup("Null Members Group", null);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithSingleMember_ReturnsObservable() {
//        List<String> members = Arrays.asList("solo_user");
//
//        Observable<Group> result = groupsApi.createGroup("Solo Group", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_WithLargeMembersList_ReturnsObservable() {
//        List<String> members = Arrays.asList("user1", "user2", "user3", "user4", "user5", "user6", "user7", "user8", "user9", "user10");
//
//        Observable<Group> result = groupsApi.createGroup("Large Group", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    // ==================== GET GROUPS WITH MEMBER TESTS ====================
//
//    @Test
//    void testGetGroupsWithMember_Success() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember("target-user-id");
//
//        assertNotNull(result);
//        assertEquals(mockGroupsListObservable, result);
//        verify(tokenStorage).getAccessToken();
//        verify(tokenStorage).getUserId();
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "current-user-id,target-user-id");
//    }
//
//    @Test
//    void testGetGroupsWithMember_WithValidParameter_ReturnsObservable() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember("user123");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "current-user-id,user123");
//    }
//
//    @Test
//    void testGetGroupsWithMember_WithEmptyUserId_ReturnsObservable() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember("");
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "current-user-id,");
//    }
//
//    @Test
//    void testGetGroupsWithMember_WithNullUserId_ReturnsObservable() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember(null);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "current-user-id,null");
//    }
//
//    @Test
//    void testGetGroupsWithMember_QueryParamFormatIsCorrect() {
//        when(tokenStorage.getUserId()).thenReturn("my-user-id");
//
//        groupsApi.getGroupsWithMember("friend-user-id");
//
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "my-user-id,friend-user-id");
//    }
//
//    @Test
//    void testGetGroupsWithMember_WithSpecialCharacters_ReturnsObservable() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember("user@123#test");
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "current-user-id,user@123#test");
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_WithEmptyToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn("");
//
//        groupsApi.createGroup("TestGroup", Arrays.asList("user1"));
//
//        verify(groupsRetrofitService).createGroup(eq("Bearer "), any());
//    }
//
//    @Test
//    void testTokenHandling_WithNullToken_StillAddsBearer() {
//        when(tokenStorage.getAccessToken()).thenReturn(null);
//
//        groupsApi.getGroupsWithMember("user1");
//
//        verify(groupsRetrofitService).getAllGroups(eq("Bearer null"), anyString());
//    }
//
//    @Test
//    void testTokenHandling_BothMethodsUseToken() {
//        groupsApi.createGroup("TestGroup", Arrays.asList("user1"));
//        groupsApi.getGroupsWithMember("user2");
//
//        verify(tokenStorage, times(2)).getAccessToken();
//    }
//
//    @Test
//    void testTokenHandling_GetGroupsWithMemberAlsoUsesUserId() {
//        groupsApi.getGroupsWithMember("user1");
//        groupsApi.getGroupsWithMember("user2");
//
//        verify(tokenStorage, times(2)).getUserId();
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(GroupsApi.GroupsRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        List<String> members = Arrays.asList("user1", "user2");
//
//        groupsApi.createGroup("TestGroup", members);
//        groupsApi.getGroupsWithMember("user3");
//
//        verify(groupsRetrofitService).createGroup(anyString(), any());
//        verify(groupsRetrofitService).getAllGroups(anyString(), anyString());
//    }
//
//    @Test
//    void testRetrofitServiceCalls_CorrectParameters() {
//        List<String> members = Arrays.asList("member1", "member2");
//
//        groupsApi.createGroup("My Test Group", members);
//        groupsApi.getGroupsWithMember("friend123");
//
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//        verify(groupsRetrofitService).getAllGroups(eq("Bearer test-token"), eq("current-user-id,friend123"));
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testCreateGroup_LongStrings_ReturnsObservable() {
//        String longName = "a".repeat(100);
//        List<String> members = Arrays.asList("user1", "user2");
//
//        Observable<Group> result = groupsApi.createGroup(longName, members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testCreateGroup_MembersWithSpecialCharacters_ReturnsObservable() {
//        List<String> members = Arrays.asList("user@domain.com", "user#123", "user with spaces");
//
//        Observable<Group> result = groupsApi.createGroup("Special Group", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testGetGroupsWithMember_LongUserId_ReturnsObservable() {
//        String longUserId = "user" + "x".repeat(100);
//
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember(longUserId);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).getAllGroups(eq("Bearer test-token"), contains(longUserId));
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testMultipleCalls_AllMethodsWork() {
//        // Create multiple groups
//        groupsApi.createGroup("Group1", Arrays.asList("user1", "user2"));
//        groupsApi.createGroup("Group2", Arrays.asList("user3", "user4"));
//
//        // Get groups for multiple users
//        groupsApi.getGroupsWithMember("user1");
//        groupsApi.getGroupsWithMember("user2");
//        groupsApi.getGroupsWithMember("user3");
//
//        // Verify all calls were made
//        verify(groupsRetrofitService, times(2)).createGroup(anyString(), any());
//        verify(groupsRetrofitService, times(3)).getAllGroups(anyString(), anyString());
//    }
//
//    @Test
//    void testCreateGroup_DuplicateMembersInList_ReturnsObservable() {
//        List<String> members = Arrays.asList("user1", "user2", "user1", "user3", "user2");
//
//        Observable<Group> result = groupsApi.createGroup("Duplicate Group", members);
//
//        assertNotNull(result);
//        verify(groupsRetrofitService).createGroup(eq("Bearer test-token"), any());
//    }
//
//    @Test
//    void testGetGroupsWithMember_SameUserMultipleTimes_ReturnsObservable() {
//        groupsApi.getGroupsWithMember("user1");
//        groupsApi.getGroupsWithMember("user1");
//        groupsApi.getGroupsWithMember("user1");
//
//        verify(groupsRetrofitService, times(3)).getAllGroups(eq("Bearer test-token"), eq("current-user-id,user1"));
//    }
//
//    @Test
//    void testCreateGroup_WithDifferentTokenStorageStates() {
//        // Test with different access tokens
//        when(tokenStorage.getAccessToken()).thenReturn("token1");
//        groupsApi.createGroup("Group1", Arrays.asList("user1"));
//
//        when(tokenStorage.getAccessToken()).thenReturn("token2");
//        groupsApi.createGroup("Group2", Arrays.asList("user2"));
//
//        verify(groupsRetrofitService).createGroup(eq("Bearer token1"), any());
//        verify(groupsRetrofitService).createGroup(eq("Bearer token2"), any());
//    }
//
//    @Test
//    void testGetGroupsWithMember_WithDifferentUserIds() {
//        // Test with different current user IDs
//        when(tokenStorage.getUserId()).thenReturn("user1");
//        groupsApi.getGroupsWithMember("friend1");
//
//        when(tokenStorage.getUserId()).thenReturn("user2");
//        groupsApi.getGroupsWithMember("friend2");
//
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "user1,friend1");
//        verify(groupsRetrofitService).getAllGroups("Bearer test-token", "user2,friend2");
//    }
//
//    // ==================== OBSERVABLE RETURN TYPE TESTS ====================
//
//    @Test
//    void testCreateGroup_ReturnsCorrectObservableType() {
//        List<String> members = Arrays.asList("user1");
//
//        Observable<Group> result = groupsApi.createGroup("Test", members);
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        // Verify that it's Observable<Group>, not Observable<Response<Group>>
//        assertEquals(mockGroupObservable, result);
//    }
//
//    @Test
//    void testGetGroupsWithMember_ReturnsCorrectObservableType() {
//        Observable<List<Group>> result = groupsApi.getGroupsWithMember("user1");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//        // Verify that it's Observable<List<Group>>, not Observable<Response<List<Group>>>
//        assertEquals(mockGroupsListObservable, result);
//    }
//}