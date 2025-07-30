package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.MapTemplateDto;
import de.uniks.stp25.api.dto.UpdateMapTemplateDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.MAP_TEMPLATE;
import static de.uniks.stp25.util.Constants.MAP_TEMPLATE_BY_ID;

public class MapTemplatesApi {
    private final MapTemplateRetrofitService mapTemplateRetrofitService;
    private final String token;

    @Inject
    public MapTemplatesApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.mapTemplateRetrofitService = retrofit.create(MapTemplateRetrofitService.class);
        this.token = tokenStorage.getAccessToken();
    }

    public Observable<Response<MapTemplateDto>> getMapTemplateById(String _id) {
        return mapTemplateRetrofitService.getMapTemplateById(token, _id);
    }

    public Observable<Response<MapTemplateDto>> getMapTemplate(String createdBy) {
        return mapTemplateRetrofitService.getMapTemplate(token, createdBy);
    }

    public Observable<Response<List<MapTemplateDto>>> getMapTemplates() {
        return mapTemplateRetrofitService.getMapTemplates("Bearer " + token);
    }

    public Observable<Response<MapTemplateDto>> createMapTemplate(MapTemplateDto mapTemplateDto) {
        return mapTemplateRetrofitService.createMapTemplate(token, mapTemplateDto);
    }

    public Observable<Response<MapTemplateDto>> updateMapTemplate(String _id,
                                                                  UpdateMapTemplateDto updateMapTemplateDto) {
        return mapTemplateRetrofitService.patchMapTemplateById(token, _id, updateMapTemplateDto);
    }

    public Observable<Response<MapTemplateDto>> deleteMapTemplate(String _id) {
        return mapTemplateRetrofitService.deleteMapTemplateById(token, _id);
    }

    public interface MapTemplateRetrofitService {
        @POST(MAP_TEMPLATE)
        Observable<Response<MapTemplateDto>> createMapTemplate(@Header("Authorization") String accessToken,
                                                               @Body MapTemplateDto mapTemplateDto);

        @GET(MAP_TEMPLATE)
        Observable<Response<MapTemplateDto>> getMapTemplate(@Header("Authorization") String accessToken,
                                                            @Query("createdBy") String createdBy);

        @GET(MAP_TEMPLATE)
        Observable<Response<List<MapTemplateDto>>> getMapTemplates(@Header("Authorization") String accessToken);

        @GET(MAP_TEMPLATE_BY_ID)
        Observable<Response<MapTemplateDto>> getMapTemplateById(@Header("Authorization") String accessToken,
                                                                @Path("id") String id);

        @PATCH(MAP_TEMPLATE_BY_ID)
        Observable<Response<MapTemplateDto>> patchMapTemplateById(@Header("Authorization") String accessToken,
                                                                  @Path("id") String id,
                                                                  @Body UpdateMapTemplateDto updateMapTemplateDto);

        @DELETE(MAP_TEMPLATE_BY_ID)
        Observable<Response<MapTemplateDto>> deleteMapTemplateById(@Header("Authorization") String accessToken,
                                                                   @Path("id") String id);
    }
}
