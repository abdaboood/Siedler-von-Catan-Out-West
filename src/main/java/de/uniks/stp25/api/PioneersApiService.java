package de.uniks.stp25.api;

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

    interface CreateUsers {
        @POST("/api/v1/users")
        Observable<Response<LoginResultDto>> createUser(@Body UserDto user);
    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pioneers.uniks.de")
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .build();

    CreateUsers createUsers = retrofit.create(CreateUsers.class);

    public Observable<Response<LoginResultDto>> createUser(String username, String password) {
        //---------------TODO----------------//
        //add and connect the chosen avatar to the UserDto
        //---------------TODO----------------//
        UserDto newUser = new UserDto(username, null, password);

        return createUsers.createUser(newUser);
    }

}
