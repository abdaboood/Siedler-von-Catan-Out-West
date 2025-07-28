package de.uniks.stp25.service.developmentCard;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.subjects.PublishSubject;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

public class WinnerPointsCardService implements CardAction {

    @Inject
    Subscriber subscriber;

    @Inject
    PioneersApi pioneersApi;

    @Inject
    TokenStorage tokenStorage;

    private final PublishSubject<String> moveErrorObserver = PublishSubject.create();

    @Inject
    public WinnerPointsCardService() {}

    @Override
    public PublishSubject<String> getErrorObserver() {
        return moveErrorObserver;
    }

    @Override
    public void execute() {
        subscriber.subscribe(
                pioneersApi.postMove(
                        tokenStorage.getGameId(),
                        "build",
                        null,
                        null,
                        null,
                        null,
                        "victory-point"
                ),
                response -> {
                    if (response.isSuccessful()) {
                        moveErrorObserver.onNext("");
                    } else {
                        moveErrorObserver.onNext("Failed to reveal victory point card.");
                    }
                },
                throwable -> {
                    moveErrorObserver.onNext("Network or server error while revealing the card.");
                }
        );
    }
}

