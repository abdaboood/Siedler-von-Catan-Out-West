package de.uniks.stp25.dagger;

import dagger.Component;
import de.uniks.stp25.controller.GameListController;

import javax.inject.Singleton;

@Singleton
@Component(modules = MainModule.class)
public interface MainComponent {
    void inject(GameListController gameListController);
}
