package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;

import javax.inject.Inject;

public class CardActionFactoryService {

    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public TokenStorage tokenStorage;

    public CardAction getDevCard(String cardType) {
        if (cardType.equals("road-building")) {
            return new RoadBuildingCardService();
        } else if (cardType.equals("year-of-plenty")) {
            return new YearOfPlentyCardService();
        } else if (cardType.equals("monopoly")) {
            return new MonopolyCardService();
        } else if (cardType.equals("knight")) {
            return new KnightCardService();
        } else if (cardType.equals("victory-point")) {
            return new WinnerPointsCardService();
        }

        return new WinnerPointsCardService();
    }
}
