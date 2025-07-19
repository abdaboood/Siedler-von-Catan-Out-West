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
        return switch (cardType) {
            case "road-building" -> new RoadBuildingCardService();
            case "year-of-plenty" -> new YearOfPlentyCardService();
            case "monopoly" -> new MonopolyCardService();
            case "knight" -> new KnightCardService();
            case "victory-point" -> new WinnerPointsCardService();
            default -> null;
        };

    }
}
