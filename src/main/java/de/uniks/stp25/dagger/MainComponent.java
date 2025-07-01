package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.Routes;
import de.uniks.stp25.api.*;
import de.uniks.stp25.component.BuildingComponent;
import de.uniks.stp25.component.GameBoardComponent;
import de.uniks.stp25.component.RobberComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.ws.EventListener;

import javax.inject.Singleton;


@Component(modules = {MainModule.class, HttpModule.class})
@Singleton
public interface MainComponent {
    Routes routes();

    void inject(App app);

    AuthService authService();

    EventListener eventListener();

    void inject(GameBoardComponent gameBoardComponent);
    void inject(RobberComponent robberComponent);
    void inject(BuildingComponent buildingComponent);
    void inject(PioneersApi pioneersApi);
    void inject(AuthenticationApi authRetrofitService);
    void inject(UsersApi.UsersRetrofitService usersRetrofitService);
    void inject(GameMembersApi.GameMembersRetrofitService gameMembersRetrofitService);
    void inject(GamesApi.GamesRetrofitService gamesRetrofitService);
    void inject(FriendsApi.FriendsRetrofitService friendsRetrofitService);
    void inject(MessagesApi.MessagesRetrofitService messagesRetrofitService);
    void inject(GroupsApi.GroupsRetrofitService groupsRetrofitService);

    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);

        MainComponent build();
    }


}