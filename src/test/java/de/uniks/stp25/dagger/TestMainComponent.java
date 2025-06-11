package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.AppTest;
import de.uniks.stp25.Routes;
import de.uniks.stp25.api.*;
import de.uniks.stp25.service.*;
import de.uniks.stp25.util.MediaProvider;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.EventListener;

import javax.inject.Singleton;

@Component(modules = {TestMainModule.class})
@Singleton
public interface TestMainComponent extends MainComponent {

    // Provides all controllers from Routes
    Routes routes();

    // For dependency injection into App
    void inject(AppTest test);
    void inject(App app); // Falls du App auch in Tests verwenden möchtest
// oder was auch immer du brauchst

    // Services
//    AuthService authService();
    TokenStorage tokenStorage();
    MusicService musicService();
    MediaProvider mediaProvider();

    // WebSocket
    ClientEndpoint clientEndpoint();
    EventListener eventListener();

    // APIs
    AuthenticationApi authenticationApi();
    UsersApi usersApi();
    MessagesApi messagesApi();
    GroupsApi groupsApi();
    GamesApi gamesApi();
    GameMembersApi gameMembersApi();
    FriendsApi friendsApi();

    @Component.Builder
    interface Builder {
        @BindsInstance
        TestMainComponent.Builder mainApp(App app);

        TestMainComponent build();
    }

}