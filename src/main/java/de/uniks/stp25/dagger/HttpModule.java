package de.uniks.stp25.dagger;

import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.TokenStorage;
import retrofit2.Retrofit;

import javax.inject.Singleton;

@Module
public class HttpModule {

    @Provides
    @Singleton
    public PioneersApiService apiService(Retrofit retorfit, TokenStorage tokenStorage) {
        return new PioneersApiService(retorfit, tokenStorage);
    }

    @Provides
    @Singleton
    public TokenStorage tokenStorage() {
        return new TokenStorage();
    }

}
