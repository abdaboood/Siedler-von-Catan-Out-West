package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateGroupDto;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.GROUPS_URL;

public class GroupsApi {
    private final TokenStorage tokenStorage;
    private final GroupsRetrofitService groupsRetrofitService;

    @Inject
    public GroupsApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.groupsRetrofitService = retrofit.create(GroupsRetrofitService.class);
    }

    public Observable<List<Group>> getGroupsWithMember(String userId) {
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        String queryParam = String.join(",", tokenStorage.getUserId(), userId);
        return groupsRetrofitService.getAllGroups(token, queryParam);
    }

    public Observable<Group> createGroup(String name, List<String> members) {
        CreateGroupDto newGroup = new CreateGroupDto(name, members);
        String token;
        if(tokenStorage.getAccessToken().equals("Bearer authToken")) {
            token = tokenStorage.getAccessToken();
        }else {
            token = "Bearer " + tokenStorage.getAccessToken();
        }
        return groupsRetrofitService.createGroup(token, newGroup);
    }

   public interface GroupsRetrofitService {
        @POST(GROUPS_URL)
        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);

        @GET(GROUPS_URL)
        Observable<List<Group>> getAllGroups(@Header("Authorization") String accessToken, @Query("members") String members);

    }
}
