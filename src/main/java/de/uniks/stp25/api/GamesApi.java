package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.*;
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
    /*TODO BELOW
     *  overloaded methods for transition phase to API v3*/
    //------------DUMMY VALUES----------------//
    RobberDto dummyRobber = new RobberDto(0, 0, 0, "test");
    ResourceDto dummyResources = new ResourceDto(3, 4, 3, 6, 2, 1);
    String dummyPartner = "test";
    GameSettingsDto dummySettings = new GameSettingsDto(2, 10);
    boolean dummyStarted = false;

    @Inject
    public GamesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.gamesRetrofitService = retrofit.create(GamesRetrofitService.class);
        this.tokenStorage = tokenStorage;
    }

    public Observable<Response<GameDto>> createGame(String name, String password, GameSettingsDto settings, boolean hasStarted) {
        CreateGameDto newGame = new CreateGameDto(name, hasStarted, settings, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.createGame(token, newGame);
    }

    public Observable<Response<GameDto>> patchGame(String gameId, String newOwnerUserId, String name, String password, GameSettingsDto gameSettings) {
        UpdateGameDto dto = new UpdateGameDto(name, newOwnerUserId, null, gameSettings, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.patchGame(token, gameId, dto);
    }

    /*TODO ABOVE
     *  overloaded methods for transition phase to API v3*/

    public Observable<Response<GameDto>> createGame(String name, String password) {
        CreateGameDto newGame = new CreateGameDto(name, dummyStarted, dummySettings, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.createGame(token, newGame);
    }

    public Observable<Response<List<GameDto>>> getAllGames(String accessToken) {
        String token = "Bearer " + accessToken;
        return gamesRetrofitService.getAllGames(token);
    }

    public Observable<Response<GameDto>> deleteGame(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.deleteGame(token, gameId);
    }

    public Observable<Response<GameDto>> patchGame(String gameId, String newOwnerUserId, String name, String password, Boolean started) {
        UpdateGameDto dto = new UpdateGameDto(name, newOwnerUserId, started, dummySettings, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.patchGame(token, gameId, dto);
    }

    public Observable<Response<GameDto>> patchGame(String gameId, String newOwnerUserId, String name, String password) {
        UpdateGameDto dto = new UpdateGameDto(name, newOwnerUserId, null, dummySettings, password);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gamesRetrofitService.patchGame(token, gameId, dto);
    }

    public Observable<Response<GameDto>> getGame(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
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
