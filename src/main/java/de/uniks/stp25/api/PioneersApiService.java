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
        //----------------------------------------Game-Members----------------------------------------//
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

        //----------------------------------------Authentication----------------------------------------//
        @POST(USERS_URL)
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST(LOGIN_URL)
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @POST(REFRESH_URL)
        Observable<Response<LoginResultDto>> refresh(@Body RefreshDto refresh);

        //----------------------------------------Users----------------------------------------//
        @GET(PATCH_URL)
        Observable<Response<UserDto>> getUser(@Header("Authorization") String accessToken, @Path("id") String userId);

        @GET("/api/v1/users")
        Observable<Response<List<UserNewDto>>> getUsers(@Header("Authorization") String accessToken);

        @PATCH(PATCH_URL)
        Observable<Response<LoginResultDto>> patchUser(@Header("Authorization") String accessToken, @Path("id") String id, @Body UpdateUserDto status);

        //----------------------------------------Game----------------------------------------//
        @GET(GAMES_URL)
        Observable<Response<List<GameDto>>> getAllGames(@Header("Authorization") String accessToken);

        @POST(GAMES_URL)
        Observable<Response<GameDto>> createGame(@Header("Authorization") String accessToken, @Body CreateGameDto game);

        //----------------------------------------Messages----------------------------------------//
        @POST("/api/v1/{namespace}/{parent}/messages")
        Observable<Message> createMessage(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Body CreateMessageDto message);

        @GET("/api/v1/{namespace}/{parent}/messages/{id}")
        Observable<List<Message>> getMessages(@Header("Authorization") String accessToken, @Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);

        //----------------------------------------Groups----------------------------------------//
        @POST("/api/v1/groups")
        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);

        @GET("/api/v1/groups/{id}")
        Observable<Group> getGroup(@Header("Authorization") String accessToken, @Path("id") String id);

    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    ApiServices apiServices = retrofit.create(ApiServices.class);

    //----------------------------------------Authentication----------------------------------------//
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

    //----------------------------------------Game-Members----------------------------------------//
    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        String token = "Bearer " + accessToken;
        return apiServices.getAllGames(token);
    }

    public Observable<Response<GameDto>> createGame(String name, String password) {
        CreateGameDto newGame = new CreateGameDto(name, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createGame(token, newGame);
    }

    //----------------------------------------Users----------------------------------------//
    public Observable<Response<UserDto>> getUser(String accessToken, String userId) {
        String token = "Bearer " + accessToken;
        return apiServices.getUser(token, userId);
    }

    public Observable<Response<List<UserNewDto>>> getUsers(String accessToken) {
        String token = "Bearer " + accessToken;
        return apiServices.getUsers(token);
    }

    public Observable<Response<LoginResultDto>> patchUser(String id, String name, String status, String avatar, String password) {
        UpdateUserDto updatedUser = new UpdateUserDto(name, status, avatar, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.patchUser(token, id, updatedUser);
    }

    //----------------------------------------Messages----------------------------------------//
    public Observable<Message> createMessage(String namespace, String parent, String text) {
        CreateMessageDto newMessage = new CreateMessageDto(text);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createMessage(namespace, parent, token, newMessage);
    }

    public Observable<List<Message>> getMessage(String namespace, String parent, String id) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getMessages(token, namespace, parent, id);
    }

    //----------------------------------------Groups----------------------------------------//
    public Observable<Group> createGroup(String name, List<String> members) {
        CreateGroupDto newGroup = new CreateGroupDto(name, members);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.createGroup(token, newGroup);
    }

    public Observable<Group> getGroup(String id) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return apiServices.getGroup(token, id);
    }

    //----------------------------------------Game-Members----------------------------------------//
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

}
