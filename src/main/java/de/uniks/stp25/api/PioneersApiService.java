package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.*;

import java.util.List;
import de.uniks.stp25.api.dto.UserDto;

public class PioneersApiService {

    interface ApiServices {
        @POST("/api/v1/users")
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST("/api/v1/auth/login")
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @GET("/api/v1/users/{id}")
        Observable<Response<UserDto>> getUser(@Header("Authorization") String accessToken, @Path("id") String userId);

        @GET("api/v1/games")
        Observable<Response<List<GameDto>>> getAllGames(@Header("Authorization") String accessToken);

    }



    public PioneersApiService(TokenStorage tokenStorage) {

    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pioneers.uniks.de")
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    ApiServices apiServices = retrofit.create(ApiServices.class);

    public Observable<Response<LoginResultDto>> signUp(String username, String password) {
        //---------------TODO----------------//
        //add and connect the chosen avatar to the UserDto
        //---------------TODO----------------//
        UserDto newUser = new UserDto(username, password);

        return apiServices.signUp(newUser);
    }

    public Observable<Response<LoginResultDto>> login(String username, String password) {
        UserDto newUser = new UserDto(username, password);
        return apiServices.login(newUser);
    }

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        String token = "Bearer " + accessToken;
        return apiServices.getAllGames(token);
    }

    public Observable<Response<UserDto>> getUser(String accessToken, String userId) {
        String token = "Bearer " + accessToken;
        return apiServices.getUser(token, userId);
    }

}




