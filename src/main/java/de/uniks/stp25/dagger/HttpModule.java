package de.uniks.stp25.dagger;

import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.api.*;
import de.uniks.stp25.service.TokenStorage;
import retrofit2.Retrofit;

import javax.inject.Singleton;

@Module
public class HttpModule {
    //TODO (in progress) Refactor STRANGLER Pattern
    @Provides
    @Singleton
    public PioneersApiService apiService(
            Retrofit retrofit,
            TokenStorage tokenStorage,
            AuthenticationApi authenticationApi,
            FriendsApi friendsApi,
            GameMembersApi gameMembersApi,
            GamesApi gamesApi,
            GroupsApi groupsApi,
            MessagesApi messagesApi,
            PioneersApi pioneersApi,
            UsersApi usersApi
    ) {
        return new PioneersApiService(
                retrofit,
                tokenStorage,
                authenticationApi, // <-- NEU: authenticationApi übergeben
                friendsApi,
                gameMembersApi,
                gamesApi,
                groupsApi,
                messagesApi,
                pioneersApi,
                usersApi
        );
    }

    @Provides
    @Singleton
    public TokenStorage tokenStorage() {
        return new TokenStorage();
    }


    @Provides
    @Singleton
    public AuthenticationApi authenticationApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new AuthenticationApi(retrofit, tokenStorage);
    }
    
    @Provides
    @Singleton
    public FriendsApi friendsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new FriendsApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public GameMembersApi gameMembersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new GameMembersApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public GamesApi gamesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new GamesApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public GroupsApi groupsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new GroupsApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public MessagesApi messagesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new MessagesApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public PioneersApi pioneersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new PioneersApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public UsersApi usersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new UsersApi(retrofit, tokenStorage);
    }


}

