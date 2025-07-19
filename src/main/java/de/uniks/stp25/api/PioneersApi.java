package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.*;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.*;

public class PioneersApi {
    private final TokenStorage tokenStorage;
    private final PioneersRetrofitService pioneersRetrofitService;


    @Inject
    public PioneersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.pioneersRetrofitService = retrofit.create(PioneersRetrofitService.class);
    }

    /*TODO BELOW
     *  overloaded methods for transition phase to API v4*/
    //------------DUMMY VALUES----------------//
    RobberDto dummyRobber = null;
    ResourceCountDto dummyResources = null;
    String dummyPartner = null;
    DevelopmentCard dummyDevelopmentCard = null;

    public Observable<Response<MoveDto>> postMove(String gameId, String action, CreateBuildingDto building, RobberDto robber, ResourceCountDto resources, String partner, DevelopmentCard developmentCard) {
        CreateMoveDto move = new CreateMoveDto(action, robber, resources, partner, building, developmentCard);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.postMove(token, gameId, move);
    }
    /*TODO ABOVE
     *  overloaded methods for transition phase to API v4*/

    public Observable<Response<MapDto>> getMap(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getMap(token, gameId);
    }

    public Observable<Response<List<PlayerDto>>> getPlayers(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getPlayers(token, gameId);
    }

    public Observable<Response<PlayerDto>> getPlayer(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getPlayer(token, gameId, userId);
    }

    public Observable<Response<StateDto>> getState(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getState(token, gameId);
    }

    public Observable<Response<List<BuildingDto>>> getBuildings(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getBuildings(token, gameId);
    }

    public Observable<Response<BuildingDto>> getBuilding(String gameId, String buildingId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getBuilding(token, gameId, buildingId);
    }

    public Observable<Response<MoveDto>> postMove(String gameId, String action, CreateBuildingDto building, RobberDto robber, ResourceCountDto resources, String partner) {
        CreateMoveDto move = new CreateMoveDto(action, robber, resources, partner, building, dummyDevelopmentCard);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.postMove(token, gameId, move);
    }

    public Observable<Response<MoveDto>> postMove(String gameId, String action, CreateBuildingDto building) {
        CreateMoveDto move = new CreateMoveDto(action, dummyRobber, dummyResources, dummyPartner, building, dummyDevelopmentCard);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.postMove(token, gameId, move);
    }

    public Observable<Response<List<MoveDto>>> getMoves(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getMoves(token, gameId, userId);
    }

    public Observable<Response<MoveDto>> getMove(String gameId, String moveId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getMove(token, gameId, moveId);
    }

    public Observable<Response<PlayerDto>> patchPlayerActivity(boolean isActive, String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        UpdatePlayerDto updatePlayerDto = new UpdatePlayerDto(isActive);
        return pioneersRetrofitService.patchPlayer(token, gameId, userId, updatePlayerDto);
    }


    public Observable<Response<MoveV4Dto>> postMoveV4(String gameId, String action, CreateBuildingDto building, RobberDto robber, ResourceCountDto resources, String partner, String developmentCard) {
        CreateMoveV4Dto move = new CreateMoveV4Dto(action,robber,resources,partner, building, developmentCard);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.postMoveV4(token, gameId, move);
    }

     public Observable<Response<PlayerV4Dto>> getPlayerV4(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return pioneersRetrofitService.getPlayerV4(token, gameId, userId);
    }

    interface PioneersRetrofitService {
        @GET(PIONEERS_MAP)
        Observable<Response<MapDto>> getMap(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId
        );

        @GET(PIONEERS_MOVE_BY_ID)
        Observable<Response<MoveDto>> getMove(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Path("moveId") String moveId
        );

        @GET(PIONEERS_MOVES)
        Observable<Response<List<MoveDto>>> getMoves(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Query("userId") String userId
        );

        @GET(PIONEERS_PLAYERS)
        Observable<Response<List<PlayerDto>>> getPlayers(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId
        );

        @GET(PIONEERS_PLAYERS_BY_ID)
        Observable<Response<PlayerDto>> getPlayer(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Path("userId") String userId
        );

        @GET(PIONEERS_STATE)
        Observable<Response<StateDto>> getState(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId
        );

        @GET(PIONEERS_BUILDINGS)
        Observable<Response<List<BuildingDto>>> getBuildings(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId
        );

        @GET(PIONEERS_BUILDING)
        Observable<Response<BuildingDto>> getBuilding(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Path("buildingId") String buildingId
        );

        @POST(PIONEERS_MOVE)
        Observable<Response<MoveDto>> postMove(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Body CreateMoveDto move
        );

        @PATCH(PIONEERS_PLAYERS_BY_ID)
        Observable<Response<PlayerDto>> patchPlayer(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Path("userId") String userId,
                @Body UpdatePlayerDto updatePlayerDto
        );

        @POST(PIONEERS_MOVE)
        Observable<Response<MoveV4Dto>> postMoveV4(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Body CreateMoveV4Dto move
        );

        @GET(PIONEERS_PLAYERS_BY_ID)
        Observable<Response<PlayerV4Dto>> getPlayerV4(
                @Header("Authorization") String accessToken,
                @Path("gameId") String gameId,
                @Path("userId") String userId
        );
    }
}
