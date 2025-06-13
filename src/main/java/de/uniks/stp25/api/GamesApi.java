package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateGameDto;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.UpdateGameDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.GAMES_URL;
import static de.uniks.stp25.util.Constants.GAME_PATCH_DELETE_URL;

public class GamesApi {
    private final TokenStorage tokenStorage;
    private final GamesRetrofitService gamesRetrofitService;

    @Inject
    public GamesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.gamesRetrofitService = retrofit.create(GamesRetrofitService.class);
        this.tokenStorage = tokenStorage;
    }

    public Observable<Response<GameDto>> createGame(String name, String password) {
        CreateGameDto newGame = new CreateGameDto(name, password);
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return gamesRetrofitService.createGame(token, newGame);
    }

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        String token = "Bearer " + accessToken;
        return gamesRetrofitService.getAllGames(token);
    }
    public Observable<Response<GameDto>> deleteGame(String gameId) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return gamesRetrofitService.deleteGame(token, gameId);
    }

    public Observable<Response<GameDto>> patchGame(String gameId, String newOwnerUserId, String name, String password) {
        UpdateGameDto dto = new UpdateGameDto(name, newOwnerUserId, password);
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return gamesRetrofitService.patchGame(token, gameId, dto);
    }

    public Observable<Response<GameDto>> getGame(String gameId) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return gamesRetrofitService.getGame(token, gameId);
    }

    public interface GamesRetrofitService {
        @GET(GAMES_URL)
        Observable<Response<List<GameDto>>> getAllGames(@Header("Authorization") String accessToken);

        @POST(GAMES_URL)
        Observable<Response<GameDto>> createGame(@Header("Authorization") String accessToken, @Body CreateGameDto game);

        @GET(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> getGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        @DELETE(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> deleteGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        @PATCH(GAME_PATCH_DELETE_URL)
        Observable<Response<GameDto>> patchGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Body UpdateGameDto dto);
    }
}
