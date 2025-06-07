package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;

import javax.inject.Inject;
import java.util.List;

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


    /// //////////////// Games //////////////////

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        return gamesApi.getAllGames(accessToken);
    }

    public Observable<Response<GameDto>> createGame(String name, String password) {
        return gamesApi.createGame(name, password);
    }


    /// //////////////// Users //////////////////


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

    /// //////////////////////// GROUPS ///////////////////////
    public Observable<List<Group>> getGroupsWithMember(String userId) {
        return groupsApi.getGroupsWithMember(userId);
    }

    public Observable<Group> createGroup(String name, List<String> members) {
        return groupsApi.createGroup(name, members);
    }

    /// //////////////////// MEMBER ///////////////////////
    public Observable<Response<Member>> joinGame(String gameId, String password) {
        return gameMembersApi.joinGame(gameId, password);
    }

    public Observable<Response<List<Member>>> getMembers(String gameId) {
        return gameMembersApi.getMembers(gameId);
    }

    public Observable<Response<Member>> patchMember(String gameId, String userId, boolean readyStatus) {
        return gameMembersApi.patchMember(gameId, userId, readyStatus);
    }

    public Observable<Response<Member>> deleteMember(String gameId, String userId) {
        return gameMembersApi.deleteMember(gameId, userId);
    }

    public Observable<Response<Member>> getMember(String gameId, String userId) {
        return gameMembersApi.getMember(gameId, userId);
    }
}