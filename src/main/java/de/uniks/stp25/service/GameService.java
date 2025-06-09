package de.uniks.stp25.service;


import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class GameService {

    PioneersApiService pioneersApiService;
    private GameDto activeGame;

    @Inject
    public GameService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }

    public void setActiveGame(GameDto gameDto) {
        this.activeGame = gameDto;
    }

    public GameDto getActiveGame() {
        return activeGame;
    }

    //----------------------------------------createGame----------------------------------------//
    int maxLength = 32;
    private PublishSubject<String> createGamePasswordErrorObserver = PublishSubject.create();
    private PublishSubject<String> createGameUsernameErrorObserver = PublishSubject.create();

    public boolean isValid(String name, String password) {
        boolean max = name.length() <= maxLength;

        if (!name.isEmpty() && !password.isEmpty() && max) {
            return true;
        } else {
            //error messages
            if (name.length() > maxLength) {
                createGameUsernameErrorObserver.onNext("Game name has to be less than " + maxLength + " characters\n");
            }
            if (name.isEmpty()) {
                createGameUsernameErrorObserver.onNext("Game name cannot be empty\n");
            }
            if (password.isEmpty()) {
                createGamePasswordErrorObserver.onNext("Game password cannot be empty\n");
            }
            return false;
        }
    }

    public PublishSubject<String> getCreateGamePasswordErrorObserver() {
        return createGamePasswordErrorObserver;
    }

    public PublishSubject<String> getCreateGameUsernameErrorObserver() {
        return createGameUsernameErrorObserver;
    }


}

