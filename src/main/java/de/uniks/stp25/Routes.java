package de.uniks.stp25;

import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.controller.LobbyScreenController;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.controller.WelcomeScreenController;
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

    @Inject
    public Routes() {
    }

}

