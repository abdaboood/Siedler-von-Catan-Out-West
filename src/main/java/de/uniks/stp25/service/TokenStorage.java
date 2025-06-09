package de.uniks.stp25.service;

import de.uniks.stp25.Main;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.prefs.Preferences;

@Singleton
public class TokenStorage {
    private final Preferences prefs = Preferences.userNodeForPackage(Main.class);
    private String accessToken;
    private String userId;
    private String avatar;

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

}
