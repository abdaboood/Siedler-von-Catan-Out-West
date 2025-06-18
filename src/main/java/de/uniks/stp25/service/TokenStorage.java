package de.uniks.stp25.service;

import de.uniks.stp25.Main;
import de.uniks.stp25.component.GroupMemberList;
import de.uniks.stp25.hex.record.HexSidePair;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.prefs.Preferences;

@Singleton
public class TokenStorage {
    private final Preferences prefs = Preferences.userNodeForPackage(Main.class);
    private String accessToken;
    private String userId;
    private String avatar;
    private String color;
    private GroupMemberList groupMemberList;
    private HexSidePair lastClickedLocation;

    @Inject
    public TokenStorage() {
    }

    //------------------RefreshToken------------------//
    public String loadRefreshToken() {
        return prefs.get("refreshToken", null);
    }

    public void saveRefreshToken(String token) {
        prefs.put("refreshToken", token);
    }

    public void removeRefreshToken() {
        prefs.remove("refreshToken");
    }

    //------------------AccessToken------------------//
    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public GroupMemberList getGroupMemberList() {
        return groupMemberList;
    }

    public void setGroupMemberList(GroupMemberList groupMemberList) {
        this.groupMemberList = groupMemberList;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public void setLastClickedLocation(HexSidePair lastClickedLocation) {
        this.lastClickedLocation = lastClickedLocation;
    }
    public HexSidePair getLastClickedLocation() {
        return lastClickedLocation;
    }

}
