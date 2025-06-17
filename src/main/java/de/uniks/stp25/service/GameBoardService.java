package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApi;
import de.uniks.stp25.api.dto.BuildingDto;
import de.uniks.stp25.api.dto.MapDto;
import de.uniks.stp25.model.GameBoardModel;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Singleton
public class GameBoardService {

    private final PioneersApi pioneersApi;
    private final GameBoardModel gameBoardModel;
    private String gameId;
    private boolean isLoading = false;

    // NEU: Dummy-Modus Flag
    private boolean dummyMode = false;

    @Inject
    public GameBoardService(PioneersApi pioneersApi) {
        this.pioneersApi = pioneersApi;
        this.gameBoardModel = new GameBoardModel();
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() {
        return gameId;
    }

    public GameBoardModel getGameBoardModel() {
        return gameBoardModel;
    }

    public boolean isLoading() {
        return isLoading;
    }

    // NEU: Dummy-Modus aktivieren
    public void enableDummyMode() {
        this.dummyMode = true;
        System.out.println("🎯 GameBoardService: Dummy-Modus aktiviert!");
    }

    public void disableDummyMode() {
        this.dummyMode = false;
        System.out.println("🎯 GameBoardService: Dummy-Modus deaktiviert!");
    }

    public boolean isDummyMode() {
        return dummyMode;
    }

    public Observable<Boolean> loadAllGameBoardData() {
        if (isLoading) return Observable.just(false);
        if (gameId == null || gameId.isEmpty()) {
            return Observable.error(new IllegalStateException("GameId must be set before loading data"));
        }
        isLoading = true;

        Observable<MapDto> mapObservable = pioneersApi.getMap(gameId)
                .subscribeOn(Schedulers.io())
                .map(response -> response.isSuccessful() ? response.body() : null);

        // ERWEITERT: Buildings Observable je nach Modus
        Observable<List<BuildingDto>> buildingsObservable;

        if (dummyMode) {
            System.out.println("🎯 GameBoardService: Lade Dummy-Daten statt Server-Buildings");
            // Dummy-Modus: Erstelle leere Liste, Dummy-Gebäude werden später hinzugefügt
            buildingsObservable = Observable.just(Collections.emptyList());
        } else {
            // Normal-Modus: Lade echte Buildings vom Server
            buildingsObservable = pioneersApi.getBuildings(gameId)
                    .subscribeOn(Schedulers.io())
                    .map(response -> response.isSuccessful() ? response.body() : Collections.emptyList());
        }

        return Observable.zip(mapObservable, buildingsObservable, (map, buildings) -> {
            // Die Rohdaten werden direkt in die Konsole ausgegeben.
            System.out.println("Rohdaten von der API empfangen.");
            System.out.println("Map-Daten: " + map);
            if (!dummyMode) {
                System.out.println("Buildings-Daten: " + buildings);
            }

            if (map != null) {
                if (dummyMode) {
                    // ERWEITERT: Dummy-Modus - initialisiere mit leeren Buildings und füge dann Dummy-Daten hinzu
                    gameBoardModel.initializeBoard(map, Collections.emptyList());
                    gameBoardModel.addDummyBuildings();
                    System.out.println("🎯 Spielbrett mit Dummy-Gebäuden initialisiert.");
                } else {
                    // Normal-Modus: wie bisher
                    gameBoardModel.initializeBoard(map, buildings);
                    System.out.println("Spielbrett erfolgreich initialisiert.");
                }
                return true;
            }
            System.out.println("Warnung: Map-Daten waren null. Spielbrett konnte nicht initialisiert werden.");
            return false;
        }).doFinally(() -> isLoading = false);
    }
}