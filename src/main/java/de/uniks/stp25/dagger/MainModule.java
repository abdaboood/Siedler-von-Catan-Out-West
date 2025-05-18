package de.uniks.stp25.dagger;

import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.TokenStorage;
import org.fulib.fx.FulibFxApp;

import javax.inject.Singleton;

@Module
public class MainModule {

    @Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {
        return new ObjectMapper();
    }
    @Provides
    FulibFxApp fulibFxApp(App app) {
        return app;
    }

    @Provides
    PioneersApiService apiService(TokenStorage tokenStorage) {
        return new PioneersApiService(tokenStorage);
    }

    @Singleton
    @Provides
    TokenStorage tokenStorage() {
        return new TokenStorage();
    }

}
