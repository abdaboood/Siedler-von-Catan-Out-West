package de.uniks.stp25.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;

public class GameService {

    PioneersApiService pioneersApiService;
    String host = "";

    @Inject
    public GameService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }

    int minLength = 1;
    int maxLength = 32;

    private PublishSubject<String> createGameErrorObserver = PublishSubject.create();

    public void createGame(String name, String password) {
        boolean min = name.length() >= minLength;
        boolean max = name.length() <= maxLength;

        if (!name.isEmpty() && !password.isEmpty() && min && max) {
            pioneersApiService.createGame(name, password).subscribe(response -> {
                if (response.isSuccessful()) {
                    host = response.body().owner();
                    createGameErrorObserver.onNext("Game created successfully");
                } else {
                    //in case of a failure broadcast the servers error message
                    String errorMessage = response.errorBody().string();
                    JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    createGameErrorObserver.onNext(message);
                }
            });

        } else {
            //error messages
            if (name.length() < minLength) {
                createGameErrorObserver.onNext("Game name has to be at least " + minLength + " characters");
            }
            if (name.length() > maxLength) {
                createGameErrorObserver.onNext("Game name has to be less than " + maxLength + " characters");
            }
            if (name.isEmpty()) {
                createGameErrorObserver.onNext("Game name cannot be empty");
            }
            if (password.isEmpty()) {
                createGameErrorObserver.onNext("Game password cannot be empty");
            }
        }
    }

    public PublishSubject<String> getCreateGameErrorObserver() {
        return createGameErrorObserver;
    }

    public String getHost() {
        return host;
    }


}
