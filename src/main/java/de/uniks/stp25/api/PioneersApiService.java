package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.api.dto.UserDto;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

public class PioneersApiService {

    interface CreateUsers {
        @POST("/api/v1/users")
        Call<LoginResultDto> createUser(@Body UserDto user);
    }

    Retrofit retrofit = new Retrofit.Builder()
            .baseUrl("https://pioneers.uniks.de")
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    CreateUsers createUsers = retrofit.create(CreateUsers.class);

    public void createUser(String username, String password, Callback<LoginResultDto> callback) {
        //---------------TODO----------------//
        //add and connect the chosen avatar to the UserDto
        //---------------TODO----------------//
        UserDto newUser = new UserDto(username, null, password);

        createUsers.createUser(newUser).enqueue(new Callback<LoginResultDto>() {

            @Override
            public void onResponse(Call<LoginResultDto> call, Response<LoginResultDto> response) {
                callback.onResponse(call, response);
            }

            @Override
            public void onFailure(Call<LoginResultDto> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }

}
