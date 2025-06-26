package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.AchievementDto;
import de.uniks.stp25.api.dto.AchievementSummaryDto;
import de.uniks.stp25.api.dto.CreateAchievementDto;
import de.uniks.stp25.api.dto.UpdateAchievementDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.*;

public class AchievementsApi {
    private final AchievementsRetrofitService achievementsRetrofitService;
    private final TokenStorage tokenStorage;

    @Inject
    public AchievementsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.achievementsRetrofitService = retrofit.create(AchievementsRetrofitService.class);
    }

    public Observable<Response<AchievementSummaryDto>> getAchievements() {
        return achievementsRetrofitService.getAchievements();
    }

    public Observable<Response<AchievementSummaryDto>> getSpecificAchievementById(String id) {
        return achievementsRetrofitService.getSpecificAchievement(id);
    }

    public Observable<Response<AchievementSummaryDto>> getAchievementViaUser(String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return achievementsRetrofitService.getAchievementViaUser(token, userId);
    }

    public Observable<Response<AchievementSummaryDto>> getSpecificAchievementViaUser(String userId, String id) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return achievementsRetrofitService.getSpecificAchievementViaUser(token, userId, id);
    }

    public Observable<Response<AchievementDto>> createAchievement(String userId, String id, CreateAchievementDto achievement) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return achievementsRetrofitService.createAchievement(token, userId, id, achievement);
    }

    public Observable<Response<AchievementDto>> patchAchievement(String userId, String id, UpdateAchievementDto achievement) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return achievementsRetrofitService.patchAchievement(token, userId, id, achievement);
    }
    public Observable<Response<AchievementDto>> deleteSpecificAchievement(String userId, String id) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return achievementsRetrofitService.deleteSpecificAchievement(token, userId, id);
    }

    public interface AchievementsRetrofitService {

        @GET(ACHIEVEMENTS)
        Observable<Response<AchievementSummaryDto>> getAchievements();

        @GET(ACHIEVEMENTS_ID)
        Observable<Response<AchievementSummaryDto>> getSpecificAchievement(
                @Path("id") String id
        );

        @GET(ACHIEVEMENTS_ID)
        Observable<Response<AchievementSummaryDto>> getAchievementViaUser(
                @Header("Authorization") String accessToken,
                @Path("userId") String userId
        );

        @GET(ACHIEVEMENTS_ID_USER_ID)
        Observable<Response<AchievementSummaryDto>> getSpecificAchievementViaUser(
                @Header("Authorization") String accessToken,
                @Path("userId") String userId,
                @Path("id") String id
        );

        //TODO karim: make sure "Only the user themself may perform this."
        @PUT(ACHIEVEMENTS_ID_USER_ID)
        Observable<Response<AchievementDto>> createAchievement(
                @Header("Authorization") String accessToken,
                @Path("userId") String userId,
                @Path("id") String id,
                @Body CreateAchievementDto newAchievement
        );

        //TODO karim: make sure "Only the user themself may perform this."
        @PATCH(ACHIEVEMENTS_ID_USER_ID)
        Observable<Response<AchievementDto>> patchAchievement(
                @Header("Authorization") String accessToken,
                @Path("userId") String userId,
                @Path("id") String id,
                @Body UpdateAchievementDto updatedAchievement
        );
        @DELETE(ACHIEVEMENTS_ID_USER_ID)
        Observable<Response<AchievementDto>> deleteSpecificAchievement(
                @Header("Authorization") String accessToken,
                @Path("userId") String userId,
                @Path("id") String id
        );
    }
}
