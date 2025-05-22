package de.uniks.stp25;

import dagger.Component;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.dagger.MainModule;
import de.uniks.stp25.service.TokenStorage;

import javax.inject.Singleton;

@Component(modules = {MainModule.class, TestModule.class})
@Singleton
public interface TestComponent extends MainComponent {

    PioneersApiService pioneersApiService();

    TokenStorage tokenStorage();

    @Component.Builder
    interface Builder extends MainComponent.Builder {
        @Override
        TestComponent build();
    }
}
