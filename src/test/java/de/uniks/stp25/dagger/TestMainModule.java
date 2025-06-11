package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.api.*;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.*;
import org.fulib.fx.FulibFxApp;
import org.mockito.MockedConstruction;
import retrofit2.HttpException;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

import javax.inject.Singleton;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;

import static java.util.Collections.emptyList;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doNothing;


@Module
public class TestMainModule {

    private final App app;

    public TestMainModule(App app) {
        this.app = app;
    }

    @Provides
    @Singleton
    public MockedConstruction.Context provideContext() {
        return (MockedConstruction.Context) app;
    }

    @Provides
    @Singleton
    public OkHttpClient provideOkHttpClient() {
        // Echter Client für Retrofit, damit Call.Factory nicht null ist
        return new OkHttpClient.Builder().build();
    }

    @Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {
        return new ObjectMapper();
    }

    @Provides
    @Singleton
    public Retrofit provideRetrofit(OkHttpClient client, ObjectMapper mapper) {
        return new Retrofit.Builder()
                .baseUrl("http://localhost/") // Dummy URL für Tests
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
    }

    @Provides
    @Singleton
    static MediaProvider provideMockMediaProvider() {
        MediaProvider mediaProvider = mock(MediaProvider.class);
        // Alle Medien-Rückgaben mocken
        when(mediaProvider.provide(anyString())).thenReturn(null);
        when(mediaProvider.getWelcomeMediaPlayer()).thenReturn(null);
        return mediaProvider;
    }

    @Provides
    @Singleton
    static MusicService musicService(MediaProvider mediaProvider) {
        MusicService mock = mock(MusicService.class);

        // Korrektes Mocking für Void-Methoden
        doNothing().when(mock).playMusic();
        doNothing().when(mock).pauseMusic();
        doNothing().when(mock).nextTrack();
        doNothing().when(mock).lastTrack();

        // Mocking für Methoden mit Rückgabewert
        when(mock.isMuted()).thenReturn(false);
        when(mock.isPaused()).thenReturn(false);
        when(mock.getVolume()).thenReturn(0.5);

        doNothing().when(mock).setVolume(anyDouble());
        doNothing().when(mock).mute();

        return mock;
    }

    /*@Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {
        return new ObjectMapper();
    }*/
//    @Provides
//    @Singleton
//    ObjectMapper mapper() {
//        return new ObjectMapper()
//                .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
//                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
//                .setSerializationInclusion(JsonInclude.Include.NON_ABSENT);
//    }

//    @Provides
//    @Singleton
//    Retrofit retrofit(OkHttpClient client, ObjectMapper mapper) {
//        return new Retrofit.Builder()
//                .baseUrl(Constants.BASE_API_URL)
//                .client(client)
//                .addConverterFactory(GsonConverterFactory.create())
//                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
//                .build();
//    }

    @Provides
    FulibFxApp fulibFxApp(App app) {
        return app;
    }

//    @Provides
//    @Singleton
//    public MediaProvider provideMediaProvider(DefaultMediaProvider provider) {
//        return provider;
//    }

    @Provides
    @Singleton
    public AuthService authService(TokenStorage tokenStorage, AuthenticationApi authenticationApi, UsersApi usersApi) {
        return new AuthService(tokenStorage, authenticationApi, usersApi);
    }

    @Provides
    @Singleton
    MusicSettingComponent musicSettingComponent(MusicService musicService) {
        return new MusicSettingComponent(musicService);
    }

    public final static String CREATED_AT = "2025-05-08T10:15:30Z";
    public final static String UPDATED_AT = "2025-05-08T10:20:30Z";

    @Provides
    @Singleton
    public AuthenticationApi.AuthRetrofitService provideApiService() {
        AuthenticationApi.AuthRetrofitService mockRetro = mock(AuthenticationApi.AuthRetrofitService.class);
        setupAuthenticationMocks(mockRetro);

        // We need to return the main mock, but all sub-services are set up
        return mockRetro;
    }

    // ==================== HELPER METHODS ====================

    public void setupAuthenticationMocks(AuthenticationApi.AuthRetrofitService mock) {
        // Login
        when(mock.login(any(UserDto.class)))
                .thenAnswer(inv -> {
                    UserDto arg = inv.getArgument(0, UserDto.class);
                    if (arg.name().equals("Basad") && arg.password().equals("@Password12")) {
                        return error("Invalid username or password.", "Unauthorized", 401);
                    }
                    return success(
                            new LoginResultDto(CREATED_AT, UPDATED_AT, "", arg.name(), "", "", null, "", null)
                    );
                });

        // Refresh token
        when(mock.refresh(any(RefreshDto.class)))
                .thenAnswer(inv -> success(
                        new LoginResultDto(CREATED_AT, UPDATED_AT, "", "", "", "", null, "",
                                inv.getArgument(0, RefreshDto.class).refreshToken())
                ));

        // Sign up
        when(mock.signUp(any(UserDto.class)))
                .thenAnswer(inv -> {
                    if (inv.getArgument(0, UserDto.class).name().equals("Peter")) {
                        return error("Username already taken", "Conflict", 409);
                    }
                    return success(
                            new LoginResultDto(CREATED_AT, UPDATED_AT, "1",
                                    inv.getArgument(0, UserDto.class).name(), "online", "", null, "", null)
                    );
                });
    }

    @Provides
    @Singleton
    public UsersApi.UsersRetrofitService setupUsersMocks() {
        UsersApi.UsersRetrofitService mock = mock(UsersApi.UsersRetrofitService.class);
        // Get users
        when(mock.getUsers(any()))
                .thenAnswer(inv -> success(Arrays.asList(
                        new LoginResultDto(CREATED_AT, UPDATED_AT, "2", "PeterPeterson", "online", "", null, "", null)
                )));

        // Get single user
        when(mock.getUser(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new LoginResultDto(CREATED_AT, UPDATED_AT, inv.getArgument(0), "Max", "online", "", null, "", null)
                ));

        // Update user
        when(mock.patchUser(anyString(), String.valueOf(any(UpdateUserDto.class)), any()))
                .thenAnswer(inv -> success(
                        new LoginResultDto(CREATED_AT, UPDATED_AT, inv.getArgument(0),
                                inv.getArgument(1, UpdateUserDto.class).name() != null ?
                                        inv.getArgument(1, UpdateUserDto.class).name() : "",
                                inv.getArgument(1, UpdateUserDto.class).status() != null ?
                                        inv.getArgument(1, UpdateUserDto.class).status() : "",
                                inv.getArgument(1, UpdateUserDto.class).avatar() != null ?
                                        inv.getArgument(1, UpdateUserDto.class).avatar() : "",
                                null, "", null
                        )
                ));
        return mock;
    }

    @Provides
    @Singleton
    public MessagesApi.MessagesRetrofitService setupMessagesMocks() {
        MessagesApi.MessagesRetrofitService mock = mock(MessagesApi.MessagesRetrofitService.class);
        // Get messages
        when(mock.getMessages(anyString(), anyString(), any()))
                .thenAnswer(inv -> success(Arrays.asList(
                        new Message(CREATED_AT, UPDATED_AT, "1", "", "This is a Message"),
                        new Message(CREATED_AT, UPDATED_AT, "2", "", "This is another Message")
                )));

        // Create message
        when(mock.createMessage(anyString(), anyString(), String.valueOf(any(CreateMessageDto.class)), any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, "", "",
                                inv.getArgument(2, CreateMessageDto.class).body())
                ));

        // Get single message
        when(mock.getMessages(anyString(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(2), "", "This is a Message")
                ));

        // Delete message
        when(mock.deleteMessage(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(2), "", "")
                ));
        return mock;
    }

    @Provides
    @Singleton
    public GroupsApi.GroupsRetrofitService setupGroupsMocks() {
        GroupsApi.GroupsRetrofitService mock = mock(GroupsApi.GroupsRetrofitService.class);
        // Get all groups
        when(mock.getAllGroups(any(), anyString()))
                .thenAnswer(inv -> success(
                        Arrays.asList(
                                new Group(CREATED_AT, UPDATED_AT, "134", "A group", emptyList()),
                                new Group(CREATED_AT, UPDATED_AT, "153", "Another group", emptyList())
                        )
                ));

        // Create group
        when(mock.createGroup(any(), any(CreateGroupDto.class)))
                .thenAnswer(inv -> {
                    if (inv.getArgument(1, CreateGroupDto.class).name().isEmpty()) {
                        return error("name must be longer than or equal to 1 characters", "Conflict", 400);
                    }
                    return success(
                            new Group(CREATED_AT, UPDATED_AT, "",
                                    inv.getArgument(1, CreateGroupDto.class).name(),
                                    inv.getArgument(1, CreateGroupDto.class).members())
                    );
                });

        // Get single group
        when(mock.getAllGroups(any(), any()))
                .thenAnswer(inv -> success(
                        new Group(CREATED_AT, UPDATED_AT, inv.getArgument(0), "", emptyList())
                ));
        return mock;
    }

    @Provides
    @Singleton
    public GamesApi.GamesRetrofitService setupGamesMocks() {
        GamesApi.GamesRetrofitService mock = mock(GamesApi.GamesRetrofitService.class);
        // Get all games
        when(mock.getAllGames(any()))
                .thenAnswer(inv -> success(
                        Arrays.asList(
                                new GameDto(CREATED_AT, UPDATED_AT, "134", "FunGame", "", 1),
                                new GameDto(CREATED_AT, UPDATED_AT, "153", "TheBestGame", "", 2),
                                new GameDto(CREATED_AT, UPDATED_AT, "155", "ExtremelyFunGame", "", 2)
                        )
                ));

        // Create game
        when(mock.createGame(any(), any(CreateGameDto.class)))
                .thenAnswer(inv -> {
                    if (inv.getArgument(1, CreateGameDto.class).password().isEmpty()) {
                        return error("password should not be empty", "", 400);
                    }
                    return success(
                            new GameDto(CREATED_AT, UPDATED_AT, "2",
                                    inv.getArgument(1, CreateGameDto.class).name(), "", 1)
                    );
                });

        // Get single game
        when(mock.getGame(any(), anyString()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, inv.getArgument(1), "", "", 1)
                ));

        // Update game
        when(mock.patchGame(anyString(), anyString(), any(UpdateGameDto.class)))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, "",
                                inv.getArgument(2, UpdateGameDto.class).name(), "", 1)
                ));

        // Delete game
        when(mock.deleteGame(any(), anyString()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, inv.getArgument(1), "", "", 1)
                ));
        return mock;
    }

    @Provides
    @Singleton
    public GameMembersApi.GameMembersRetrofitService setupGameMembersMocks() {
        GameMembersApi.GameMembersRetrofitService mock = mock(GameMembersApi.GameMembersRetrofitService.class);
        // Get members
        when(mock.getMembers(any(), anyString()))
                .thenAnswer(inv -> success(
                        Arrays.asList(
                                new Member(CREATED_AT, UPDATED_AT, "134", "134", true, "#ff0000"),
                                new Member(CREATED_AT, UPDATED_AT, "153", "153", false, "#ff0000")
                        )
                ));

        // Join game
        when(mock.joinGame(anyString(), anyString(), any(CreateMemberDto.class)))
                .thenAnswer(inv -> {
                    if (!"maracuyaMaary".equals(inv.getArgument(2, CreateMemberDto.class).password())) {
                        return error("Invalid Password", "", 401);
                    }
                    return success(new Member(
                            CREATED_AT, UPDATED_AT,
                            inv.getArgument(0),
                            "",
                            inv.getArgument(2, CreateMemberDto.class).ready(),
                            "#ff0000")
                    );
                });

        // Get single member
        when(mock.getMember(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(0), inv.getArgument(1), true, "#ff0000")
                ));

        // Update member
        when(mock.patchMember(anyString(), anyString(), anyString(), any(UpdateMemberDto.class)))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(0), inv.getArgument(1),
                                inv.getArgument(3, UpdateMemberDto.class).ready(), "#ff0000")
                ));

        // Delete member
        when(mock.deleteMember(any(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(1), inv.getArgument(2), false, "#ff0000")
                ));
        return mock;
    }

    @Provides
    @Singleton
    public FriendsApi.FriendsRetrofitService setupFriendsMocks() {
        FriendsApi.FriendsRetrofitService mock = mock(FriendsApi.FriendsRetrofitService.class);
        // Get friends
        when(mock.getFriends(any(), anyString(), any()))
                .thenAnswer(inv -> success(
                        Arrays.asList(
                                new FriendDto(CREATED_AT, UPDATED_AT, "1", inv.getArgument(0), "153", inv.getArgument(1)),
                                new FriendDto(CREATED_AT, UPDATED_AT, "2", inv.getArgument(0), "134", inv.getArgument(1))
                        )
                ));

        // Add friend
        when(mock.addFriend(any(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "123", inv.getArgument(0), inv.getArgument(1), "requested")
                ));

        // Accept friend
        when(mock.acceptFriend(any(), anyString(), anyString(), any(FriendsStatusUpdateDto.class)))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "1234", inv.getArgument(0), inv.getArgument(1),
                                inv.getArgument(3, FriendsStatusUpdateDto.class).status())
                ));

        // Delete friend
        when(mock.deleteFriend(any(), anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "123", inv.getArgument(0), inv.getArgument(1), "requested")
                ));
        return mock;
    }

    @Singleton
    @Provides
    public ClientEndpoint provideClientEndpoint() {
        ClientEndpoint mockWebSocket = mock(ClientEndpoint.class);
        return mockWebSocket;
    }

    @Provides
    @Singleton
    public de.uniks.stp25.ws.EventListener provideEventListener() {
        return mock(de.uniks.stp25.ws.EventListener.class);
    }
//
//    @Provides
//    @Singleton
//    public OkHttpClient provideOkHttpClient() {
//        OkHttpClient mockClient = mock(OkHttpClient.class);
//        Dispatcher mockDispatcher = mock(Dispatcher.class);
//        ExecutorService mockExecutor = mock(ExecutorService.class);
//        ConnectionPool mockPool = mock(ConnectionPool.class);
//
//        when(mockClient.dispatcher()).thenReturn(mockDispatcher);
//        when(mockDispatcher.executorService()).thenReturn(mockExecutor);
//        when(mockClient.connectionPool()).thenReturn(mockPool);
//
//        return mockClient;
//    }
//


    // ==================== UTILITY METHODS ====================

    private Observable<Response<?>> success(Object body) {
        return Observable.just(Response.success(body));
    }

    private Observable<Response<?>> error(String msg, String err, Integer code) {
        return error(msg, err, code, "");
    }

    private Observable<Response<?>> error(String msg, String err, Integer code, String errorCode) {
        String body = String.format("{\"message\":\"%s\",\"error\":\"%s\",\"statusCode\":%d,\"errorCode\":\"%s\"}",
                msg, err, code, errorCode);
        Response<?> response = Response.error(code,
                ResponseBody.create(MediaType.get("application/json"), body));
        return Observable.error(new HttpException(response));
    }
}