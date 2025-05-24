package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;

//import de.uniks.stp25.api.LobbyApiService;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import okhttp3.OkHttpClient;

import org.fulib.fx.FulibFxApp;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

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
    @Singleton
    public AuthService authService(PioneersApiService apiService, TokenStorage tokenStorage, GameService gameService) {
        return new AuthService(apiService, tokenStorage);
    }

}
