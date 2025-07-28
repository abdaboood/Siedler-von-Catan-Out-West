package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.api.*;
import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.*;
import de.uniks.stp25.storage.UserSettings;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.MediaProvider;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import javafx.scene.image.Image;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import org.fulib.fx.FulibFxApp;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

import javax.inject.Singleton;
import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doNothing;


@Module
public class TestMainModule {
    private final String[] messageState = new String[]{"", ""};
    public final static String CREATED_AT = "2025-05-08T10:15:30Z";
    public final static String UPDATED_AT = "2025-05-08T10:20:30Z";

    @Provides
    @Singleton
    OkHttpClient provideOkHttpClient() {
        return new OkHttpClient();
    }

    @Provides
    @Singleton
    Retrofit retrofit(OkHttpClient client, ObjectMapper mapper) {
        return new Retrofit.Builder()
                .baseUrl(Constants.BASE_API_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
    }

    @Provides
    @Singleton
    static ClientEndpoint provideClientEndpoint() {
        return mock(ClientEndpoint.class);
    }

    @Provides
    @Singleton
    public EventListener provideEventListener() {
        EventListener eventListener = mock(EventListener.class);

        when(eventListener.listen(anyString(), eq(UserDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(User.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(Group.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(GameDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(Member.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(FriendDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(LoginResultDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(Message.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(CreateMemberDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(CreateGroupDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(CreateGameDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(PlayerDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ExpectedMoveDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(MoveDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(BuildingDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ResourceCountDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ResourceDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(GameSettingsDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(MapDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RemainingBuildingDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RobberDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RobDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(StateDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(TileDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdatePlayerDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdateGameDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdateUserDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(PlayerDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ExpectedMoveDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(MoveDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(BuildingDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ResourceCountDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(ResourceDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(GameSettingsDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(MapDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RemainingBuildingDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RobberDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(RobDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(StateDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(TileDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdatePlayerDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdateGameDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UpdateUserDto.class)))
                .thenReturn(Observable.never());
        when(eventListener.listen(anyString(), eq(MapTemplateDto.class)))
        .thenReturn(Observable.never());

        return eventListener;
    }


    @Provides
    @Singleton
    WebSocketService provideWebSocketService() {
        return mock(WebSocketService.class);
    }


    @Provides
    @Singleton
    public Subscriber provideSubscriber() {
        return new Subscriber();
    }

    @Provides
    @Singleton
    static MediaProvider provideMockMediaProvider() {
        MediaProvider mediaProvider = mock(MediaProvider.class);
        when(mediaProvider.provide(anyString())).thenReturn(null);
        when(mediaProvider.getWelcomeMediaPlayer()).thenReturn(null);
        when(mediaProvider.isTest()).thenReturn(true);
        return mediaProvider;
    }

    @Provides
    @Singleton
    static MusicService musicService(MediaProvider mediaProvider) {
        MusicService mock = mock(MusicService.class);

        doNothing().when(mock).playMusic();
        doNothing().when(mock).pauseMusic();
        doNothing().when(mock).nextTrack();
        doNothing().when(mock).lastTrack();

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
    @Provides
    @Singleton
    ObjectMapper mapper() {
        return new ObjectMapper()
                .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .setSerializationInclusion(JsonInclude.Include.NON_ABSENT);
    }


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

    @Provides
    @Singleton
    public GameService provideGameService() {
        return new GameService();
    }

    @Provides
    @Singleton
    TokenStorage provideTokenStorage() {
        TokenStorage mock = mock(TokenStorage.class);

        UserSettings userSettings = new UserSettings();
        when(mock.getUserSettings()).thenReturn(userSettings);
        PersistenceService persistenceService = new PersistenceService("123");
        when(mock.getPersistenceService()).thenReturn(persistenceService);


        //TODO RememberMe mock
//        when(mock.loadRefreshToken()).thenReturn("refreshToken");
        when(mock.getAvatar()).thenReturn("de/uniks/stp25/icons/question.png");
        when(mock.getAccessToken()).thenReturn("Bearer authToken");
        when(mock.loadRefreshToken()).thenReturn(null);
        when(mock.getUserId()).thenReturn("123");
        when(mock.getGameId()).thenReturn("me");
        return mock;
    }

    @Provides
    @Singleton
    public AuthenticationApi provideApiService() {
        AuthenticationApi mockRetro = mock(AuthenticationApi.class);

//        LoginResultDto response = new LoginResultDto("","","123", "MockUser","","",null, "token", "token");
//        Observable<Response<LoginResultDto>> mockResponse = Observable.just(Response.success(response));
//        when(mockRetro.signUp(any(), anyString(), anyString())).thenReturn(mockResponse);
        setupAuthenticationMocks(mockRetro);

        // We need to return the main mock, but all sub-services are set up
        return mockRetro;
    }

    // ==================== HELPER METHODS ====================

    private void setupAuthenticationMocks(AuthenticationApi mock) {
        // Login mit 3 Strings
        when(mock.login(any(), any(), any()))
                .thenAnswer(inv -> {
                    String username = inv.getArgument(0);
                    String password = inv.getArgument(2);

                    if ("username".equals(username) && "wrongPassword".equals(password)) {
                        return error("Invalid username or password.", "Unauthorized", 401);
                    }

                    return success(new LoginResultDto(
                            CREATED_AT, UPDATED_AT, "123",
                            username,
                            "online", "", null,
                            "authToken", null
                    ));

                });

        // SignUp mit 3 Strings
        when(mock.signUp(any(), any(), any()))
                .thenAnswer(inv -> {
                    String username = inv.getArgument(0);

                    if ("takenUsername".equals(username)) {
                        return error("Username already taken", "Conflict", 409);
                    }

                    return success(new LoginResultDto(
                            CREATED_AT, UPDATED_AT, "1",
                            username,
                            "online", null, null,
                            "authToken", "refreshToken"
                    ));
                });
    }

    @Provides
    @Singleton
    UsersApi provideUsersApi() {
        UsersApi mock = mock(UsersApi.class);

        when(mock.getUsers(anyString()))
                .thenAnswer(inv -> {
                    String token = inv.getArgument(0);

                    if ("Bearer authToken".equals(token)) {
                        return Observable.just(Response.success(List.of(
                                new User(CREATED_AT, UPDATED_AT, "1", "User1", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "2", "User2", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "3", "User3", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "4", "User4", "offline", ""))));
                    }

                    return Observable.just(Response.error(401,
                            ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
                });

        // Get a single user
        when(mock.getUser(anyString(), anyString())).thenAnswer(inv -> {
            String token = inv.getArgument(0);
            String userId = inv.getArgument(1);

            if ("Bearer authToken".equals(token)) {
                switch (userId) {
                    case "1":
                        return Observable.just(Response.success(
                                new UserDto("User1", null, "123")));
                    case "2":
                        return Observable.just(Response.success(
                                new UserDto("User2", null, "123")));
                    case "3":
                        return Observable.just(Response.success(
                                new UserDto("User3", null, "123")));
                    case "123":
                        return Observable.just(Response.success(
                                new UserDto("User", null, "123")));
                    default:
                        return Observable.just(Response.success(
                                new UserDto("unknownUser", null, "123")));

                }
            }
            return Observable.just(Response.error(401,
                    ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));

        });

//        when(mock.getUser(anyString(), anyString()))
//                .thenAnswer(inv -> {
//                    String token = inv.getArgument(0);
//
//                    if ("Bearer authToken".equals(token)) {
//                        return Observable.just(Response.success(
//                                new UserDto("User1", null, "123")));
//                    }
//
//                    return Observable.just(Response.error(401,
//                            ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
//                });

        // Patch user
        when(mock.patchUser(anyString(), any(), any(), any(), any()
        )).thenAnswer(inv -> Observable.just(Response.success(
                new LoginResultDto(CREATED_AT, UPDATED_AT, "5", null,
                        "online", null, null, "authToken", null)
        )));

        return mock;
    }

    @Provides
    @Singleton
    MessagesApi setupMessagesMocks() {
        MessagesApi mock = mock(MessagesApi.class);
        // Get messages
        when(mock.getChatMessages(anyString()))
                .thenAnswer(inv -> {
                    String groupId = inv.getArgument(0);
                    return switch (groupId) {
                        case "134" -> Observable.just(List.of(
                                new Message(CREATED_AT, UPDATED_AT, "user1", null, "This is a Message from User2")
                        ));
                        case "153" -> Observable.just(List.of(
                                new Message(CREATED_AT, UPDATED_AT, "user2", null, "This is another Message from User1")
                        ));
                        case "new-group-id" -> Observable.just(List.of(
                                new Message(CREATED_AT, UPDATED_AT, "user3", null, "This is a third Message from User3")
                        ));
                        default -> Observable.just(List.of());
                    };
                });


        // Create a message
        when(mock.createMessage(anyString(), anyString()))
                .thenAnswer(inv -> {
                    String groupId = inv.getArgument(0);
                    String text = inv.getArgument(1);
                    messageState[0] = groupId;
                    messageState[1] = text;
                    return Observable.just(
                            new Message(CREATED_AT, UPDATED_AT, "m2", "user", text)
                    );
                });


        // Delete message
        when(mock.deleteMessage(any(), any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(2), "", "")
                ));

        // Create a message for games
        when(mock.createMessageGames(anyString(), any())).thenAnswer(inv -> {
            String gameId = inv.getArgument(0);
            String text = inv.getArgument(1);
            messageState[0] = gameId;
            messageState[1] = text;
            return Observable.just(
                    new Message(CREATED_AT, UPDATED_AT, "m2", "user", text)
            );
        });

        // Get messages for games
        when(mock.getChatMessagesGames(anyString()))
                .thenAnswer(inv -> {
                    String gameId = inv.getArgument(0);
                    return Observable.just(List.of(
                            new Message(CREATED_AT, UPDATED_AT, "user1", "User1", "This is a Message from User1 in game "),
                            new Message(CREATED_AT, UPDATED_AT, "user2", "User2", "This is another Message from User2 in game ")
                    ));
                });
        // Delete message for games
        when(mock.deleteMessageGames(any(), any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(1), "user", "")
                ));

        return mock;
    }

    @Provides
    @Singleton
    GroupsApi setupGroupsMocks() {
        GroupsApi mock = mock(GroupsApi.class);

        when(mock.getGroupsWithMember(anyString()))
                .thenAnswer(inv -> {
                    String selectedUserId = inv.getArgument(0);
                    return Observable.just(
                            List.of(
                                    new Group(CREATED_AT, UPDATED_AT, "134", "A group", List.of("123", "2"))
                                    , new Group(CREATED_AT, UPDATED_AT, "153", "Another group", List.of("123", "1"))
                            ));
                });

        when(mock.createGroup(anyString(), anyList()))
                .thenAnswer(inv -> {
                    List<String> members = inv.getArgument(1);
                    return Observable.just(
                            new Group(CREATED_AT, UPDATED_AT, "new-group-id", "privateChat", members)
                    );
                });

        return mock;
    }

    @Provides
    @Singleton
    GamesApi setupGamesMocks() {
        GamesApi mock = mock(GamesApi.class);
        // Get all games
        //todo hier fuer api v3 gamesettingsDto values hinzugefuegt ,immer false
        GameSettingsDto dummySettings = new GameSettingsDto(1, 10, null, false, 0);

        when(mock.getAllGames(any()))
                .thenAnswer(inv -> success(
                        List.of(
                                new GameDto(CREATED_AT, UPDATED_AT, "1", "Game1", "1", 1, false, dummySettings),
                                new GameDto(CREATED_AT, UPDATED_AT, "2", "Game2", "2", 2, false, dummySettings),
                                new GameDto(CREATED_AT, UPDATED_AT, "3", "Game3", "3", 2, false, dummySettings)
                        )
                ));

        // Create game
        when(mock.createGame(any(), any(), any(), anyBoolean()))
                .thenAnswer(inv -> {
                    if ("".equals(inv.getArgument(1))) {
                        return error("password should not be empty", "", 400);
                    }
                    return success(
                            new GameDto(CREATED_AT, UPDATED_AT, "me",
                                    inv.getArgument(0), "123", 1, false, dummySettings)
                    );
                });

        // Update game
        when(mock.patchGame(anyString(), any(), any(), any(), anyBoolean(), any()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, "me",
                                inv.getArgument(2), inv.getArgument(1), 1, false, dummySettings)
                ));

        when(mock.patchGame(anyString(), any(), any(), any(), anyBoolean(), any()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, "me",
                                inv.getArgument(2), inv.getArgument(1), 1, inv.getArgument(4), dummySettings)
                ));

        when(mock.getGame(anyString()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, inv.getArgument(0), "Test", "123", 1, false, dummySettings)
                ));
        // Delete game
        when(mock.deleteGame(any()))
                .thenAnswer(inv -> success(
                        new GameDto(CREATED_AT, UPDATED_AT, inv.getArgument(0), "Test", "123", 1, false, dummySettings)
                ));
        return mock;
    }

    @Provides
    @Singleton
    GameMembersApi setupGameMembersMocks() {
        GameMembersApi mock = mock(GameMembersApi.class);
        // Get members
        //todo hier fuer api v3 spectator values hinzugefuegt ,immer false
        when(mock.getMembers(anyString()))
                .thenAnswer(inv -> success(
                        List.of(
                                new Member(CREATED_AT, UPDATED_AT, "2", "1", true, "#ff0000", false),
                                new Member(CREATED_AT, UPDATED_AT, "2", "2", true, "#ff4500", false),
                                new Member(CREATED_AT, UPDATED_AT, "3", "1", true, "#00ff00", false),
                                new Member(CREATED_AT, UPDATED_AT, "1", "1", true, "#0000ff", false)
                        )
                ));

        // Join game
        when(mock.joinGame(anyString(), any(), any()))
                .thenAnswer(inv -> {
                    if (!"test".equals(inv.getArgument(1))) {
                        return error("Invalid Password", "", 401);
                    }
                    return success(
                            new Member(
                                    CREATED_AT, UPDATED_AT,
                                    inv.getArgument(0),
                                    "123",
                                    false,
                                    "#bf0300",
                                    false)
                    );
                });

        // Get a single member
        when(mock.getMember(anyString(), anyString(), any()))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(0), inv.getArgument(1), false, inv.getArgument(2), false)
                ));

        // Update member
        when(mock.patchMember(anyString(), anyString(), any(), any()))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(0), inv.getArgument(1),
                                inv.getArgument(2), inv.getArgument(3), false)
                ));

        // Delete member
        when(mock.deleteMember(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new Member(CREATED_AT, UPDATED_AT, inv.getArgument(0), inv.getArgument(1), null, null, false)
                ));
        return mock;
    }

    @Provides
    @Singleton
    FriendsApi setupFriendsMocks() {
        FriendsApi mock = mock(FriendsApi.class);
        // Get friends
        when(mock.getFriends(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        List.of(
                                new FriendDto(CREATED_AT, UPDATED_AT, "1", inv.getArgument(0), inv.getArgument(1), null),
                                new FriendDto(CREATED_AT, UPDATED_AT, "2", inv.getArgument(0), inv.getArgument(1), null)
                        )
                ));

        // Add friend
        when(mock.addFriend(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "123", inv.getArgument(0), inv.getArgument(1), "requested")
                ));

        // Accept friend
        when(mock.acceptFriend(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "1234", inv.getArgument(0), inv.getArgument(1), "accepted")
                ));

        // Delete friend
        when(mock.deleteFriend(anyString(), anyString()))
                .thenAnswer(inv -> success(
                        new FriendDto(CREATED_AT, UPDATED_AT, "123", inv.getArgument(0), inv.getArgument(1), null)
                ));
        return mock;
    }

    @Provides
    @Singleton
    PioneersApi setupPioneersMocks() {
        PioneersApi mock = mock(PioneersApi.class);
        List<TileDto> tiles = List.of(
                new TileDto(0, 0, 0, "fields", 4),
                new TileDto(-1, 0, 1, "hills", 4),
                new TileDto(0, -1, 1, "mountains", 4),
                new TileDto(1, -1, 0, "forest", 4),
                new TileDto(1, 0, -1, "pasture", 4),
                new TileDto(0, 1, -1, "desert", 4),
                new TileDto(-1, 1, 0, "hills", 4)
        );

        List<HarborDto> harbors = List.of(
                new HarborDto(2, -2, 0, "grain", 7),
                new HarborDto(1, 0, -1, "brick", 3),
                new HarborDto(0, 2, -2, "wool", 11),
                new HarborDto(-2, 0, 2, "ore", 3)
        );
        when(mock.getMap(anyString())).thenAnswer(invocation ->
                success(new MapDto("me", tiles, harbors)));


        when(mock.getBuildings(anyString())).thenAnswer(inv -> success(
                List.of(
                        new BuildingDto(0, 1, -1, "build1", 0, "settlement", "me", "123"),
                        new BuildingDto(1, 1, -2, "build2", 6, "settlement", "me", "2"),
                        new BuildingDto(1, 0, -1, "build3", 0, "settlement", "me", "3")
                )));

        when(mock.getBuilding(anyString(), anyString())).thenAnswer(inv -> success(
                new BuildingDto(0, 1, -1, "build1", 0, "settlement", "me", "123")
        ));

        when(mock.getPlayers(anyString())).thenAnswer(inv -> success(
                List.of(
                        new PlayerDto("me", "123", "#ff0000", true, 7, new ResourceDto(8, 7, 2, 2, 0, 0),
                                new RemainingBuildingDto(5, 7, 10), 1, 1, false, false, new ResourceCountDto(7, 2, 2, 0, 0), null, 0),

                        new PlayerDto("me", "2", "#ff4500", false, 7, new ResourceDto(8, 7, 2, 2, 0, 0),
                                new RemainingBuildingDto(5, 7, 10), 1, 1, false, false, new ResourceCountDto(7, 2, 2, 0, 0), null, 0),

                        new PlayerDto("me", "3", "#00ff00", false, 7, new ResourceDto(8, 7, 2, 2, 0, 0),
                                new RemainingBuildingDto(5, 7, 10), 1, 1, false, false, new ResourceCountDto(7, 2, 2, 0, 0), null, 0)

                )
        ));

        when(mock.getPlayer(anyString(), anyString())).thenAnswer(inv -> success(
                new PlayerDto("me", "2", "#ff0000", false, 7, new ResourceDto(8, 7, 2, 2, 0, 0),
                        new RemainingBuildingDto(5, 7, 10), 1, 1, false, false, new ResourceCountDto(7, 2, 2, 0, 0), null, 0)
        ));

        when(mock.getMove(anyString(), anyString())).thenAnswer(inv -> success(
                new MoveDto(CREATED_AT, "move1", "me", "123", "roll", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null)
        ));

        when(mock.getMoves(anyString(), anyString())).thenAnswer(inv -> success(
                List.of(
                        new MoveDto(CREATED_AT, "move1", "me", "123", "roll", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null),
                        new MoveDto(CREATED_AT, "move2", "me", "123", "build", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null),
                        new MoveDto(CREATED_AT, "move3", "me", "123", "drop", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null),
                        new MoveDto(CREATED_AT, "move4", "me", "123", "rob", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null)
                )
        ));

        when(mock.getState(anyString())).thenAnswer(inv -> success(
                new StateDto(UPDATED_AT, "me", List.of(new ExpectedMoveDto("roll", List.of("123", "2", "3"))), new Point3D(0, 0, 0), null)
        ));

        when(mock.postMove(anyString(), any(), any(), any(), any(), any())).thenAnswer(inv -> success(
                new MoveDto(CREATED_AT, "move1", "me", "123", "roll", 7, null, null, new ResourceCountDto(7, 2, 2, 0, 0), null, null)
        ));

        return mock;
    }

    @Provides
    @Singleton
    InGameImageRepository setupInGameImageRepositoryMock() {
        InGameImageRepository mock = mock(InGameImageRepository.class);
        Image testImage = new Image(Objects.requireNonNull(Main.class.getResource("/de/uniks/stp25/icons/inGame/test.png")).toString());

        when(mock.getBackground(anyString())).thenReturn(testImage);
        when(mock.getBoard(anyString())).thenReturn(testImage);
        when(mock.getBuilding(anyString(), anyString())).thenReturn(testImage);
        when(mock.getResource(anyString(), anyString())).thenReturn(testImage);
        when(mock.getTile(anyString(), anyString())).thenReturn(testImage);
        when(mock.getMiscImage(anyString(), anyString())).thenReturn(testImage);
        when(mock.getNumberToken(anyString())).thenReturn(testImage);
        when(mock.getVPImage(anyString())).thenReturn(testImage);
        when(mock.getTradingImage(anyString())).thenReturn(testImage);
        when(mock.getBanner(anyString())).thenReturn(testImage);
        when(mock.getDEFAULT()).thenReturn(testImage);
        when(mock.updateHarborCache(anyMap(), anyInt(), anyString())).thenReturn(testImage);

        return mock;
    }

    // ==================== UTILITY METHODS ====================

    private <T> Observable<Response<T>> success(T body) {
        return Observable.just(Response.success(body));
    }

    private <T> Observable<Response<T>> error(String msg, String err, Integer code) {
        String body = String.format("{\"message\":\"%s\",\"error\":\"%s\",\"statusCode\":%d}", msg, err, code);
        Response<?> response = Response.error(code,
                ResponseBody.create(MediaType.get("application/json"), body));
        return Observable.error(new HttpException(response));
    }

    @Provides
    @Singleton
    MapTemplatesApi provideMockMapsApi() {
        MapTemplatesApi mock = mock(MapTemplatesApi.class);

        // Some dummy map templates
        MapTemplateDto template1 = new MapTemplateDto(CREATED_AT, UPDATED_AT, "map1", "First Map", "icon1", "none",
                "Alice", 2, null, null);
        MapTemplateDto template2 = new MapTemplateDto(CREATED_AT, UPDATED_AT, "map2", "Second Map", "icon2", "none",
                "Bob", 3, null, null);
        MapTemplateDto template3 = new MapTemplateDto(CREATED_AT, UPDATED_AT, "map3", "Third Map", "icon3", "none",
                "Charlie", 4, null, null);
        // Get all templates
        when(mock.getMapTemplates())
                .thenAnswer(inv -> success(List.of(template1, template2, template3)));

        // Get a single template
        when(mock.getMapTemplate(anyString()))
                .thenAnswer(inv -> {
                    String id = inv.getArgument(0);
                    if (id.equals("map1")) return success(template1);
                    if (id.equals("map2")) return success(template2);
                    if (id.equals("map3")) return success(template3);
                    return error("Map not found", "Not Found", 404);
                });
        return mock;
    }


}