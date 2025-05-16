package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.api.dto.RefreshDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.api.dto.UserNewDto;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Singleton
public class PioneersApiService {
    TokenStorage tokenStorage = new TokenStorage();

    @Inject
    public PioneersApiService(TokenStorage tokenStorage, Retrofit retrofit) {
        this.tokenStorage = tokenStorage;
        this.apiServices = retrofit.create(ApiServices.class);
    }

    interface ApiServices {
        @POST("/api/v1/users")
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST("/api/v1/auth/login")
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @POST("/api/v1/auth/refresh")
        Observable<Response<LoginResultDto>> refresh(@Body RefreshDto refresh);

        @GET("/api/v1/users")
        Observable<Response<List<UserNewDto>>> findAll(@Header("Authorization") String accessToken);
    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pioneers.uniks.de")
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    ApiServices apiServices = retrofit.create(ApiServices.class);

    public Observable<Response<LoginResultDto>> signUp(String username, String password) {
        UserDto newUser = new UserDto(username, password);
        return apiServices.signUp(newUser);
    }

    public Observable<Response<LoginResultDto>> login(String username, String password) {

        String token = tokenStorage.loadToken();
        if (Objects.nonNull(token)) {
            RefreshDto newRefresh = new RefreshDto(token);
            return apiServices.refresh(newRefresh);
        }
        UserDto newUser = new UserDto(username, password);
        return apiServices.login(newUser);
    }

    public Observable<List<User>> findAll() {
        String token = tokenStorage.loadToken();
        if (token == null) {
            return Observable.error(new IllegalStateException("Kein Token vorhanden"));
        }

        return apiServices.findAll("Bearer " + token)
                .map(response -> {
                    if (response.isSuccessful() && response.body() != null) {
                        return response.body().stream()
                                .map(dto -> new User(dto._id(), dto.name(), dto.status(), dto.avatar()))
                                .collect(Collectors.toList());
                    } else {
                        throw new RuntimeException("Fehler beim Abrufen der Benutzer: " + response.code());
                    }
                });
    }
}
