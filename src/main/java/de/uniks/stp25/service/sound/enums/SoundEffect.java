package de.uniks.stp25.service.sound.enums;

public enum SoundEffect {
    // WelcomeScreen
    LOGIN_SIGNUP("ui/login_signup.mp3"),

    // AuthScreen
    RETURN("ui/return_click.mp3"),
    LOGOUT("ui/logout_click.mp3"),
    // MainScreen
    CREATE_GAME("ui/create_game.mp3"),
    JOIN_GAME("ui/join_game.mp3"),
    // LobbyScreen
    START_GAME("ui/start_game.mp3"),
    KICK_MEMBER("ui/kick_member.mp3"),
    LEAVE("ui/leave.mp3"),
    // InGame
    DICE_ROLL("ui/dice_roll.mp3"),
    BUILD_PLACE("ui/build_place.mp3"),
    ROBBER_ACTIVATE("ui/robber_activate.mp3"),
    SKIP_ACTION("ui/skip_action.mp3"),
    // Bonus
    TIMER("ui/timer.mp3"),

    // Message Sound Effects
    SEND_MESSAGE("ui/send_message.mp3"),
    DELETE_MESSAGE("ui/delete_message.mp3"),
    SEND_MESSAGE_LOBBY("ui/send_message_lobby.mp3"),
    RECEIVE_MESSAGE("ui/receive_message.mp3");

    private final String filename;

    SoundEffect(String filename) {
        this.filename = filename;
    }

    public String getFilename() {
        return filename;
    }
}
