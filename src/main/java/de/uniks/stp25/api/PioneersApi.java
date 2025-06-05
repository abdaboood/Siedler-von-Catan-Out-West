package de.uniks.stp25.api;

import de.uniks.stp25.service.TokenStorage;
import retrofit2.Retrofit;

import javax.inject.Inject;

public class PioneersApi {
    private final TokenStorage tokenStorage;
    private final PioneersRetrofitService pioneersRetrofitService;

    @Inject
    public PioneersApi(Retrofit retrofit, TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
        this.pioneersRetrofitService = retrofit.create(PioneersRetrofitService.class);
    }

    interface PioneersRetrofitService {
        //TODO
    }
    //TODo implement interface
}
