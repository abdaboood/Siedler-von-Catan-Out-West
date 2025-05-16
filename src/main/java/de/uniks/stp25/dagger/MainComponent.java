package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.Routes;
import de.uniks.stp25.controller.GameListController;

import javax.inject.Singleton;
import java.util.ResourceBundle;


@Component(modules = {MainModule.class})
@Singleton
public interface MainComponent {
    Routes routes();

    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);

        MainComponent build();
    }

}
