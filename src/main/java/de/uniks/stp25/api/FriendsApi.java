package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.FriendDto;
import de.uniks.stp25.api.dto.FriendsStatusUpdateDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.USERS_FRIENDS_URL;
import static de.uniks.stp25.util.Constants.USERS_FRIENDS_WITH_TO_URL;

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

    Observable<Response<List<FriendDto>>> getFriends(String from, String status) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return friendsRetrofitService.getFriends(token, from, status);
    }

    Observable<Response<FriendDto>> addFriend(String from, String to) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return friendsRetrofitService.addFriend(token, from, to);
    }

    Observable<Response<FriendDto>> acceptFriend(String from, String to) {
        FriendsStatusUpdateDto statusUpdate = new FriendsStatusUpdateDto("accepted");
        String token = "Bearer " + tokenStorage.getAccessToken();
        return friendsRetrofitService.acceptFriend(token, from, to, statusUpdate);
    }

    Observable<Response<FriendDto>> deleteFriend(String from, String to) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return friendsRetrofitService.deleteFriend(token, from, to);
    }

    interface FriendsRetrofitService {
        @GET(USERS_FRIENDS_URL)
        Observable<Response<List<FriendDto>>> getFriends(
                @Header("Authorization") String accessToken,
                @Path("from") String from,
                @Query("status") String status
        );

        @PUT(USERS_FRIENDS_WITH_TO_URL)
        Observable<Response<FriendDto>> addFriend(
                @Header("Authorization") String accessToken,
                @Path("from") String from,
                @Path("to") String to
        );

        @PATCH(USERS_FRIENDS_WITH_TO_URL)
        Observable<Response<FriendDto>> acceptFriend(
                @Header("Authorization") String accessToken,
                @Path("from") String from,
                @Path("to") String to,
                @Body FriendsStatusUpdateDto statusUpdate
        );

        @DELETE(USERS_FRIENDS_WITH_TO_URL)
        Observable<Response<FriendDto>> deleteFriend(
                @Header("Authorization") String accessToken,
                @Path("from") String from,
                @Path("to") String to
        );
    }
}




















