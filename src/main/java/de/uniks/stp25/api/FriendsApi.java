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

public class FriendsApi {
    private final FriendsRetrofitService friendsRetrofitService;
    private final TokenStorage tokenStorage;

    //TODO swagger provides 3 DTOs in the Context of friends ?!
    @Inject
    public FriendsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.friendsRetrofitService = retrofit.create(FriendsRetrofitService.class);
        this.tokenStorage = tokenStorage;
    }

    public Observable<Response<List<FriendDto>>> getFriends(String from, String status) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return friendsRetrofitService.getFriends(token, from, status);
    }

    public Observable<Response<FriendDto>> addFriend(String from, String to) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return friendsRetrofitService.addFriend(token, from, to);
    }

    public Observable<Response<FriendDto>> acceptFriend(String from, String to) {
        FriendsStatusUpdateDto statusUpdate = new FriendsStatusUpdateDto("accepted");
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return friendsRetrofitService.acceptFriend(token, from, to, statusUpdate);
    }

    public Observable<Response<FriendDto>> deleteFriend(String from, String to) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return friendsRetrofitService.deleteFriend(token, from, to);
    }

    public interface FriendsRetrofitService {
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




















