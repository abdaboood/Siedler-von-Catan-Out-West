package de.uniks.stp25.util;

import javafx.scene.image.Image;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.awt.*;
import java.util.Objects;

public class Constants {

    /// VISUALS
    public static final String B_PATH = "https://i.ibb.co/4ZCKZp8f/black-hair-woman.jpg";
    public static final String F_PATH = "https://i.ibb.co/BH2Dx9Vw/fat-gun.jpg";
    public static final String L_PATH = "https://i.ibb.co/fGvQ9q8P/lara-croft.jpg";
    public static final String R_PATH = "https://i.ibb.co/4RdssC0Q/red-hair-woman.jpg";
    public static final String U_ICON = "https://i.ibb.co/spSLFXzH/ugly-guy.jpg";
    public static final String QUESTION_PATH = "https://i.ibb.co/PZnSZpXN/question.png";

    public static final String BRICK_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/resources/brick.png";
    public static final String BRICK_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/resources/brick.png";
    public static final String LUMBER_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/resources/lumber.png";
    public static final String LUMBER_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/resources/lumber.png";
    public static final String ORE_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/resources/ore.png";
    public static final String ORE_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/resources/ore.png";
    public static final String GRAIN_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/resources/grain.png";
    public static final String GRAIN_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/resources/grain.png";
    public static final String WOOL_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/resources/wool.png";
    public static final String WOOL_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/resources/wool.png";
    public static final String BANK_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/buildings/city.png";
    public static final String BANK_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/buildings/city.png";
    public static final String BAR_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/buildings/settlement.png";
    public static final String BAR_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/buildings/settlement.png";
    public static final String TRACK_2D_PATH = "/de/uniks/stp25/icons/inGame/twoD/buildings/road.png";
    public static final String TRACK_3D_PATH = "/de/uniks/stp25/icons/inGame/threeD/buildings/road.png";

    public static final String USER_PATH = "https://i.ibb.co/Pv3tY3cy/User.png";
    public static final String READY_PATH = "https://i.ibb.co/JjCBrLRL/Ready.png";


    /// API -> RETROFIT & WEBSOCKET
    public static final String ONLINE = "online";
    public static final String OFFLINE = "offline";
    public static final String LOGIN_SUCCESSFUL = "Login successfully";

    public static final String BASE_API_URL = "https://pioneers.uniks.de/api/v4/";
    // Authentication
    public static final String LOGIN_URL = "auth/login";
    public static final String REFRESH_URL = "auth/refresh";
    // GameMembers
    public static final String MEMBERS_URL = "games/{gameId}/members";
    public static final String MEMBER_PATCH_DELETE_URL = "games/{gameId}/members/{userId}";
    // Games
    public static final String GAMES_URL = "games";
    public static final String GAME_PATCH_DELETE_URL = "games/{id}";
    // Friends
    public static final String USERS_FRIENDS_URL = "users/{from}/friends";
    public static final String USERS_FRIENDS_WITH_TO_URL = "users/{from}/friends/{to}";
    // Groups
    public static final String GROUPS_URL = "groups";
    public static final String DELETE_GROUP_MEMBER = GROUPS_URL + "/{id}/members/{memberId}";
    // Messages
    public static final String MESSAGES_URL = "{namespace}/{parent}/messages";
    public static final String MESSAGES_DELETE_URL = "{namespace}/{parent}/messages/{id}";
    // Pioneers
    public static final String PIONEERS_MOVES = "games/{gameId}/moves";
    public static final String PIONEERS_MOVE_BY_ID = "games/{gameId}/moves/{moveId}";
    public static final String PIONEERS_MAP = "games/{gameId}/map";
    public static final String PIONEERS_PLAYERS = "games/{gameId}/players";
    public static final String PIONEERS_PLAYERS_BY_ID = "games/{gameId}/players/{userId}";
    public static final String PIONEERS_STATE = "games/{gameId}/state";
    public static final String PIONEERS_BUILDING = "games/{gameId}/buildings/{buildingId}";
    public static final String PIONEERS_BUILDINGS = "games/{gameId}/buildings";
    public static final String PIONEERS_MOVE = "games/{gameId}/moves";
    public static final String PIONEERS_SPECIFIC_MOVE = "games/{gameId}/moves/{moveId}";
    //Achievements
    public static final String ACHIEVEMENTS = "achievements";
    public static final String ACHIEVEMENTS_ID = "achievements/{id}";
    public static final String ACHIEVEMENTS_USER = "users/{userId}/achievements";
    public static final String ACHIEVEMENTS_ID_USER_ID = "users/{userId}/achievements/{id}";
    // Users
    public static final String USERS_URL = "users";
    public static final String PATCH_URL = "users/{id}";
    // MapTemplates
    public static final String MAP_TEMPLATE = "maps";
    public static final String MAP_TEMPLATE_BY_ID = "maps/{id}";
    // MapVotes
    public static final String VOTES_BY_USER_ID = "users/{userId}/votes";
    public static final String VOTES_BY_MAP_ID = "maps/{mapId}/votes";
    public static final String VOTES_BY_MAP_AND_USER_ID = "maps/{mapId}/votes/{userId}";
    // 2D 3D
    public static final Image _2D_ACTIVE_ICON = new Image("/de/uniks/stp25/icons/inGame/inGamePics/2D_3D_ViewButtons/2DButtonActive.png");
    public static final Image _2D_INACTIVE_ICON = new Image("/de/uniks/stp25/icons/inGame/inGamePics/2D_3D_ViewButtons/2DButtonDeactivated.png");
    public static final Image _3D_ACTIVE_ICON = new Image("/de/uniks/stp25/icons/inGame/inGamePics/2D_3D_ViewButtons/3DButtonActive.png");
    public static final Image _3D_INACTIVE_ICON = new Image("/de/uniks/stp25/icons/inGame/inGamePics/2D_3D_ViewButtons/3DButtonDeactivated.png");

    /// MUSIC
    // TrackFiles
    public static final String TRACK_1 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/country-whistle-western-hopeful-loop-307236.mp3")).toExternalForm();
    public static final String TRACK_2 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/epitaph-for-an-outlawsolo-guitar-314350.mp3")).toExternalForm();
    public static final String TRACK_3 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/the-russian-gunfighter-western-movie-instrumental-286601.mp3")).toExternalForm();
    public static final String TRACK_4 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/western-rock-252363.mp3")).toExternalForm();
    // music icons
    public static Image MUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/mute.png")).toString());
    public static Image UNMUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/unMute.png")).toString());
    public static Image PLAY_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/playTrack.png")).toString());
    public static Image PAUSE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/stopTrack.png")).toString());
    // icons
    public static Image LOGO_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/BlackFoot.png")).toString());
    // background
    public static Image LOBBY_SCREEN_BACKGROUND = new Image(Objects.requireNonNull(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/lobbyBackground.png")).toString()));
    public static Image MAIN_SCREEN_BACKGROUND = new Image(Objects.requireNonNull(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/mainBackground.png")).toString()));
    private static MediaPlayer backgroundVideo;
    private static Image backgroundImage;

    public static MediaPlayer getBackgroundVideo() {
        if (backgroundVideo == null && !isRunningInCI()) {
            try {
                String mediaUrl = String.valueOf(Constants.class.getResource("/de/uniks/stp25/icons/bb.mp4"));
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
        return "true".equals(System.getenv("CI")) || GraphicsEnvironment.isHeadless();
    }


}
