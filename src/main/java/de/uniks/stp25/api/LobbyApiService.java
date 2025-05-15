package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.GameDto;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

import java.util.List;

public interface LobbyApiService {


    @GET("games")
    Observable<List<GameDto>> findAll();

    @GET("games")
    Observable<List<GameDto>> findAll(@Query("ids") List<String> ids);

    @GET("games/{id}")
    Observable<GameDto> findOne(@Path("id") String id);
}
