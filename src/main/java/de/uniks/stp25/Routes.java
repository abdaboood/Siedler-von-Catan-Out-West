package de.uniks.stp25;

import de.uniks.stp25.controller.MainScreenController;
import org.fulib.fx.annotation.Route;

import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;

@Singleton
public class Routes {
    @Route("login")
    @Inject
    Provider<MainScreenController> mainScreen;

    @Inject
    public Routes() {
    }

}
