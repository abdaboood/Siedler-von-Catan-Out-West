package de.uniks.stp25.api;

import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;
import de.uniks.stp25.model.User;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.api.dto.UpdateUserDto;

public interface PioneersApiService {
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
