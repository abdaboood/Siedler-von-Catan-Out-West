package de.uniks.stp25.destroyTest;

import de.uniks.stp25.App;
import de.uniks.stp25.api.*;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.component.ChatComponent;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.component.MainScreenSettingsComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.MediaProvider;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import javafx.application.Platform;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import retrofit2.Response;

import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

class MainScreenController_destroyTest {

    private MainScreenController mainScreenController;
    private Subscriber subscriberMock;
    private StackPane container;
    private VBox chatBox;
    private StackPane rootPane;
    private VBox mainBox;

    @BeforeAll
    public static void initJfxToolkit() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    void setUp() {
        mainScreenController = new MainScreenController();

        // Mock Services
        mainScreenController.app = mock(App.class);
        mainScreenController.tokenStorage = mock(TokenStorage.class);
        mainScreenController.eventListener = mock(EventListener.class);
        mainScreenController.subscriber = mock(Subscriber.class);
        mainScreenController.gamesApi = mock(GamesApi.class);
        mainScreenController.usersApi = mock(UsersApi.class);
        mainScreenController.messagesApi = mock(MessagesApi.class);
        mainScreenController.groupsApi = mock(GroupsApi.class);
        mainScreenController.gameMembersApi = mock(GameMembersApi.class);
        //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
        boolean dummyBoolean = false;

        Response<LoginResultDto> patchUserSuccessResponse = Response.success(200, null);
        when(mainScreenController.usersApi.patchUser(anyString(), any(), anyString(), any(), anyString())).thenReturn(Observable.just(patchUserSuccessResponse));

        Response<List<User>> getUsersSuccessResponse = Response.success(200, List.of());
        when(mainScreenController.usersApi.getUsers(anyString())).thenReturn(Observable.just(getUsersSuccessResponse));

        Response<List<GameDto>> getAllGamesSuccessResponse = Response.success(200, List.of());
        when(mainScreenController.gamesApi.getAllGames(anyString())).thenReturn(Observable.just(getAllGamesSuccessResponse));

        Response<GameDto> createGameSuccessResponse = Response.success(201, new GameDto(null, null, "dummyGameId", "dummyGameName", "dummyOwnerId", 0, false,dummySettings));
        when(mainScreenController.gamesApi.createGame(anyString(), anyString(), any(), anyBoolean())).thenReturn(Observable.just(createGameSuccessResponse));

        Response<Member> joinGameSuccessResponse = Response.success(200, new Member(null, null, "dummyGameId", "dummyUserId", true, "#ff0000",dummyBoolean));
        when(mainScreenController.gameMembersApi.joinGame(anyString(), anyString(), anyString())).thenReturn(Observable.just(joinGameSuccessResponse));

        Response<Member> deleteMemberSuccessResponse = Response.success(200, null);
        when(mainScreenController.gameMembersApi.deleteMember(anyString(), anyString())).thenReturn(Observable.just(deleteMemberSuccessResponse));

        Response<Member> getMemberSuccessResponse = Response.success(200, new Member(null, null, "dummyGameId", "dummyUserId", true, "#ff0000",dummyBoolean));
        when(mainScreenController.gameMembersApi.getMember(anyString(), anyString(), anyString())).thenReturn(Observable.just(getMemberSuccessResponse));

        when(mainScreenController.messagesApi.createMessage(anyString(), anyString())).thenReturn(Observable.just(new Message(null, null, "dummyMsgId", "dummySenderId", "Hello")));

        when(mainScreenController.groupsApi.getGroupsWithMember(anyString())).thenReturn(Observable.just(List.of()));

        when(mainScreenController.messagesApi.getChatMessages(anyString())).thenReturn(Observable.just(List.of()));

        // Mock SubComponents
        mainScreenController.gameListComponent = new GameListComponent();
        mainScreenController.chatComponent = new ChatComponent();
        mainScreenController.mainScreenSettingsCom = new MainScreenSettingsComponent();
        mainScreenController.musicContainer = new HBox();
        mainScreenController.vid = new MediaView();


        mainScreenController.musicSettingComponent = new MusicSettingComponent(new MusicService(mock(MediaProvider.class)));

        // UI Setup
        mainScreenController.container = container = new StackPane();
        mainScreenController.chatBox = chatBox = new VBox();
        mainScreenController.rootPane = rootPane = new StackPane();
        mainScreenController.mainBox = new VBox();

        mainScreenController.onlineUsersList = new VBox();
        // Add subcomponents to simulate rendering
        container.getChildren().add(mainScreenController.gameListComponent);
        chatBox.getChildren().add(mainScreenController.chatComponent);
        rootPane.getChildren().add(mainScreenController.mainScreenSettingsCom);

        // Simulate background thread running
        mainScreenController.loaderThread = new Thread(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ignored) {
            }
        });
        mainScreenController.loaderThread.start();
        mainScreenController.stopLoader.set(false);

        // Simulate a Disposable
        mainScreenController.userListSubscription = mock(Disposable.class);
        when(mainScreenController.userListSubscription.isDisposed()).thenReturn(false);
    }


    @Test
    void testDestroy() throws InterruptedException {
        // WHEN
        mainScreenController.destroy();

        // THEN
        verify(mainScreenController.subscriber).dispose();
        verify(mainScreenController.userListSubscription).dispose();

        // UI cleanup
        assertFalse(container.getChildren().contains(mainScreenController.gameListComponent));
        assertFalse(chatBox.getChildren().contains(mainScreenController.chatComponent));
        assertFalse(rootPane.getChildren().contains(mainScreenController.mainScreenSettingsCom));

        assertNull(mainScreenController.onlineUsersList);

        // Effects reset
        assertFalse(mainScreenController.mainBox.isDisable());
        assertNull(mainScreenController.mainBox.getEffect());

        // Thread stopped
        mainScreenController.loaderThread.join(1000); // max 1s warten
        assertFalse(mainScreenController.loaderThread.isAlive());
    }
}
