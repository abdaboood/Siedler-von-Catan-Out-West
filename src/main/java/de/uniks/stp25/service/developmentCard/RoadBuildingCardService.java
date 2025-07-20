package de.uniks.stp25.service.developmentCard;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.ResourceCountDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import org.fulib.fx.annotation.event.OnDestroy;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

public class RoadBuildingCardService implements CardAction {
    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public TokenStorage tokenStorage;

    private final CompositeDisposable disposables = new CompositeDisposable();
    private final PublishSubject<String> moveErrorObserver = PublishSubject.create();
    private String message;

    @Inject
    public RoadBuildingCardService() {
    }

    @Override
    public void execute() {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, null, null, "road-building").subscribe(response -> {
            if (response.isSuccessful()) {
                moveErrorObserver.onNext("");
            } else {
                String errorMessage;
                try {
                    errorMessage = Objects.requireNonNull(response.errorBody()).string();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                message = error.get("message").getAsString();
                moveErrorObserver.onNext(message);
            }
        });
        disposables.add(sub);
    }

    @Override
    public PublishSubject<String> getErrorObserver() {
        return moveErrorObserver;
    }

    @OnDestroy
    public void dispose() {
        disposables.dispose();
    }

}
