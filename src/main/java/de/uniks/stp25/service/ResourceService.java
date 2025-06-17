package de.uniks.stp25.service;

import de.uniks.stp25.Main;
import javafx.scene.image.Image;

import java.util.List;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

public class ResourceService {

    public static Image loadUser() {
        return new Image(USER_PATH, true);
    }

    public static Image loadReady() {
        return new Image(READY_PATH, true);
    }

    public static Image loadPlayerAvatar(String avatar) {
        if (Objects.equals(avatar, "1")) {
            return new Image(B_PATH, true);
        } else if (Objects.equals(avatar, "2")) {
            return new Image(F_PATH, true);
        } else if (Objects.equals(avatar, "3")) {
            return new Image(L_PATH, true);
        } else if (Objects.equals(avatar, "4")) {
            return new Image(R_PATH, true);
        } else if (Objects.equals(avatar, "5")) {
            return new Image(U_ICON, true);
        } else if (Objects.equals(avatar, "0")) {
            return new Image(QUESTION_PATH, true);
        }
        return new Image(QUESTION_PATH, true);
    }

    public static List<Image> loadDice(int roll) {
        switch (roll) {
            case 2:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()));
            case 3:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_one.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
            case 4:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()));
            case 5:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_two.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
            case 6:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()));
            case 7:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_three.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
            case 8:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()));
            case 9:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_four.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
            case 10:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()));
            case 11:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_five.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()));
            case 12:
                return List.of(new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()),
                        new Image(Objects.requireNonNull(Main.class.getResource("icons/inGame/dice/dice_six.png")).toExternalForm()));
            default:
                return null;
        }
    }
}
