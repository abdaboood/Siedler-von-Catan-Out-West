//package de.uniks.stp25.component;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.GameMembersApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.subjects.PublishSubject;
//import javafx.application.Platform;
//import javafx.collections.ObservableList;
//import okhttp3.ResponseBody;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.mockito.junit.jupiter.MockitoSettings;
//import org.mockito.quality.Strictness;
//import retrofit2.Response;
//
//import javax.inject.Provider;
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//@MockitoSettings(strictness = Strictness.LENIENT)
//@ExtendWith(MockitoExtension.class)
//public class GroupMemberListTest {
//
//    @Mock
//    App app;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    GameMembersApi gameMembersApi;
//    @Mock
//    EventListener eventListener;
//    @Mock
//    Provider<GroupMemberComponent> groupMemberComponentProvider;
//    @Mock
//    org.fulib.fx.controller.Subscriber subscriber;
//    @Mock
//    ResponseBody responseBody;
//    @Spy
//    @InjectMocks
//    GroupMemberList groupMemberList;
//
//    private PublishSubject<de.uniks.stp25.ws.Event<Member>> webSocketSubject;
//
//    @BeforeAll
//    static void initJavaFX() {
//        try {
//            Platform.startup(() -> {});
//        } catch (IllegalStateException e) {
//            // Platform already initialized
//        }
//    }
//
//    @BeforeEach
//    void setUp() {
//        groupMemberList.gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        groupMemberList.subscriber = subscriber;
//        webSocketSubject = PublishSubject.create();
//    }
//
//    private void waitForPlatform() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(latch::countDown);
//        latch.await(2, TimeUnit.SECONDS);
//    }
//
//    @Test
//    @DisplayName("Test setItem method")
//    void testSetItem() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        Member member1 = new Member("", "", "1", "user1", true, "red", false);
//        Member member2 = new Member("", "", "1", "user2", false, "blue", false);
//        List<Member> members = List.of(member1, member2);
//
//        // Mock the API response and event listener
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(members)));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Act
//        groupMemberList.setItem(gameDto);
//
//        // Wait for the asynchronous operations to complete
//        waitForPlatform();
//        Thread.sleep(200); // Additional delay for Observable completion
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertNotNull(memberList);
//        assertEquals(2, memberList.size());
//        assertEquals("user1", memberList.get(0).userId());
//        assertEquals("user2", memberList.get(1).userId());
//
//        // Verify the API was called
//        verify(gameMembersApi).getMembers("1");
//        verify(eventListener).listen("games.1.members.*.*", Member.class);
//    }
//
//    @Test
//    @DisplayName("Test WebSocket event - created")
//    void testWebSocketEvent_Created() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of())));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Set up the component first
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - send WebSocket event
//        Member newMember = new Member("", "", "1", "user3", false, "green", false);
//        de.uniks.stp25.ws.Event<Member> event = new de.uniks.stp25.ws.Event<>("games.1.members.1.created", newMember);
//        webSocketSubject.onNext(event);
//
//        // Wait for Platform.runLater to execute
//        waitForPlatform();
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertEquals(1, memberList.size());
//        assertEquals("user3", memberList.get(0).userId());
//    }
//
//    @Test
//    @DisplayName("Test WebSocket event - updated")
//    void testWebSocketEvent_Updated() throws InterruptedException {
//        // Arrange
//        Member memberToUpdate = new Member("", "", "1", "user1", true, "red", false);
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of(memberToUpdate))));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Set up the component first
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - send WebSocket event
//        Member updatedMember = new Member("", "", "1", "user1", false, "yellow", false);
//        de.uniks.stp25.ws.Event<Member> event = new de.uniks.stp25.ws.Event<>("games.1.members.1.updated", updatedMember);
//        webSocketSubject.onNext(event);
//
//        // Wait for Platform.runLater to execute
//        waitForPlatform();
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertEquals(1, memberList.size());
//        assertEquals("user1", memberList.get(0).userId());
//        assertEquals("yellow", memberList.get(0).color());
//    }
//
//    @Test
//    @DisplayName("Test WebSocket event - deleted")
//    void testWebSocketEvent_Deleted() throws InterruptedException {
//        // Arrange
//        Member memberToDelete = new Member("", "", "1", "user1", true, "red", false);
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of(memberToDelete))));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Set up the component first
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - send WebSocket event
//        de.uniks.stp25.ws.Event<Member> event = new de.uniks.stp25.ws.Event<>("games.1.members.1.deleted", memberToDelete);
//        webSocketSubject.onNext(event);
//
//        // Wait for Platform.runLater to execute
//        waitForPlatform();
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertTrue(memberList.isEmpty());
//    }
//
//    @Test
//    @DisplayName("Test WebSocket event - deleted (self)")
//    void testWebSocketEvent_Deleted_Self() throws InterruptedException {
//        // Arrange
//        Member self = new Member("", "", "1", "self", true, "red", false);
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of(self))));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//        when(tokenStorage.getUserId()).thenReturn("self");
//
//        // Set up the component first
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - send WebSocket event
//        de.uniks.stp25.ws.Event<Member> event = new de.uniks.stp25.ws.Event<>("games.1.members.1.deleted", self);
//        webSocketSubject.onNext(event);
//
//        // Wait for Platform.runLater to execute
//        waitForPlatform();
//
//        // Assert
//        verify(app).show("/mainScreen");
//    }
//
//    @Test
//    @DisplayName("Test destroy method")
//    void testDestroy() {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of())));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        groupMemberList.setItem(gameDto);
//
//        // Act
//        groupMemberList.destroy();
//
//        // Assert
//        assertFalse(webSocketSubject.hasObservers());
//    }
//
//
//
//    @Test
//    @DisplayName("Test duplicate member prevention")
//    void testDuplicateMemberPrevention() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of())));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - add same member twice
//        Member member = new Member("", "", "1", "user1", false, "red", false);
//        de.uniks.stp25.ws.Event<Member> event1 = new de.uniks.stp25.ws.Event<>("games.1.members.1.created", member);
//        de.uniks.stp25.ws.Event<Member> event2 = new de.uniks.stp25.ws.Event<>("games.1.members.2.created", member);
//
//        webSocketSubject.onNext(event1);
//        waitForPlatform();
//        webSocketSubject.onNext(event2);
//        waitForPlatform();
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertEquals(1, memberList.size()); // Should only have one member
//    }
//
//    @Test
//    @DisplayName("Test setItem with null response body")
//    void testSetItemWithNullResponseBody() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(null)));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Act
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertTrue(memberList.isEmpty());
//    }
//
//    @Test
//    @DisplayName("Test multiple setItem calls")
//    void testMultipleSetItemCalls() throws InterruptedException {
//        // Arrange
//        GameDto gameDto1 = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        GameDto gameDto2 = new GameDto("", "", "2", "test2", "2", 2, false, new GameSettingsDto(0, 0));
//
//        Member member1 = new Member("", "", "1", "user1", true, "red", false);
//        Member member2 = new Member("", "", "2", "user2", false, "blue", false);
//
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of(member1))));
//        when(gameMembersApi.getMembers("2")).thenReturn(Observable.just(Response.success(List.of(member2))));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//        when(eventListener.listen("games.2.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Act
//        groupMemberList.setItem(gameDto1);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        groupMemberList.setItem(gameDto2);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Assert
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertEquals(1, memberList.size());
//        assertEquals("user2", memberList.get(0).userId()); // Should have the second game's member
//    }
//
//    @Test
//    @DisplayName("Test API exception handling")
//    void testApiExceptionHandling() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.error(new RuntimeException("API Error")));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        // Act
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Assert - should not crash, list should remain empty
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertTrue(memberList.isEmpty());
//    }
//
//    @Test
//    @DisplayName("Test WebSocket event with unknown suffix")
//    void testWebSocketEventUnknownSuffix() throws InterruptedException {
//        // Arrange
//        GameDto gameDto = new GameDto("", "", "1", "test", "1", 1, false, new GameSettingsDto(0, 0));
//        when(gameMembersApi.getMembers("1")).thenReturn(Observable.just(Response.success(List.of())));
//        when(eventListener.listen("games.1.members.*.*", Member.class)).thenReturn(webSocketSubject);
//
//        groupMemberList.setItem(gameDto);
//        waitForPlatform();
//        Thread.sleep(100);
//
//        // Act - send WebSocket event with unknown suffix
//        Member member = new Member("", "", "1", "user1", false, "red", false);
//        de.uniks.stp25.ws.Event<Member> event = new de.uniks.stp25.ws.Event<>("games.1.members.1.unknown", member);
//        webSocketSubject.onNext(event);
//
//        waitForPlatform();
//
//        // Assert - should not crash, list should remain empty
//        ObservableList<Member> memberList = groupMemberList.members;
//        assertTrue(memberList.isEmpty());
//    }
//}