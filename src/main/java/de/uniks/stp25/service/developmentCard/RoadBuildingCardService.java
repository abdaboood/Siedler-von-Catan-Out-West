package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;

import javax.inject.Inject;

public class RoadBuildingCardService implements CardAction {

    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public TokenStorage tokenStorage;

    @Override
    public void execute() {
        //pioneersApi.postMoveV4(tokenStorage.getGameId(), "build-road" )
        System.out.println("building road");
    }
}
