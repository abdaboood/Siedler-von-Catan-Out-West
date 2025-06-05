package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.User; // Annahme: Freundesliste gibt User-Objekte zurück
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response; // Für PUT/PATCH/DELETE, die oft nur einen Status zurückgeben
import retrofit2.Retrofit;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.PUT;
import retrofit2.http.Path; // Für {from} und {to} in der URL

import javax.inject.Inject;
import java.util.List;

// Keine Konstanten wie MEMBERS_URL, da die Pfade direkt in den Annotations stehen oder dynamisch sind
// static de.uniks.stp25.util.Constants.*; // Nicht benötigt, es sei denn, Sie definieren hier neue Konstanten

public class FriendsApi {
    private final FriendsRetrofitService friendsRetrofitService;
    private final TokenStorage tokenStorage;

    @Inject
    public FriendsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.friendsRetrofitService = retrofit.create(FriendsRetrofitService.class);
        this.tokenStorage = tokenStorage;
    }

    interface FriendsRetrofitService {
        //TODO
    }
    //TODo implement interface
}




















