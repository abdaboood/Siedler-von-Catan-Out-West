package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;

import javax.inject.Inject;
import javax.inject.Provider;

public class CardActionFactoryService {

    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public TokenStorage tokenStorage;
    @Inject
    public RoadBuildingCardService roadBuildingCardService;
    @Inject
    public YearOfPlentyCardService yearOfPlentyCardService;
    @Inject
    public MonopolyCardService monopolyCardService;
    @Inject
    Provider<KnightCardService> knightCardServiceProvider;
    @Inject
    public WinnerPointsCardService winnerPointsCardService;

    @Inject
    public CardActionFactoryService() {}

    public CardAction getDevCard(String cardType) {
        return switch (cardType) {
            case "road-building" -> roadBuildingCardService;
            case "year-of-plenty" -> yearOfPlentyCardService;
            case "monopoly" -> monopolyCardService;
            case "knight" -> {
                KnightCardService service = knightCardServiceProvider.get();
                yield service;
            }
            case "victory-point" -> winnerPointsCardService;
            default -> null;
        };

    }
}
