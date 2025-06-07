package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.Routes;

import javax.inject.Inject;
import javax.inject.Singleton;

@Component(modules = {TestMainModule.class, HttpModule.class})
@Singleton
public interface TestMainComponent extends MainComponent {
    Routes routes();
    void inject(App app);
    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);
        TestMainComponent build();
    }
}

