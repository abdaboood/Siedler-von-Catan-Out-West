package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.component.BuildingComponent;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.*;
import de.uniks.stp25.storage.UserSettings;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.DefaultMediaProvider;
import de.uniks.stp25.util.InGameImageRepository;
import de.uniks.stp25.util.MediaProvider;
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
    ObjectMapper mapper() {
        return new ObjectMapper()
                .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .setSerializationInclusion(JsonInclude.Include.NON_ABSENT);
    }

    @Provides
    @Singleton
    public OkHttpClient provideOkHttpClient() {
        return new OkHttpClient.Builder().build();
    }

    @Provides
    @Singleton
    Retrofit retrofit(OkHttpClient client, ObjectMapper mapper) {
        return new Retrofit.Builder()
                .baseUrl(Constants.BASE_API_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();
    }

    @Provides
    FulibFxApp fulibFxApp(App app) {
        return app;
    }

    @Provides
    @Singleton
    public AuthService authService(TokenStorage tokenStorage, AuthenticationApi authenticationApi, UsersApi usersApi) {
        return new AuthService(tokenStorage, authenticationApi, usersApi);
    }

    @Provides
    @Singleton
    MusicService musicService(MediaProvider mediaProvider) {
        return new MusicService(mediaProvider);
    }

    @Provides
    @Singleton
    MusicSettingComponent musicSettingComponent(MusicService musicService) {
        return new MusicSettingComponent(musicService);
    }

    @Provides
    @Singleton
    public MediaProvider provideMediaProvider(DefaultMediaProvider provider) {
        return provider;
    }

    @Provides
    @Singleton
    public GameService provideGameService() {
        return new GameService();
    }

    @Provides
    @Singleton
    public InGameImageRepository provideInGameImageRepository() {
        return new InGameImageRepository();
    }

    @Provides
    @Singleton
    public AvatarService provideAvatarService() {
        return new AvatarService();
    }

    @Provides
    @Singleton
    public UserSettings provideUserSettings() {
        return new UserSettings();
    }

    @Provides
    @Singleton
    public PersistenceService providePersistenceService() {
        return new PersistenceService();
    }
}
