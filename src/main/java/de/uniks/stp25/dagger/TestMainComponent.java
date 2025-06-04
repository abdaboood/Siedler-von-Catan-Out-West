package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
@Component(modules = {TestAppModule.class})
public interface TestMainComponent extends MainComponent {
    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);
        TestMainComponent build();
    }
}
