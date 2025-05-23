package de.uniks.stp25.dagger;

import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.TokenStorage;

import javax.inject.Singleton;

@Module
public class HttpModule {
   /* @Provides
    PioneersApiService apiService(TokenStorage tokenStorage) {
        return new PioneersApiService(tokenStorage);
    }*/

    /*@Singleton
    @Provides
    TokenStorage tokenStorage() {
        return new TokenStorage();
    }*/

}
