package de.uniks.stp25.service;


import de.uniks.stp25.api.PioneersApiService;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;

public class GameService {

    PioneersApiService pioneersApiService;

    @Inject
    public GameService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }

    //----------------------------------------createGame----------------------------------------//
    int maxLength = 32;
    private final PublishSubject<String> createGamePasswordErrorObserver = PublishSubject.create();
    private final PublishSubject<String> createGameUsernameErrorObserver = PublishSubject.create();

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
