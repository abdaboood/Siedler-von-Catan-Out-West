package de.uniks.stp25.service.developmentCard;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

public class MonopolyCardService implements CardAction {

    @Inject
    public PioneersApi pioneersApi;
    @Inject
    public TokenStorage tokenStorage;
    private final CompositeDisposable disposables = new CompositeDisposable();
    public final PublishSubject<String> moveErrorObserver = PublishSubject.create();


    @Inject
    public MonopolyCardService() {
    }

    @Override
    public PublishSubject<String> getErrorObserver() {
        return null;
    }

    @Override
    public void execute() {
        Disposable sub = pioneersApi.postMove(tokenStorage.getGameId(), "build", null, null, null, null, "monopoly").subscribe(response -> {
            if (response.isSuccessful()) {
                System.out.println("monopoly card posted!");
            } else {
                String errorMessage;
                try {
                    errorMessage = Objects.requireNonNull(response.errorBody()).string();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                String message = error.get("message").getAsString();
                System.out.println(message);
            }
        });
        disposables.add(sub);

        System.out.println("Monopoly Card Action");
    }

}
