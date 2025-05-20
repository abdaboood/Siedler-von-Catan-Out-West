package de.uniks.stp25.util;

import javafx.scene.image.Image;

import java.io.FileInputStream;
import java.io.FileNotFoundException;

public class Constants {
    public static final String WS_URL = "wss://pioneers.uniks.de/ws/v1/events";
    public static final String BASE_API_URL = "https://pioneers.uniks.de/api/v1/#/";
    public static final String B_PATH = "/de/uniks/stp25/icons/black hair woman.jpg";
    public static final String F_PATH = "/de/uniks/stp25/icons/fat gun.jpg";
    public static final String L_PATH = "/de/uniks/stp25/icons/lara croft.jpg";
    public static final String R_PATH = "/de/uniks/stp25/icons/red hair woman.jpg";
    public static final String U_ICON = "/de/uniks/stp25/icons/ugly guy.jpg";
    public static final String QUESTION_PATH = "/de/uniks/stp25/i/question.png";

    public static Image BACKGROUND_IMAGE;

    static {
        try {
            BACKGROUND_IMAGE = new Image(new FileInputStream("src/main/resources/de/uniks/stp25/icons/background.jpg"),
                    1600, 800, // max width & height
                    false,      // keep ratio
                    true       // smooth scaling
            );
        } catch (FileNotFoundException e) {
            e.printStackTrace(); // oder logge es
        }
    }
}
