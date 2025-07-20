package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateVoteDto;
import de.uniks.stp25.api.dto.VoteDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;

import static de.uniks.stp25.util.Constants.*;

public class MapVotesApi {
	private final String token;
	private final MapVotesRetrofitService mapVotesRetrofitService;


	@Inject
	public MapVotesApi(Retrofit retrofit, TokenStorage tokenStorage) {
		this.token = tokenStorage.getAccessToken();
		this.mapVotesRetrofitService = retrofit.create(MapVotesRetrofitService.class);
	}

	public Observable<Response<VoteDto>> getVoteByUserId(String userId) {
		return mapVotesRetrofitService.getVotesByUserId(token, userId);
	}

	public Observable<Response<VoteDto>> getVoteByMapId(String mapId) {
		return mapVotesRetrofitService.getVotesByMapId(token, mapId);
	}

	public Observable<Response<VoteDto>> getVotesByMapAndUserId(String mapId, String userId) {
		return mapVotesRetrofitService.getVotesByMapAndUserId(token, mapId, userId);
	}

	public Observable<Response<VoteDto>> createVote(CreateVoteDto createVoteDto, String mapId) {
		return mapVotesRetrofitService.createVote(token, mapId, createVoteDto);
	}

	public Observable<Response<VoteDto>> updateVote(CreateVoteDto createVoteDto, String mapId, String userId) {
		return mapVotesRetrofitService.patchVote(token, mapId, userId, createVoteDto);
	}

	public Observable<Response<VoteDto>> deleteVote(String mapId, String userId) {
		return mapVotesRetrofitService.deleteVote(token, mapId, userId);
	}

	public interface MapVotesRetrofitService {
		@GET(VOTES_BY_USER_ID)
		Observable<Response<VoteDto>> getVotesByUserId(@Header("Authorization") String accessToken,
		                                               @Path("userId") String userId);

		@GET(VOTES_BY_MAP_ID)
		Observable<Response<VoteDto>> getVotesByMapId(@Header("Authorization") String accessToken,
		                                              @Path("mapId") String mapId);

		@GET(VOTES_BY_MAP_AND_USER_ID)
		Observable<Response<VoteDto>> getVotesByMapAndUserId(@Header("Authorization") String accessToken,
		                                                     @Path("mapId") String mapId,
		                                                     @Path("userId") String userId);

		@POST(VOTES_BY_MAP_ID)
		Observable<Response<VoteDto>> createVote(@Header("Authorization") String accessToken,
		                                         @Path("mapId") String mapId,
		                                         @Body CreateVoteDto createVoteDto);

		@PATCH(VOTES_BY_MAP_AND_USER_ID)
		Observable<Response<VoteDto>> patchVote(@Header("Authorization") String accessToken,
		                                        @Path("mapId") String mapId,
		                                        @Path("userId") String userId,
		                                        @Body CreateVoteDto createVoteDto);

		@DELETE(VOTES_BY_MAP_AND_USER_ID)
		Observable<Response<VoteDto>> deleteVote(@Header("Authorization") String accessToken,
		                                         @Path("mapId") String mapId,
		                                         @Path("userId") String userId);

	}

}
