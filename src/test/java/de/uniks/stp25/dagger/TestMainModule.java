package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.component.MusicSettingComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.GameService;
import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.DefaultMediaProvider;
import de.uniks.stp25.util.MediaProvider;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import okhttp3.OkHttpClient;

import org.fulib.fx.FulibFxApp;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

import javax.inject.Singleton;

import java.io.File;
import java.net.URL;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.doNothing;


@Module
public class TestMainModule {

    /*@Provides
    @Singleton
    public ObjectMapper provideObjectMapper() {
        return new ObjectMapper();
    }*/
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
    public AuthService authService(PioneersApiService apiService, TokenStorage tokenStorage, GameService gameService) {
        return new AuthService(apiService, tokenStorage);
    }


    @Provides
    @Singleton
    MusicSettingComponent musicSettingComponent(MusicService musicService) {
        return new MusicSettingComponent(musicService);
    }

//    @Provides
//    @Singleton
//    public MediaProvider provideMediaProvider(DefaultMediaProvider provider) {
//        return provider;
//    }

    @Provides
    @Singleton
    static MediaProvider provideMockMediaProvider() {
        MediaProvider mediaProvider = mock(MediaProvider.class);
        // Alle Medien-Rückgaben mocken
        when(mediaProvider.provide(anyString())).thenReturn(null);
        when(mediaProvider.getWelcomeMediaPlayer()).thenReturn(null);
        return mediaProvider;
    }

    @Provides
    @Singleton
    static MusicService musicService(MediaProvider mediaProvider) {
        MusicService mock = mock(MusicService.class);

        // Korrektes Mocking für Void-Methoden
        doNothing().when(mock).playMusic();
        doNothing().when(mock).pauseMusic();
        doNothing().when(mock).nextTrack();
        doNothing().when(mock).lastTrack();

        // Mocking für Methoden mit Rückgabewert
        when(mock.isMuted()).thenReturn(false);
        when(mock.isPaused()).thenReturn(false);
        when(mock.getVolume()).thenReturn(0.5);

        doNothing().when(mock).setVolume(anyDouble());
        doNothing().when(mock).mute();

        return mock;
    }

}


