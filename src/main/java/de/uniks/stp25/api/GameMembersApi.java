package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateMemberDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.UpdateMemberDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.MEMBERS_URL;
import static de.uniks.stp25.util.Constants.MEMBER_PATCH_DELETE_URL;


public class GameMembersApi {
    private final TokenStorage tokenStorage;
    private final GameMembersRetrofitService gameMembersRetrofitService;


    @Inject
    public GameMembersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.gameMembersRetrofitService = retrofit.create(GameMembersRetrofitService.class);
    }

    /*TODO BELOW
    *  overloaded methods for transition phase to API v3*/
    //------------DUMMY VALUES----------------//
    boolean dummySpectator = false;

    public Observable<Response<Member>> joinGame(String gameId, String password, String color, boolean isSpectator) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        CreateMemberDto createMemberDto = new CreateMemberDto(false, null, isSpectator, password);
        return gameMembersRetrofitService.joinGame(token, gameId, createMemberDto);
    }
    public Observable<Response<Member>> patchMember(String gameId, String userId, Boolean readyStatus, String color, boolean isSpectator) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        UpdateMemberDto updateMemberDto = new UpdateMemberDto(readyStatus, color, isSpectator);
        return gameMembersRetrofitService.patchMember(token, userId, gameId, updateMemberDto);
    }


    /*TODO ABOVE
     *  overloaded methods for transition phase to API v3*/

    public Observable<Response<Member>> joinGame(String gameId, String password, String color) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        CreateMemberDto createMemberDto = new CreateMemberDto(false, null, dummySpectator, password);
        return gameMembersRetrofitService.joinGame(token, gameId, createMemberDto);
    }

    public Observable<Response<List<Member>>> getMembers(String gameId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gameMembersRetrofitService.getMembers(token, gameId);
    }

    public Observable<Response<Member>> patchMember(String gameId, String userId, Boolean readyStatus, String color) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        UpdateMemberDto updateMemberDto = new UpdateMemberDto(readyStatus, color, dummySpectator);
        return gameMembersRetrofitService.patchMember(token, userId, gameId, updateMemberDto);
    }

    public Observable<Response<Member>> deleteMember(String gameId, String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gameMembersRetrofitService.deleteMember(token, gameId, userId);
    }

    public Observable<Response<Member>> getMember(String gameId, String userId, String color) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return gameMembersRetrofitService.getMember(token, gameId, userId, color);
    }

    public interface GameMembersRetrofitService {
        @GET(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> getMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId, @Query("color") String color);

        @GET(MEMBERS_URL)
        Observable<Response<List<Member>>> getMembers(@Header("Authorization") String accessToken, @Path("gameId") String gameId);

        @POST(MEMBERS_URL)
        Observable<Response<Member>> joinGame(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Body CreateMemberDto createMemberDto);

        @PATCH(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> patchMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId, @Body UpdateMemberDto updateMemberDto);

        @DELETE(MEMBER_PATCH_DELETE_URL)
        Observable<Response<Member>> deleteMember(@Header("Authorization") String accessToken, @Path("gameId") String gameId, @Path("userId") String userId);


    }
}
