package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

public class PioneersApiService {
    private final TokenStorage tokenStorage;
//    private final ApiServices apiServices;

    // TODO (in progress) Refactoring with STRANGLER PATTERN
    private final AuthenticationApi authenticationApi;
    private final FriendsApi friendsApi;
    private final GameMembersApi gameMembersApi;
    private final GamesApi gamesApi;
    private final GroupsApi groupsApi;
    private final MessagesApi messagesApi;
    private final PioneersApi pioneersApi;
    private final UsersApi usersApi;


    @Inject
    public PioneersApiService(Retrofit retrofit,
                              TokenStorage tokenStorage,
                              AuthenticationApi authenticationApi,
                              FriendsApi friendsApi,
                              GameMembersApi gameMembersApi,
                              GamesApi gamesApi,
                              GroupsApi groupsApi,
                              MessagesApi messagesApi,
                              PioneersApi pioneersApi,
                              UsersApi usersApi) {
//        this.apiServices = retrofit.create(ApiServices.class);
        this.tokenStorage = tokenStorage;

        // TODO will be deleted when done refactoring
        this.authenticationApi = authenticationApi;
        this.friendsApi = friendsApi;
        this.gameMembersApi = gameMembersApi;
        this.gamesApi = gamesApi;
        this.groupsApi = groupsApi;
        this.messagesApi = messagesApi;
        this.pioneersApi = pioneersApi;
        this.usersApi = usersApi;
    }

//    interface ApiServices {
//        /////////////////// Authentication //////////////////
//        @POST(USERS_URL)
//        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);
//
//        @POST(LOGIN_URL)
//        Observable<Response<LoginResultDto>> login(@Body UserDto user);
//
//        @POST(REFRESH_URL)
//        Observable<Response<LoginResultDto>> refresh(@Body RefreshDto refresh);
//
//        /////////////////// Games //////////////////
//        @GET(GAMES_URL)
//        Observable<Response<List<GameDto>>> getAllGames(@Header("Authorization") String accessToken);
//
//        @POST(GAMES_URL)
//        Observable<Response<GameDto>> createGame(@Header("Authorization") String accessToken, @Body CreateGameDto game);
//
//        /////////////////// Users //////////////////
//
//        @GET(PATCH_URL)
//        Observable<Response<UserDto>> getUser(@Header("Authorization") String accessToken, @Path("id") String userId);
//
//
//        @PATCH(PATCH_URL)
//        Observable<Response<LoginResultDto>> patchUser(@Header("Authorization") String accessToken, @Path("id") String id, @Body UpdateUserDto status);
//
//        @GET("/api/v2/users")
//        Observable<Response<List<User>>> getUsers(@Header("Authorization") String accessToken);
//
//        /////////////////////// MESSAGES ///////////////////////
//        @POST("/api/v2/{namespace}/{parent}/messages")
//        Observable<Message> createMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Body CreateMessageDto message);
//
//        @GET("/api/v2/{namespace}/{parent}/messages")
//        Observable<List<Message>> getMessages(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent);
//
//        @DELETE("/api/v2/{namespace}/{parent}/messages/{id}")
//        Observable<Response<Void>> deleteMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);
//
//        /////////////////////// GROUPS ///////////////////////
//        @POST("/api/v2/groups")
//        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);
//
//        @GET("/api/v2/groups")
//        Observable<List<Group>> getAllGroups(@Header("Authorization") String accessToken, @Query("members") String members);
//
//        /////////////////////// MEMBER ///////////////////////
//        @GET(MEMBER_PATCH_DELETE_URL)
//        Observable<Response<Member>> getMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId);
//
//        @PATCH(MEMBER_PATCH_DELETE_URL)
//        Observable<Response<Member>> patchMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId, @Body UpdateMemberDto updateMemberDto);
//
//        @DELETE(MEMBER_PATCH_DELETE_URL)
//        Observable<Response<Member>> deleteMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId);
//
//        @POST(MEMBERS_URL)
//        Observable<Response<Member>> joinGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Body CreateMemberDto createMemberDto);
//
//        @GET(MEMBERS_URL)
//        Observable<Response<List<Member>>> getMembers(@Header("Authorization") String accessToken, @Path("gameId") String gameId);
//
//    }


    /////////////////// Authentication //////////////////
    public Observable<Response<LoginResultDto>> signUp(String username, String avatar, String password) {
        return authenticationApi.signUp(username, avatar, password);
    }

    public Observable<Response<LoginResultDto>> login(String username, String avatar, String password) {
        return authenticationApi.login(username, avatar, password);
    }


    /////////////////// Games //////////////////

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        return gamesApi.getAllGames(accessToken);
    }
    public Observable<Response<GameDto>> createGame(String name, String password) {
        return gamesApi.createGame(name, password);
    }



    /////////////////// Users //////////////////


    public Observable<Response<UserDto>> getUser(String accessToken, String userId) {
        return usersApi.getUser(accessToken, userId);
    }

    public Observable<Response<LoginResultDto>> patchUser(String id, String name, String status, String avatar, String password) {
        return usersApi.patchUser(id, name, status, avatar, password);
    }

    public Observable<Response<List<User>>> getUsers(String accessToken) {
        return usersApi.getUsers(accessToken);
    }


    // /////////////////////// MESSAGES ///////////////////////
    public Observable<Message> createMessage(String groupId, String text) {
        return messagesApi.createMessage(groupId, text);
    }

    public Observable<List<Message>> getChatMessages(String groupId) {
        return messagesApi.getChatMessages(groupId);
    }

    public Observable<Response<Void>> deleteMessage(String groupId, String messageId) {
        return messagesApi.deleteMessage(groupId, messageId);
    }

    /////////////////////////// GROUPS ///////////////////////
    public Observable<List<Group>> getGroupsWithMember(String userId) {
        return groupsApi.getGroupsWithMember(userId);
    }

    public Observable<Group> createGroup(String name, List<String> members) {
        return groupsApi.createGroup(name, members);
    }

    /////////////////////// MEMBER ///////////////////////
    public Observable<Response<Member>> joinGame(String gameId, String password) {
        return gameMembersApi.joinGame(gameId, password);
    }

    public Observable<Response<List<Member>>> getMembers(String gameId) {
        return gameMembersApi.getMembers(gameId);
    }

    public Observable<Response<Member>> patchMember(String gameId, String userId, Boolean readyStatus, String color) {
        return gameMembersApi.patchMember(gameId, userId, readyStatus, color);
    }

    public Observable<Response<Member>> deleteMember(String gameId, String userId) {
        return gameMembersApi.deleteMember(gameId, userId);
    }

    public Observable<Response<Member>> getMember(String gameId, String userId) {
        return gameMembersApi.getMember(gameId, userId);
    }
}