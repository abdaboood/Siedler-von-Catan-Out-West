package de.uniks.stp25.service.developmentCard;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.component.DevelopmentCardsScreenComponent;
import de.uniks.stp25.component.RobberComponent;
import de.uniks.stp25.controller.InGameScreenController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.storage.UserSettings;
import de.uniks.stp25.util.CardAction;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.application.Platform;
import org.fulib.fx.controller.Subscriber;
import de.uniks.stp25.api.dto.DevelopmentCard;

import javax.inject.Inject;
import java.io.IOException;
import java.util.Objects;

public class KnightCardService implements CardAction {

    @Inject
    RobberComponent robberComponent;

    @Inject
    TokenStorage tokenStorage;

    @Inject
    Subscriber subscriber;

    @Inject
    PioneersApi pioneersApi;

    @Inject
    InGameScreenController inGameScreenController;
    @Inject
    UserSettings userSettings;

    private DevelopmentCard usedCard;

    private final PublishSubject<String> moveErrorObserver = PublishSubject.create();

    public void setUsedCard(DevelopmentCard card) {
        this.usedCard = card;
    }

    @Inject
    public KnightCardService() {}

    @Override
    public void execute() {
        userSettings.setKnightCardUsed(true);

        subscriber.subscribe(
                pioneersApi.postMove(
                        tokenStorage.getGameId(),
                        "build",
                        null,
                        null,
                        null,
                        null,
                        "knight"
                ),
                response -> {
                    if (response.isSuccessful()) {
                        moveErrorObserver.onNext("");
                        Platform.runLater(() -> {
                            DevelopmentCardsScreenComponent devComponent = inGameScreenController.developmentCardsScreenCom;
                            if (devComponent != null && devComponent.cardsList != null) {
                                devComponent.removeCard(usedCard);
                                devComponent.exit();
                            } else {
                                moveErrorObserver.onNext("Entwicklungskarten-UI nicht verfügbar");
                            }
                        });
                    } else {
                        String message = "Unbekannter Fehler beim Verwenden der Ritterkarte.";
                        try {
                            String errorMessage = Objects.requireNonNull(response.errorBody()).string();
                            JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                            message = error.get("message").getAsString();
                        } catch (IOException ignored) {}
                        moveErrorObserver.onNext(message);
                    }
                },
                error -> moveErrorObserver.onNext("Netzwerkfehler: " + error.getMessage())
        );

        robberComponent.setRobberPopupListener(() -> System.out.println("Räuberaktion abgeschlossen."));

        Platform.runLater(() -> {
            robberComponent.setVisible(true);
            robberComponent.setLocation(null);
        });
    }

    @Override
    public PublishSubject<String> getErrorObserver() {
        return moveErrorObserver;
    }
}

