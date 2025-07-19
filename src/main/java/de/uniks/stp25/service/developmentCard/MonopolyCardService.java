package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.util.CardAction;

public class MonopolyCardService implements CardAction {
    @Override
    public void execute() {
        System.out.println("Monopoly Card Action");
    }
}
