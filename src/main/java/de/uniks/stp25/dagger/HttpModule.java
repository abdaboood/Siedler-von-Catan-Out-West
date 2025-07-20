package de.uniks.stp25.dagger;

import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.api.*;
import de.uniks.stp25.service.TokenStorage;
import retrofit2.Retrofit;

import javax.inject.Singleton;

@Module
public class HttpModule {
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
    public MapTemplatesApi mapTemplatesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new MapTemplatesApi(retrofit, tokenStorage);
    }

    @Provides
    @Singleton
    public MapVotesApi mapVotesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new MapVotesApi(retrofit, tokenStorage);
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
    public UsersApi usersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new UsersApi(retrofit, tokenStorage);
    }
    @Provides
    @Singleton
    public AchievementsApi achievementsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        return new AchievementsApi(retrofit, tokenStorage);
    }

}
