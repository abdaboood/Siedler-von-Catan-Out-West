package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateGroupDto;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

public class GroupsApi {
    private final TokenStorage tokenStorage;
    private final GroupsRetrofitService groupsRetrofitService;

    @Inject
    public GroupsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.groupsRetrofitService = retrofit.create(GroupsRetrofitService.class);
    }

    public Observable<List<Group>> getGroupsWithMember(String userId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        String queryParam = String.join(",", tokenStorage.getUserId(), userId);
        return groupsRetrofitService.getAllGroups(token, queryParam);
    }
    public Observable<Group> createGroup(String name, List<String> members) {
        CreateGroupDto newGroup = new CreateGroupDto(name, members);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.createGroup(token, newGroup);
    }

    interface GroupsRetrofitService {
        @POST("/api/v2/groups")
        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);

        @GET("/api/v2/groups")
        Observable<List<Group>> getAllGroups(@Header("Authorization") String accessToken, @Query("members") String members);

    }
}
