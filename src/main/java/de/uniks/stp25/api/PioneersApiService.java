package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;

import javax.inject.Inject;

public class PioneersApiService {
    private final TokenStorage tokenStorage;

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
}