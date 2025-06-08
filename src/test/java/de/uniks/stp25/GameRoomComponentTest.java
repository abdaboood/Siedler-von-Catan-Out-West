//package de.uniks.stp25;
//
//import de.uniks.stp25.api.PioneersApiService;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.component.GameRoomComponent;
//import de.uniks.stp25.component.LeaveLobbyNotifComponent;
//import de.uniks.stp25.component.LobbySettingsComponent;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.Event;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.subjects.BehaviorSubject;
//import io.reactivex.rxjava3.subjects.Subject;
//import javafx.application.Platform;
//import javafx.scene.control.Button;
//import javafx.scene.control.Label;
//import javafx.scene.control.ListView;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicReference;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.anyBoolean;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class GameRoomComponentTest {
//    @Mock
//    PioneersApiService pioneersApiService;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//    @Spy
//    Subscriber subscriber;
//
//    final Subject<Event<Member>> memberSubject = BehaviorSubject.create();
//
//    GameRoomComponent gameRoomComponent = new GameRoomComponent();
//    LeaveLobbyNotifComponent leaveLobbyNotifCom = new LeaveLobbyNotifComponent();
//    LobbySettingsComponent lobbySettingsComponent = new LobbySettingsComponent();
//    GameDto gameDto = new GameDto(null, null, "gameId", "game", "user1", 2);
//    Member secondMember = new Member(null, null, "gamId", "user2", true);
//    Member firstMember = new Member(null, null, "gamId", "user1", true);
//    Member thirdMember = new Member(null, null, "gamId", "user3", true);
//    Member updatedMember = new Member(null, null, "gamId", "user1", false);
//    List<Member> members = List.of(firstMember, secondMember, thirdMember);
//
//    Response<List<Member>> mockResponse = Response.success(members);
//    Response<Member> mockResponse2 = Response.success(firstMember);
//    Response<Member> mockResponse3 = Response.success(updatedMember);
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @BeforeEach
//    void setup() {
//        lenient().when(tokenStorage.getAccessToken()).thenReturn("token");
//        lenient().when(tokenStorage.getUserId()).thenReturn("user1");
//        lenient().when(pioneersApiService.getMembers(gameDto._id())).thenReturn(Observable.just(mockResponse));
//        lenient().doReturn(memberSubject).when(eventListener).listen("games." + gameDto._id() + ".members.*.*", Member.class);
//        lenient().when(pioneersApiService.getMember(anyString(), anyString())).thenReturn(Observable.just(mockResponse2));
//        lenient().when(pioneersApiService.patchMember(anyString(), anyString(), anyBoolean())).thenReturn(Observable.just(mockResponse3));
//
//        //insert mocks
//        gameRoomComponent.pioneersApiService = this.pioneersApiService;
//        gameRoomComponent.tokenStorage = this.tokenStorage;
//        gameRoomComponent.eventListener = this.eventListener;
//        gameRoomComponent.subscriber = this.subscriber;
//        gameRoomComponent.gameDto = this.gameDto;
//
//        gameRoomComponent.leaveLobbyNotifCom = this.leaveLobbyNotifCom;
//        gameRoomComponent.lobbySettingsCom = this.lobbySettingsComponent;
//
//        //initialise fxml components
//        gameRoomComponent.gamersList = new ListView<>();
//        gameRoomComponent.playersNrOnStart = new Label();
//        gameRoomComponent.rootPane = new StackPane();
//        gameRoomComponent.lobbyBox = new VBox();
//        gameRoomComponent.readyButton = new Button("Not Ready");
//        gameRoomComponent.container = new StackPane();
//
//        gameRoomComponent.container.getChildren().add(gameRoomComponent);
//    }
//
//    @Test
//    void testMemberListInitialization() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        gameRoomComponent.render();
//        gameRoomComponent.setItem(gameDto);
//
//
//        Platform.runLater(() -> {
//            try {
//                //ObservableList
//                assertEquals(3, gameRoomComponent.members.size());
//                assertTrue(gameRoomComponent.members.contains(secondMember));
//                assertTrue(gameRoomComponent.members.contains(firstMember));
//                assertTrue(gameRoomComponent.members.contains(thirdMember));
//                //ListView
//                assertEquals(3, gameRoomComponent.gamersList.getItems().size());
//                assertTrue(gameRoomComponent.members.contains(secondMember));
//                assertTrue(gameRoomComponent.members.contains(firstMember));
//                assertTrue(gameRoomComponent.members.contains(thirdMember));
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void createNewMemberTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        gameRoomComponent.setItem(gameDto);
//        gameRoomComponent.render();
//
//        Member newMember = new Member(null, null, "gamId", "user4", true);
//        Event<Member> memberEvent = new Event<>("games.gameId.members.*.created", newMember);
//        memberSubject.onNext(memberEvent);
//
//        try{
//            Thread.sleep(100);
//        }catch (InterruptedException e){
//            e.printStackTrace();
//        }
//
//        Platform.runLater(() -> {
//            try {
//                //ObservableList
//                assertTrue(gameRoomComponent.members.contains(newMember));
//                //ListView
//                assertTrue(gameRoomComponent.gamersList.getItems().contains(newMember));
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void updateMemberTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        gameRoomComponent.render();
//        gameRoomComponent.setItem(gameDto);
//
//        thirdMember = new Member(null, null, "gamId", "user3", false);
//        Event<Member> memberEvent = new Event<>("games." + gameDto._id() + ".members.*.updated", thirdMember);
//        memberSubject.onNext(memberEvent);
//
//        try{
//            Thread.sleep(100);
//        }catch (InterruptedException e){
//            e.printStackTrace();
//        }
//
//        Platform.runLater(() -> {
//            try {
//                //ObservableList
//                assertTrue(gameRoomComponent.members.contains(thirdMember));
//                Member member = gameRoomComponent.members.stream().filter(m -> "user3".equals(m.userId())).findFirst().get();
//                //ready-status should be on false since it was changed
//                assertFalse(member.ready());
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void deleteMemberTest() {
//        CountDownLatch latch = new CountDownLatch(1);
//        AtomicReference<Throwable> error = new AtomicReference<>();
//
//        gameRoomComponent.render();
//        gameRoomComponent.setItem(gameDto);
//
//        Event<Member> memberEvent = new Event<>("games." + gameDto._id() + ".members.*.deleted", secondMember);
//        memberSubject.onNext(memberEvent);
//
//        try{
//            Thread.sleep(100);
//        }catch (InterruptedException e){
//            e.printStackTrace();
//        }
//
//        Platform.runLater(() -> {
//            try {
//                //ObservableList
//                assertFalse(gameRoomComponent.members.contains(secondMember));
//                //ListView
//                assertFalse(gameRoomComponent.gamersList.getItems().contains(secondMember));
//            } catch (Throwable t) {
//                error.set(t);
//            } finally {
//                latch.countDown();
//            }
//        });
//
//        try {
//            assertTrue(latch.await(1, TimeUnit.SECONDS), "UI update not completed in time");
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//
//        if (error.get() != null) {
//            fail(error.get());
//        }
//
//    }
//
//    @Test
//    void leaveLobbyTest() {
//        gameRoomComponent.setItem(gameDto);
//
//        //check scene change to LeaveLobbyNotifComponent
//        assertFalse(gameRoomComponent.rootPane.getChildren().contains(leaveLobbyNotifCom));
//        gameRoomComponent.leaveLobby();
//        assertTrue(gameRoomComponent.rootPane.getChildren().contains(leaveLobbyNotifCom));
//    }
//
//    @Test
//    void lobbySettingsTest() {
//        gameRoomComponent.setItem(gameDto);
//
//        //check scene change to LeaveLobbyNotifComponent
//        assertFalse(gameRoomComponent.rootPane.getChildren().contains(lobbySettingsComponent));
//        gameRoomComponent.headToSettings();
//        assertTrue(gameRoomComponent.rootPane.getChildren().contains(lobbySettingsComponent));
//    }
//
//    @Test
//    void readyTest() {
//        //first Player is ready so the readyButton methode should change it to not ready
//        assertTrue(firstMember.ready());
//        gameRoomComponent.setItem(gameDto);
//        gameRoomComponent.ReadyButton();
//
//        verify(pioneersApiService, times(1)).getMember(gameDto._id(), tokenStorage.getUserId());
//        verify(pioneersApiService, times(1)).patchMember(tokenStorage.getUserId(), gameDto._id(), false);
//    }
//
//}
