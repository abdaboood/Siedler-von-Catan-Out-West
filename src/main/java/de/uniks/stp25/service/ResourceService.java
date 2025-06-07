package de.uniks.stp25.service;

import javafx.scene.image.Image;

import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

public class ResourceService {

    public static Image loadUser(){
        return new Image(USER_PATH, true);
    }
    public static Image loadReady(){
        return new Image(READY_PATH, true);
    }

    public static Image loadPlayerAvatar(String avatar) {
        if(Objects.equals(avatar, "1")) {
            return new Image(B_PATH,true);
        }
        else if(Objects.equals(avatar, "2")) {
            return new Image(F_PATH, true);
        }
        else if(Objects.equals(avatar, "3")) {
            return new Image(L_PATH, true);
        }
        else if(Objects.equals(avatar, "4")) {
            return new Image(R_PATH, true);
        }
        else if (Objects.equals(avatar, "5")) {
            return new Image(U_ICON, true);
        }
        else if (Objects.equals(avatar, "0")) {
            return new Image(QUESTION_PATH, true);
        }
        return new Image(QUESTION_PATH, true);
    }
}

