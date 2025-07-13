package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.MapTemplateDto;
import de.uniks.stp25.api.dto.UpdateMapTemplateDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.MAP_TEMPLATE;
import static de.uniks.stp25.util.Constants.MAP_TEMPLATE_BY_ID;

public class MapTemplatesApi {
	private final TokenStorage tokenStorage;
	private final MapTemplateRetrofitService mapTemplateRetrofitService;

	@Inject
	public MapTemplatesApi(Retrofit retrofit, TokenStorage tokenStorage) {
		this.mapTemplateRetrofitService = retrofit.create(MapTemplateRetrofitService.class);
		this.tokenStorage = tokenStorage;
	}

	public interface MapTemplateRetrofitService {
		@POST(MAP_TEMPLATE)
		Observable<Response<MapTemplateDto>> createMapTemplate(@Header("Authorization") String accessToken,
		                                                       @Body MapTemplateDto mapTemplateDto);

		@GET(MAP_TEMPLATE)
		Observable<Response<MapTemplateDto>> getMapTemplate(@Header("Authorization") String accessToken,
		                                                    @Query("createdBy") String createdBy);

		@GET(MAP_TEMPLATE_BY_ID)
		Observable<Response<MapTemplateDto>> getMapTemplateById(@Header("Authorization") String accessToken,
		                                                        @Path("id") String id);

		@PATCH(MAP_TEMPLATE_BY_ID)
		Observable<Response<UpdateMapTemplateDto>> patchMapTemplateById(@Header("Authorization") String accessToken,
		                                                                @Path("id") String id,
		                                                                @Body UpdateMapTemplateDto updateMapTemplateDto);

		@DELETE(MAP_TEMPLATE_BY_ID)
		Observable<Response<MapTemplateDto>> deleteMapTemplateById(@Header("Authorization") String accessToken,
		                                                           @Path("id") String id);
	}
}
