package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.util.CardAction;

public class KnightCardService implements CardAction {
    @Override
    public void execute() {
        System.out.println("Ritter Card");
    }
}
