package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.Routes;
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

    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);

        MainComponent build();
    }


}
