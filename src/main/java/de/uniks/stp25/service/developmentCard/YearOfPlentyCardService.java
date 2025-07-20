package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;

public class YearOfPlentyCardService implements CardAction {

    public final PublishSubject<String> moveErrorObserver = PublishSubject.create();

    @Inject
    public YearOfPlentyCardService() {}


    @Override
    public PublishSubject<String> getErrorObserver() {
        return null;
    }

    @Override
    public void execute() {
        System.out.println("Year of Plenty Card");
    }

}
