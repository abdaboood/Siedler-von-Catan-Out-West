package de.uniks.stp25.service.sound.enums;

public enum SoundEffect {
    // WelcomeScreen
    LOGIN("ui/login_click.mp3"),
    SIGNUP("ui/signup_click.wav"),
    // AuthScreen
    RETURN("ui/return_click.wav"),
    // MainScreen
    CREATE_GAME("ui/create_game.wav"),
    JOIN_GAME("ui/join_game.wav"),
    // LobbyScreen
    START_GAME("ui/start.wav"),
    KICK("ui/kick.wav"),
    LEAVE("ui/leave.wav"),
    // InGame
    DICE_ROLL("game/dice_roll.wav"),
    BUILD_PLACE("game/build_place.wav"),
    ROBBER_ACTIVATE("game/robber_activate.wav"),
    SKIP_ACTION("game/skip_action.wav"),
    // Bonus
    TIMER_END("bonus/timer_end.wav");

    private final String filename;

    SoundEffect(String filename) {
        this.filename = filename;
    }

    public String getFilename() {
        return filename;
    }
}
