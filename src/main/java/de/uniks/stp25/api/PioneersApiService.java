package de.uniks.stp25.api;

import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;
import de.uniks.stp25.model.User;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.api.dto.UpdateUserDto;

import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.api.dto.UserDto;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

public class PioneersApiService {

    interface ApiServices {
        @POST("/api/v1/users")
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST("/api/v1/auth/login")
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @POST("users")
        Observable<User> createUser(@Body UserDto dto);

        @GET("users")
        Observable<List<User>> findAll();

        @GET("users")
        Observable<List<User>> findAll(@Query("ids") List<String> ids);

        @GET("users/{id}")
        Observable<User> findOne(@Path("id") String id);

        @PATCH("users/{id}")
        Observable<User> update(@Path("id") String id, @Body UpdateUserDto dto);

        @DELETE("users/{id}")
        Observable<User> delete(@Path("id") String id);
    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pioneers.uniks.de")
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    //ApiServices apiServices = retrofit.create(ApiServices.class);
    private final ApiServices apiServices;

    // Konstruktor, den Dagger verwenden kann
    public PioneersApiService(Retrofit retrofit) {
        this.apiServices = retrofit.create(ApiServices.class);
    }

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

    public Observable<List<User>> findAll() {
        return apiServices.findAll();
    }
    public Observable<List<User>> findAll(List<String> ids) {
        return apiServices.findAll(ids);
    }
    public Observable<User> createUser(UserDto dto) {
        return apiServices.createUser(dto);
    }

    public Observable<User> findOne(String id) {
        return apiServices.findOne(id);
    }

    public Observable<User> update(String id, UpdateUserDto dto) {
        return apiServices.update(id, dto);
    }

    public Observable<User> delete(String id) {
        return apiServices.delete(id);
    }

}


