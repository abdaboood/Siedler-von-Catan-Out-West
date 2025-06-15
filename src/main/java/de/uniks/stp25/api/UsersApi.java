package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.api.dto.UpdateUserDto;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.PATCH_URL;
import static de.uniks.stp25.util.Constants.USERS_URL;

public class UsersApi {
    private final TokenStorage tokenStorage;
    private final UsersRetrofitService usersRetrofitService;

    @Inject
    public UsersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.usersRetrofitService = retrofit.create(UsersRetrofitService.class);
        this.tokenStorage = tokenStorage;
    }

    public Observable<Response<UserDto>> getUser(String accessToken, String userId) {
        String token = "Bearer " + accessToken;
        return usersRetrofitService.getUser(token, userId);
    }

    public Observable<Response<LoginResultDto>> patchUser(String id, String name, String status, String avatar, String password) {
        UpdateUserDto updatedUser = new UpdateUserDto(name, status, avatar, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return usersRetrofitService.patchUser(token, id, updatedUser);
    }

    public Observable<Response<List<User>>> getUsers(String accessToken) {
        String token = "Bearer " + accessToken;
        return usersRetrofitService.getUsers(token);
    }

    public interface UsersRetrofitService {
        @GET(PATCH_URL)
        Observable<Response<UserDto>> getUser(@Header("Authorization") String accessToken, @Path("id") String userId);


        @PATCH(PATCH_URL)
        Observable<Response<LoginResultDto>> patchUser(@Header("Authorization") String accessToken, @Path("id") String id, @Body UpdateUserDto status);

        @GET(USERS_URL)
        Observable<Response<List<User>>> getUsers(@Header("Authorization") String accessToken);

    }
}
