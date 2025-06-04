package de.uniks.stp25.util;

import javafx.scene.image.Image;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Objects;

public class Constants {
    public static final String B_PATH = "https://i.ibb.co/4ZCKZp8f/black-hair-woman.jpg";
    public static final String F_PATH = "https://i.ibb.co/BH2Dx9Vw/fat-gun.jpg";
    public static final String L_PATH = "https://i.ibb.co/fGvQ9q8P/lara-croft.jpg";
    public static final String R_PATH = "https://i.ibb.co/4RdssC0Q/red-hair-woman.jpg";
    public static final String U_ICON = "https://i.ibb.co/spSLFXzH/ugly-guy.jpg";
    public static final String QUESTION_PATH = "https://i.ibb.co/PZnSZpXN/question.png";

    public static final String USER_PATH = "https://i.ibb.co/Pv3tY3cy/User.png";
    public static final String READY_PATH = "https://i.ibb.co/JjCBrLRL/Ready.png";

    public static Image BACKGROUND_IMAGE;
    public static MediaPlayer BACKGROUND_VIDEO;

    static {
        try {
            BACKGROUND_IMAGE = new Image(new FileInputStream("src/main/resources/de/uniks/stp25/icons/background.jpg"),
                    1600, 800,
                    false,
                    true
            );
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    static {
        try {
             String mediaUrl = String.valueOf(Constants.class.getResource("/de/uniks/stp25/icons/bb.mp4"));
            if (mediaUrl == null) {
                throw new RuntimeException("Video not found!");
            }
            Media media = new Media(mediaUrl);
            BACKGROUND_VIDEO = new MediaPlayer(media);
            BACKGROUND_VIDEO.setCycleCount(MediaPlayer.INDEFINITE); // 🔁 endlos
            BACKGROUND_VIDEO.setAutoPlay(true); // ▶️ automatisch starten
            BACKGROUND_VIDEO.setMute(true); // 🔇 falls nur visuell
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    //    // music icons
    public static Image MUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/mute.png")).toString());
    public static Image UNMUTE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/unMute.png")).toString());
    public static Image PLAY_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/playTrack.png")).toString());
    public static Image PAUSE_ICON = new Image(Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/icons/stopTrack.png")).toString());


    public static final String WS_URL = "wss://pioneers.uniks.de/ws/v2/events";
    public static final String BASE_API_URL = "https://pioneers.uniks.de/api/v2/#/";

    //PioneersApiService Retrofit
    public static final String BASE_URL = "https://pioneers.uniks.de/api/v2/";
    public static final String USERS_URL = "users";
    public static final String LOGIN_URL = "auth/login";
    public static final String REFRESH_URL = "auth/refresh";
    public static final String GAMES_URL = "games";
    public static final String PATCH_URL = "users/{id}";
    public static final String MEMBERS_URL = "games/{gameId}/members";
    public static final String MEMBER_PATCH_DELETE_URL = "games/{gameId}/members/{userId}";

    public static final String LOGIN_SUCCESSFUL = "Login successfully";
    public static final String ONLINE = "online";
    public static final String OFFLINE = "offline";

    // TrackFiles
    public static final String TRACK_1 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/country-whistle-western-hopeful-loop-307236.mp3")).toExternalForm();
    public static final String TRACK_2 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/epitaph-for-an-outlawsolo-guitar-314350.mp3")).toExternalForm();
    public static final String TRACK_3 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/the-russian-gunfighter-western-movie-instrumental-286601.mp3")).toExternalForm();
    public static final String TRACK_4 = Objects.requireNonNull(Constants.class.getResource("/de/uniks/stp25/music/western-rock-252363.mp3")).toExternalForm();
}
