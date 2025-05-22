package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;

import javax.inject.Inject;

public class GameService {

    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;


}
