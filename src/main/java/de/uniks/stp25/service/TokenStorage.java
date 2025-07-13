package de.uniks.stp25.service;

import de.uniks.stp25.Main;
import de.uniks.stp25.component.GroupMemberList;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.storage.UserSettings;
import javafx.scene.control.Label;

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
    private String gameId;
    private String buildingType;
    private Label errorMessage;
    private PersistenceService persistenceService;
    private UserSettings userSettings;

    @Inject
    public TokenStorage() {
    }

    public String getGameId() {
        return gameId;
    }
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public void setBuildingType(String buildingType) {
        this.buildingType = buildingType;
    }
    public String getBuildingType() {
        return buildingType;
    }

    public  void setErrorMessage(Label errorMessage) {
        this.errorMessage = errorMessage;
    }
    public Label getErrorMessage() {
        return errorMessage;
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

    public String getAuthorization(){
        return "Bearer" + accessToken;
    }

    public void setUserId(String userId) {
        this.userId = userId;
        // When User logs in creates userSettings and PersistenceService for this User
        persistenceService = new PersistenceService(userId);
        userSettings = persistenceService.loadUserSettings();
    }

    public PersistenceService getPersistenceService(){
        if (persistenceService != null) {
            return persistenceService;
        } else {
            throw new RuntimeException("You can not access the persistenceService without a specific user");
        }
    }

    public UserSettings getUserSettings() {
        if (userSettings != null) {
            return userSettings;
        } else {
            throw new RuntimeException("You can not access the userSettings without a specific user");
        }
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
