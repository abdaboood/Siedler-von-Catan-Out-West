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
    TokenStorage tokenStorage;

    @Inject
    public PioneersApiService(TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
    }

    interface ApiServices {
        @POST(USERS_URL)
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST(LOGIN_URL)
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @POST(REFRESH_URL)
        Observable<Response<LoginResultDto>> refresh(@Body RefreshDto refresh);


        @GET(PATCH_URL)
        Observable<Response<UserDto>> getUser(@Header("Authorization") String accessToken, @Path("id") String userId);

        @GET(GAMES_URL)
        Observable<Response<List<GameDto>>> getAllGames(@Header("Authorization") String accessToken);

        @POST(GAMES_URL)
        Observable<Response<GameDto>> createGame(@Header("Authorization") String accessToken, @Body CreateGameDto game);

        @PATCH(PATCH_URL)
        Observable<Response<LoginResultDto>> patchUser(@Header("Authorization") String accessToken, @Path("id") String id, @Body UpdateUserDto status);

        @GET("/api/v2/users")
        Observable<Response<List<User>>> getUsers(@Header("Authorization") String accessToken);

        /////////////////////// MESSAGES ///////////////////////
        @POST("/api/v2/{namespace}/{parent}/messages")
        Observable<Message> createMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Body CreateMessageDto message);

        @GET("/api/v2/{namespace}/{parent}/messages")
        Observable<List<Message>> getMessages(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent);

        @DELETE("/api/v2/{namespace}/{parent}/messages/{id}")
        Observable<Response<Void>> deleteMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);

        /////////////////////// GROUPS ///////////////////////
        @POST("/api/v2/groups")
        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);

        @GET("/api/v2/groups")
        Observable<List<Group>> getAllGroups(@Header("Authorization") String accessToken, @Query("members") String members);

        /////////////////////// MEMBER ///////////////////////
        @GET(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> getMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId);

        @PATCH(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> patchMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId, @Body UpdateMemberDto updateMemberDto);

        @DELETE(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> deleteMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId);

        @POST(MEMBERS_URL)
        Observable<Response<Member>> joinGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Body CreateMemberDto createMemberDto);

        @GET(MEMBERS_URL)
        Observable<Response<List<Member>>> getMembers(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        /////////////////////// GAME ///////////////////////

        @GET(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> getGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        @DELETE(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> deleteGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        @PATCH(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> patchGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Body UpdateGameDto dto);


    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    ApiServices apiServices = retrofit.create(ApiServices.class);

    public Observable<Response<LoginResultDto>> signUp(String username, String avatar, String password) {
        UserDto newUser = new UserDto(username, avatar, password);
        return apiServices.signUp(newUser);
    }

    public Observable<Response<LoginResultDto>> login(String username, String avatar, String password) {

        String token = tokenStorage.loadRefreshToken();
        if (Objects.nonNull(token)) {
            RefreshDto newRefresh = new RefreshDto(token);
            return apiServices.refresh(newRefresh);
        }
        UserDto newUser = new UserDto(username, avatar, password);
        return apiServices.login(newUser);
    }

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        String token = "Bearer " + accessToken;
        return apiServices.getAllGames(token);
    }

    public Observable<Response<UserDto>> getUser(String accessToken, String userId) {
        String token = "Bearer " + accessToken;
        return apiServices.getUser(token, userId);
    }

    public Observable<Response<GameDto>> createGame(String name, String password) {
        CreateGameDto newGame = new CreateGameDto(name, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createGame(token, newGame);
    }

    public Observable<Response<LoginResultDto>> patchUser(String id, String name, String status, String avatar, String password) {
        UpdateUserDto updatedUser = new UpdateUserDto(name, status, avatar, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.patchUser(token, id, updatedUser);
    }

    public Observable<Response<List<User>>> getUsers(String accessToken) {
        String token = "Bearer " + accessToken;
        return apiServices.getUsers(token);
    }


    // /////////////////////// MESSAGES ///////////////////////
    public Observable<Message> createMessage(String groupId, String text) {
        CreateMessageDto messageDto = new CreateMessageDto(text);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createMessage(token, "groups", groupId, messageDto);
    }

    public Observable<List<Message>> getChatMessages(String groupId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getMessages(token, "groups", groupId);
    }

    public Observable<Response<Void>> deleteMessage(String groupId, String messageId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.deleteMessage(token, "groups", groupId, messageId);
    }

    /////////////////////////// GROUPS ///////////////////////
    public Observable<List<Group>> getGroupsWithMember(String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        String queryParam = String.join(",", tokenStorage.getUserId(), userId);
        return apiServices.getAllGroups(token, queryParam);
    }

    public Observable<Group> createGroup(String name, List<String> members) {
        CreateGroupDto newGroup = new CreateGroupDto(name, members);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createGroup(token, newGroup);
    }

    /////////////////////// MEMBER ///////////////////////
    public Observable<Response<Member>> joinGame(String gameId, String password) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        CreateMemberDto createMemberDto = new CreateMemberDto(true, password);
        return apiServices.joinGame(token, gameId, createMemberDto);
    }

    public Observable<Response<List<Member>>> getMembers(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getMembers(token, gameId);
    }

    public Observable<Response<Member>> patchMember(String gameId, String userId, boolean readyStatus) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        UpdateMemberDto updateMemberDto = new UpdateMemberDto(readyStatus);
        return apiServices.patchMember(token, userId, gameId, updateMemberDto);
    }

    public Observable<Response<Member>> deleteMember(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.deleteMember(token, gameId, userId);
    }

    public Observable<Response<Member>> getMember(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getMember(token, gameId, userId);
    }
    /////////////////////// GAME ///////////////////////
    public Observable<Response<GameDto>> deleteGame(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.deleteGame(token, gameId);
    }

    public Observable<Response<GameDto>> patchGame(String gameId, String newOwnerUserId, String name, String password) {
        UpdateGameDto dto = new UpdateGameDto(name, newOwnerUserId, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.patchGame(token, gameId, dto);
    }

    public Observable<Response<GameDto>> getGame(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getGame(token, gameId);
    }
}
