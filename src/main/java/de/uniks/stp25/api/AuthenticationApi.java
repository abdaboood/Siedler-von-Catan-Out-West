package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.api.dto.RefreshDto;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.Body;
import retrofit2.http.POST;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

public class AuthenticationApi {
    private final AuthRetrofitService authRetrofitService;
    private final TokenStorage tokenStorage;


    @Inject
    public AuthenticationApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.authRetrofitService = retrofit.create(AuthRetrofitService.class);
    }


    public Observable<Response<LoginResultDto>> signUp(String username, String avatar, String password) {
        UserDto newUser = new UserDto(username, avatar, password);
        return authRetrofitService.signUp(newUser);
    }

    public Observable<Response<LoginResultDto>> login(String username, String avatar, String password) {
        String token = tokenStorage.loadRefreshToken();
        if (Objects.nonNull(token)) {
            RefreshDto newRefresh = new RefreshDto(token);
            return authRetrofitService.refresh(newRefresh);
        }
        UserDto newUser = new UserDto(username, avatar, password);
        return authRetrofitService.login(newUser);
    }


    public interface AuthRetrofitService {
        @POST(USERS_URL)
        Observable<Response<LoginResultDto>> signUp(@Body UserDto user);

        @POST(LOGIN_URL)
        Observable<Response<LoginResultDto>> login(@Body UserDto user);

        @POST(REFRESH_URL)
        Observable<Response<LoginResultDto>> refresh(@Body RefreshDto refresh);
    }
}
