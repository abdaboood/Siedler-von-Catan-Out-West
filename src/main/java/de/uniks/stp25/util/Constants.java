package de.uniks.stp25.util;

import javafx.scene.image.Image;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Objects;

public class Constants {

    /// VISUALS
    public static final String B_PATH = "https://i.ibb.co/4ZCKZp8f/black-hair-woman.jpg";
    public static final String F_PATH = "https://i.ibb.co/BH2Dx9Vw/fat-gun.jpg";
    public static final String L_PATH = "https://i.ibb.co/fGvQ9q8P/lara-croft.jpg";
    public static final String R_PATH = "https://i.ibb.co/4RdssC0Q/red-hair-woman.jpg";
    public static final String U_ICON = "https://i.ibb.co/spSLFXzH/ugly-guy.jpg";
    public static final String QUESTION_PATH = "https://i.ibb.co/PZnSZpXN/question.png";

    public static final String USER_PATH = "https://i.ibb.co/Pv3tY3cy/User.png";
    public static final String READY_PATH = "https://i.ibb.co/JjCBrLRL/Ready.png";
    /// API -> RETROFIT & WEBSOCKET
    public static final String ONLINE = "online";
    public static final String OFFLINE = "offline";
    public static final String LOGIN_SUCCESSFUL = "Login successfully";

    //TODO structure URLs more appropriately
    // General
    public static final String WS_URL = "wss://pioneers.uniks.de/ws/v2/events";
    public static final String BASE_API_URL = "https://pioneers.uniks.de/api/v2/";
    public static final String BASE_URL = "https://pioneers.uniks.de/api/v2/";
    // Authentication
    public static final String LOGIN_URL = "auth/login";
    public static final String REFRESH_URL = "auth/refresh";
    // GameMembers
    public static final String MEMBERS_URL = "games/{gameId}/members";
    public static final String MEMBER_PATCH_DELETE_URL = "games/{gameId}/members/{userId}";
    // Games
    public static final String GAMES_URL = "games";
    public static final String GAME_PATCH_DELETE_URL = "games/{gameId}";
    // Friends
    //TODO
    // Groups
    public static final String GROUPS_URL = "groups";
    // Messages
    public static final String MESSAGES_URL = "{namespace}/{parent}/messages";
    public static final String MESSAGES_DELETE_URL = "{namespace}/{parent}/messages/{id}";
    // Pioneers
    //TODO check validity of following constants
    public static final String USERS_FRIENDS_URL = "users/{from}/friends"; // Für GET
    public static final String USERS_FRIENDS_WITH_TO_URL = "users/{from}/friends/{to}"; // Für PUT, PATCH, DELETE
    // Users
    public static final String USERS_URL = "users";
    public static final String PATCH_URL = "users/{id}";
    /// MUSIC
    // TrackFiles
    public static final String TRACK_1 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/country-whistle-western-hopeful-loop-307236.mp3" )).toExternalForm();
    public static final String TRACK_2 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/epitaph-for-an-outlawsolo-guitar-314350.mp3" )).toExternalForm();
    public static final String TRACK_3 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/the-russian-gunfighter-western-movie-instrumental-286601.mp3" )).toExternalForm();
    public static final String TRACK_4 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/western-rock-252363.mp3" )).toExternalForm();
    // music icons
    public static Image MUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/mute.png" )).toString());
    public static Image UNMUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/unMute.png" )).toString());
    public static Image PLAY_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/playTrack.png" )).toString());
    public static Image PAUSE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/stopTrack.png" )).toString());
    private static Image backgroundImage;
    private static MediaPlayer backgroundVideo;

    public static Image getBackgroundImage() {
        if (backgroundImage == null && !isRunningInCI()) {
            try {
                backgroundImage = new Image(new FileInputStream("src/main/resources/de/uniks/stp25/icons/background.jpg" ),
                        1600, 800, false, true);
            } catch (FileNotFoundException e) {
                // Fallback für Tests
            }
        }
        return backgroundImage;
    }

    public static MediaPlayer getBackgroundVideo() {
        if (backgroundVideo == null && !isRunningInCI()) {
            try {
                String mediaUrl = String.valueOf(Constants.class.getResource("/de/uniks/stp25/icons/bb.mp4" ));
                if (mediaUrl != null) {
                    backgroundVideo = new MediaPlayer(new Media(mediaUrl));
                    backgroundVideo.setCycleCount(MediaPlayer.INDEFINITE);
                    backgroundVideo.setAutoPlay(true);
                    backgroundVideo.setMute(true);
                }
            } catch (Exception e) {
                // Fallback für Tests
            }
        }
        return backgroundVideo;
    }

    public static boolean isRunningInCI() {
        return "true".equals(System.getenv("CI" ));
    }


}

