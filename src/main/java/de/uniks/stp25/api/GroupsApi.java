package de.uniks.stp25.api;

import de.uniks.stp25.api.dto.CreateGroupDto;
import de.uniks.stp25.api.dto.Group;
import de.uniks.stp25.api.dto.UpdateGroupDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Retrofit;
import retrofit2.http.*;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.util.Constants.DELETE_GROUP_MEMBER;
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
        String token = "Bearer " + tokenStorage.getAccessToken();
        String queryParam = String.join(",", tokenStorage.getUserId(), userId);
        return groupsRetrofitService.getAllGroups(token, queryParam);
    }

    public Observable<List<Group>> getGroupsWithMember(List<String> members) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        String queryParam = String.join(",", members);
        return groupsRetrofitService.getAllGroups(token, queryParam);
    }


    public Observable<Group> createGroup(String name, List<String> members) {
        CreateGroupDto newGroup = new CreateGroupDto(name, members);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.createGroup(token, newGroup);
    }

    public Observable<Group> updateGroup(Group group, List<String> members) {
        UpdateGroupDto updateGroup = new UpdateGroupDto(group.name(), members);
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.patchGroup(token, group._id(), updateGroup);
    }

    public Observable<Group> deleteGroupMember(Group group, String memberId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.deleteGroupMember(token, group._id(), memberId);
    }

    public Observable<Group> getGroup(String groupId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.getGroup(token, groupId);
    }

    public Observable<Group> deleteGroup(String groupId) {
        String token = "Bearer " + tokenStorage.getAccessToken();
        return groupsRetrofitService.deleteGroup(token, groupId);
    }

    interface GroupsRetrofitService {
        @POST(GROUPS_URL)
        Observable<Group> createGroup(@Header("Authorization") String accessToken, @Body CreateGroupDto group);

        @GET(GROUPS_URL)
        Observable<List<Group>> getAllGroups(@Header("Authorization") String accessToken, @Query("members") String members);

        @PATCH(GROUPS_URL + "/{id}")
        Observable<Group> patchGroup(@Header("Authorization") String accessToken, @Path("id") String id, @Body UpdateGroupDto group);

        @GET(GROUPS_URL + "/{id}")
        Observable<Group> getGroup(@Header("Authorization") String accessToken, @Path("id") String id);

        @DELETE(GROUPS_URL + "/{id}")
        Observable<Group> deleteGroup (@Header("Authorization") String accessToken, @Path("id") String id);

        @DELETE(DELETE_GROUP_MEMBER)
        Observable<Group> deleteGroupMember(@Header("Authorization") String accessToken, @Path("id") String id, @Path("memberId") String membersId);
    }
}
