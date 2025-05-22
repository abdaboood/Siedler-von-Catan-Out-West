package de.uniks.stp25;

import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.TokenStorage;
import org.mockito.Mockito;

import javax.inject.Singleton;

@Module
public class TestModule {
    @Provides
    @Singleton
    PioneersApiService pioneersApiService() {
        return Mockito.mock(PioneersApiService.class);
    }

    @Provides
    @Singleton
    TokenStorage tokenStorage() {
        return Mockito.mock(TokenStorage.class);
    }
}
