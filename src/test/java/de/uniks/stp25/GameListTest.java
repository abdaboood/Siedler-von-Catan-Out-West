package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.component.GameListComponent;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.Event;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.BehaviorSubject;
import io.reactivex.rxjava3.subjects.Subject;
import javafx.stage.Stage;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import retrofit2.Response;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class GameListTest extends ControllerTest {

    @Mock
    EventListener eventListener;
    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    TokenStorage tokenStorage;
    @Mock
    GameListComponent component;

    @Spy
    Subscriber subscriber = new Subscriber();

    @Spy
    Provider<GameListComponent> gameListComponentProvider = new Provider<>() {
        @Override
        public GameListComponent get() {
            return new GameListComponent();
        }
    };

    @InjectMocks
    MainScreenController mainScreenController;

    @InjectMocks
    GameListComponent gameListComponent;



//    final Subject<Event<GameDto>> subject = BehaviorSubject.create();
//
    GameDto game1 = new GameDto("2025-04-20T10:00:00Z", "2025-05-20T10:05:00Z", "game1", "First Game", "user1", 4);
    GameDto game2 = new GameDto("2025-02-20T10:00:00Z", "2025-03-20T10:05:00Z", "game2", "Second Game", "user2", 2);
    List<GameDto> games = List.of(game1, game2);
    Response<List<GameDto>> response = Response.success(200, games);
    Observable<Response<List<GameDto>>> observable = Observable.just(response);


    @Override
    public void start(Stage stage) throws Exception {
        //mainScreenController.gameListComponent = gameListComponent;

        Mockito.when(tokenStorage.getAccessToken()).thenReturn("token");
        Mockito.when(pioneersApiService.getAllGames(Mockito.anyString())).thenReturn(observable);
        //doNothing().when(component).init();




//        Mockito.doReturn(subject).when(eventListener).listen("games.*.*", GameDto.class);

        super.start(stage);
        app.show("/mainScreen");
    }

    @Test
    void test(){

        sleep(1000);
//        WaitForAsyncUtils.waitForFxEvents();
//
//        Assertions.assertEquals(2, gameListComponent.gameList.getItems().size());
//        subject.onNext(new Event<>("games.3.created", new GameDto("2025-10-20T10:00:00Z", "2025-10-20T10:05:00Z", "game3", "Third Game", "user3", 1)));
//        WaitForAsyncUtils.waitForFxEvents();
//
//        Assertions.assertEquals(3, gameListComponent.gameList.getItems().size());
    }

}
