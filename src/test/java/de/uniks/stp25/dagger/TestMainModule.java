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
import de.uniks.stp25.service.WebSocketService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.MediaProvider;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static java.util.Collections.emptyList;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doNothing;


@Module
public class TestMainModule {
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

        // Gib ein leeres Observable zurück, damit der Test nicht abstürzt
        when(eventListener.listen(anyString(), eq(GameDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(UserDto.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(User.class)))
                .thenReturn(Observable.never());

        when(eventListener.listen(anyString(), eq(Message.class)))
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

        // GetUsers Event
//        when(eventListener.listen(anyString(), eq(User.class)))
//                .thenReturn(Observable.just(
//                        new Event<>("users.2.created", new User(CREATED_AT, UPDATED_AT, "2", "TestUser", "online", "")),
//                        new Event<>("users.3.updated", new User(CREATED_AT, UPDATED_AT, "3", "UpdatedUser", "online", "")),
//                        new Event<>("users.4.deleted", new User(CREATED_AT, UPDATED_AT, "4", "DeletedUser", "offline", "")),
//                        new Event<>("users.5.created", new User(CREATED_AT, UPDATED_AT, "5", "NewUser", "online", "")),
//                        new Event<>("users.6.created", new User(CREATED_AT, UPDATED_AT, "6", "AnotherUser", "online", ""))
//                ));

//        // Nachrichten-Events für Gruppen
//        when(eventListener.listen(anyString(), eq(Message.class)))
//                .thenAnswer(inv -> {
//                    String topic = inv.getArgument(0);
//                    // Generiere dynamische Nachrichten-Events
//                    return Observable.just(
//                            new Event<>(topic + ".created", new Message(CREATED_AT, UPDATED_AT, "2", "TestUser", "Hallo!")),
//                            new Event<>(topic + ".created", new Message(CREATED_AT, UPDATED_AT, "1", "Du", "Wie geht's?"))
//                    );
//                });


        return eventListener;
    }


    @Provides
    @Singleton
    public Subscriber provideSubscriber() {
        return new Subscriber(); // oder ggf. gemockt, falls du `dispose()` o. ä. prüfen willst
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
    TokenStorage provideTokenStorage() {
        TokenStorage mock = mock(TokenStorage.class);

        //TODO RememberMe mock
//        when(mock.loadRefreshToken()).thenReturn("refreshToken");
        when(mock.getAvatar()).thenReturn("de/uniks/stp25/icons/question.png");// Immer null zurückgeben
        when(mock.getAccessToken()).thenReturn("Bearer authToken");
        when(mock.getUserId()).thenReturn("1");
        when(mock.loadRefreshToken()).thenReturn(null);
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
                    String password = inv.getArgument(2); // Passwort ist 3. Parameter

                    if ("username".equals(username) && "wrongPassword".equals(password)) {
                        return error("Invalid username or password.", "Unauthorized", 401);
                    }

                    return success(new LoginResultDto(
                            CREATED_AT, UPDATED_AT, "2",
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
                            username, // 👈 korrekt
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
                    System.out.println("Mock getUsers aufgerufen mit Token: " + token);

                    if ("Bearer authToken".equals(token)) {
                        return Observable.just(Response.success(List.of(
                                new User(CREATED_AT, UPDATED_AT, "1", "User1", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "2", "User2", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "3", "User3", "online", ""),
                                new User(CREATED_AT, UPDATED_AT, "4", "User4", "offline", "")                )));
                    }

                    return Observable.just(Response.error(401,
                            ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
                });

        // Get single user
        when(mock.getUser(anyString(), anyString()))
                .thenAnswer(inv -> {
                    String token = inv.getArgument(0);
                    System.out.println("Mock getUsers aufgerufen mit Token: " + token);

                    if ("Bearer authToken".equals(token)) {
                        return Observable.just(Response.success(List.of(
                                new User(CREATED_AT, UPDATED_AT, "1", "getUser", "online", ""))));
                    }

                    return Observable.just(Response.error(401,
                            ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
                });

        // Patch user
        when(mock.patchUser(anyString(),anyString(),any(),any(),any(),any()
        )).thenAnswer(inv -> {
            String token = inv.getArgument(0);
            System.out.println(">>> Wrapper patchUser() wurde aufgerufen mit id=" + inv.getArgument(0));
            if ("Bearer authToken".equals(token)) {
                return Observable.just(Response.success(
                        new LoginResultDto(CREATED_AT, UPDATED_AT, "5", null,
                                "online", null, null, "authToken", null)
                ));
            }
            return Observable.just(Response.error(401,
                    ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
        });

        return mock;
    }

    @Provides
    @Singleton
     MessagesApi setupMessagesMocks() {
        MessagesApi mock = mock(MessagesApi.class);
        // Get messages
        when(mock.getChatMessages(anyString()))
                .thenAnswer(inv -> {
                    System.out.println("Mock getChatMessages aufgerufen mit ID: " + inv.getArgument(0));
                    if("2".equals(inv.getArgument(0))) {
                        return success(List.of(
                                new Message(CREATED_AT, UPDATED_AT, "2", "User2", "This is a Message"),
                                new Message(CREATED_AT, UPDATED_AT, "2", "User2", "This is another Message")
                        ));
                    }
                    return Observable.just(Response.error(401,
                            ResponseBody.create(MediaType.get("application/json"), "Unauthorized")));
                });

        // Create message
        when(mock.createMessage(any(), any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, "", "",
                                inv.getArgument(2, CreateMessageDto.class).body())
                ));

        // Get single message
        when(mock.getChatMessages(any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(2), "TestUser", "This is a Message")
                ));

        // Delete message
        when(mock.deleteMessage(any(),any()))
                .thenAnswer(inv -> success(
                        new Message(CREATED_AT, UPDATED_AT, inv.getArgument(2), "", "")
                ));
        return mock;
    }

    @Provides
    @Singleton
     GroupsApi setupGroupsMocks() {
        GroupsApi mock = mock(GroupsApi.class);
        // Get all groups
        // Get all groups - korrigiert
        when(mock.getGroupsWithMember(anyString()))
                .thenAnswer(inv -> success(
                        Arrays.asList(
                                new Group(CREATED_AT, UPDATED_AT, "134", "A group", List.of("1", "2")),
                                new Group(CREATED_AT, UPDATED_AT, "153", "Another group", List.of("1", "3", "4"))
                        )
                ));

        // Create group - korrigiert
        when(mock.createGroup(any(), any()))
                .thenAnswer(inv -> {
                    CreateGroupDto dto = inv.getArgument(1);
                    if (dto.name().isEmpty()) {
                        return error("name must be longer than or equal to 1 characters", "Conflict", 400);
                    }
                    return success(
                            new Group(CREATED_AT, UPDATED_AT, "new-group-id", dto.name(), dto.members())
                    );
                });

        // Get single group
        when(mock.getGroupsWithMember(any()))
                .thenAnswer(inv -> success(
                        new Group(CREATED_AT, UPDATED_AT, inv.getArgument(0), "", emptyList())
                ));
        return mock;
    }

    @Provides
    @Singleton
     GamesApi.GamesRetrofitService setupGamesMocks() {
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
     GameMembersApi.GameMembersRetrofitService setupGameMembersMocks() {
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
     FriendsApi.FriendsRetrofitService setupFriendsMocks() {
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

    // ==================== UTILITY METHODS ====================

    @SuppressWarnings("unchecked")
    private <T> Observable<Response<T>> success(T body) {
        return Observable.just(Response.success(body));
    }

    @SuppressWarnings("unchecked")
    private <T> Observable<Response<T>> error(String msg, String err, Integer code) {
        String body = String.format("{\"message\":\"%s\",\"error\":\"%s\",\"statusCode\":%d}", msg, err, code);
        Response<?> response = Response.error(code,
                ResponseBody.create(MediaType.get("application/json"), body));
        return Observable.error(new HttpException((Response<T>) response));
    }


}