package de.uniks.stp25;

import de.uniks.stp25.component.AvatarCardComponent;
import de.uniks.stp25.component.AvatarSelectorController;
import de.uniks.stp25.controller.*;
import org.fulib.fx.annotation.Route;

import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;

@Singleton
public class Routes {
    @Route("welcomeScreen")
    @Inject
    Provider<WelcomeScreenController> welcomeController;

    @Route("authScreen")
    @Inject
    Provider<AuthScreenController> authScreenController;

    @Route("mainScreen")
    @Inject
    Provider<MainScreenController> mainScreenController;

    @Route("lobbyScreen")
    @Inject
    Provider<LobbyScreenController> lobbyScreenController;

    @Route("inGameScreen")
    @Inject
    Provider<InGameScreenController> inGameScreenController;

    @Route("avatarSelector")
    @Inject
    Provider<AvatarSelectorController> avatarSelectorController;

    @Route("avatarCard")
    @Inject
    public Provider<AvatarCardComponent> avatarCardComponent;

    @Route("gameOverScreen")
    @Inject
    Provider<GameOverScreenController> gameOverScreenController;


    @Inject
    public Routes() {
    }

}
