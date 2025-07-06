//package de.uniks.stp25;
//
//import de.uniks.stp25.api.GamesApi;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.GameSettingsDto;
//import de.uniks.stp25.component.GameListComponent;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.ws.Event;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.subjects.BehaviorSubject;
//import io.reactivex.rxjava3.subjects.Subject;
//import javafx.application.Platform;
//import javafx.fxml.FXML;
//import javafx.scene.control.ListView;
//import javafx.scene.control.ProgressIndicator;
//import javafx.scene.control.TextField;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.Spy;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//@ExtendWith(MockitoExtension.class)
//public class GameListTest {
//
//    final Subject<Event<GameDto>> subject = BehaviorSubject.create();
//    @FXML
//    public ProgressIndicator loadingIndicator = new ProgressIndicator();
//    @Mock
//    GamesApi gamesApi;
//    @Mock
//    TokenStorage tokenStorage;
//    @Mock
//    EventListener eventListener;
//    @Spy
//    Subscriber subscriber;
//    @FXML
//    ListView gameList = new ListView();
//    @FXML
//    TextField searchLobbyTextField = new TextField();
//    @FXML
//    TextField searchHostTextField = new TextField();
//
//    //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
//    GameSettingsDto dummySettings = new GameSettingsDto(3, 10);
//    boolean dummyBoolean = false;
//
//    GameDto game1 = new GameDto("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "game1", "First Game", "user1", 4, false,dummySettings);
//    GameDto game2 = new GameDto("2025-02-20T10:00:00Z", "2025-03-20T10:05:00Z", "game2", "Second Game", "user2", 2, false,dummySettings);
//
//    List<GameDto> games = List.of(new GameDto("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "game1", "First Game", "user1", 4, false,dummySettings), new GameDto("2025-02-20T10:00:00Z", "2025-03-20T10:05:00Z", "game2", "Second Game", "user2", 2, false,dummySettings));
//
//    @BeforeAll
//    public static void initJfxToolkit() {
//        try {
//            Platform.startup(() -> {
//            });
//        } catch (IllegalStateException ignored) {
//        }
//    }
//
//    @BeforeEach
//    void setup() {
//        Mockito.when(tokenStorage.getAccessToken()).thenReturn("token");
//
//        Response<List<GameDto>> gamesResponse = Response.success(List.of(game1, game2));
//        Mockito.when(gamesApi.getAllGames("token"))
//                .thenReturn(Observable.just(gamesResponse));
//
//        Mockito.doReturn(subject).when(eventListener).listen("games.*.*", GameDto.class);
//
//
//    }
//
//
//    @Test
//    void initShouldLoadAllGames() {
//        GameListComponent c = new GameListComponent();
//        c.token = tokenStorage;
//        c.eventListener = eventListener;
//        c.subscriber = subscriber;
//        c.gameList = gameList;
//        c.loadingIndicator = loadingIndicator;
//        c.gamesApi = gamesApi;
//        c.searchLobbyTextField = searchLobbyTextField;
//        c.searchHostTextField = searchHostTextField;
//
//
//        c.init();
//
//        assertEquals(2, c.games.size());
//        assertTrue(c.games.containsAll(games));
//
//        c.render();
//
//        assertEquals(2, c.gameList.getItems().size());
//
//    }
//
//    @Test
//    void websocketShouldAddNewGameOnCreatedEvent() {
//        GameListComponent c = new GameListComponent();
//        c.token = tokenStorage;
//        c.eventListener = eventListener;
//        c.subscriber = subscriber;
//        c.gameList = gameList;
//        c.loadingIndicator = loadingIndicator;
//        c.gamesApi = gamesApi;
//        c.searchLobbyTextField = searchLobbyTextField;
//        c.searchHostTextField = searchHostTextField;
//
//        c.init();
//
//        int oldSize = c.games.size();
//
//        GameDto newGame = new GameDto(null, null, "game3", "Third Game", "user3", 3, false,dummySettings);
//        Event<GameDto> createdEvent = new Event<>("games.3.created", newGame);
//
//        subject.onNext(createdEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        assertEquals(oldSize + 1, c.games.size());
//        assertTrue(c.games.contains(newGame));
//    }
//
//    @Test
//    void websocketShouldUpdateGameOnUpdatedEvent() {
//        GameListComponent c = new GameListComponent();
//        c.token = tokenStorage;
//        c.eventListener = eventListener;
//        c.subscriber = subscriber;
//        c.gameList = gameList;
//        c.loadingIndicator = loadingIndicator;
//        c.gamesApi = gamesApi;
//        c.searchLobbyTextField = searchLobbyTextField;
//        c.searchHostTextField = searchHostTextField;
//
//
//        c.init();
//
//        assertTrue(c.games.stream().anyMatch(g -> g._id().equals(game1._id()) && g.members() == 4));
//
//        GameDto updatedGame = new GameDto(game1.createdAt(), game1.updatedAt(), game1._id(), game1.name(), game1.owner(), 5, false,dummySettings);
//
//        Event<GameDto> updatedEvent = new Event<>("games.3.updated", updatedGame);
//
//
//        subject.onNext(updatedEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        // Prüfe, dass Spiel in Liste mit geändertem Titel vorhanden ist
//        assertTrue(c.games.stream().anyMatch(g -> g._id().equals(game1._id()) && g.members() == 5));
//    }
//
//    @Test
//    void websocketShouldRemoveGameOnDeletedEvent() {
//        // Setup
//        GameListComponent c = new GameListComponent();
//        c.token = tokenStorage;
//        c.eventListener = eventListener;
//        c.subscriber = subscriber;
//        c.gameList = gameList;
//        c.loadingIndicator = loadingIndicator;
//        c.gamesApi = gamesApi;
//        c.searchLobbyTextField = searchLobbyTextField;
//        c.searchHostTextField = searchHostTextField;
//
//        c.init();
//
//        int oldSize = c.games.size();
//
//        Event<GameDto> deletedEvent = new Event<>("games.3.deleted", game1);
//
//        subject.onNext(deletedEvent);
//
//        try {
//            Thread.sleep(100);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        assertEquals(oldSize - 1, c.games.size());
//        assertTrue(c.games.stream().noneMatch(g -> g._id().equals(game1._id())));
//    }
//
//}