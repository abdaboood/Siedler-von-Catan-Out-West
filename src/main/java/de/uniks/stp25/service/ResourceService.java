package de.uniks.stp25.service;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.util.Objects;
import static de.uniks.stp25.util.Constants.*;

public class ResourceService {

    public static Image loadPlayerAvatar(String avatar) {
        if(Objects.equals(avatar, "1")) {
            return loadImage(B_PATH);
        }
        else if(Objects.equals(avatar, "2")) {
            return loadImage(F_PATH);
        }
        else if(Objects.equals(avatar, "3")) {
            return loadImage(L_PATH);
        }
        else if(Objects.equals(avatar, "4")) {
            return loadImage(R_PATH);
        }
        else if (Objects.equals(avatar, "5")) {
            return loadImage(U_ICON);
        }
        else if (Objects.equals(avatar, "0")) {
            return loadImage(QUESTION_PATH);
        }
        else if (Objects.equals(avatar, "6")) {
            return loadImage("/de/uniks/stp25/icons/background.jpg");
        }
        return loadImage(QUESTION_PATH);
    }

    private static Image loadImage(String image) {
        InputStream inputStream = ResourceService.class.getResourceAsStream(image);
        assert inputStream != null;
        return new Image(inputStream);
    }
}
