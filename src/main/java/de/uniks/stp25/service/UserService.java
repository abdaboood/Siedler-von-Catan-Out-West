package de.uniks.stp25.service;


import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UserDto;
import de.uniks.stp25.model.User;
import io.reactivex.rxjava3.core.Observable;

import javax.inject.Inject;

public class UserService {

    @Inject
    PioneersApiService pioneersApiService;

    @Inject
    UserService(){};

    public Observable<User> signup(String username, String password) {
        return pioneersApiService.createUser(new UserDto(username, password));
    }
}
