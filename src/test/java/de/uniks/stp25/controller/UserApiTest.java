package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UpdateUserDto;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.EventListener;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.TestScheduler;
import javafx.application.Platform;
import javafx.scene.control.ListView;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.concurrent.CountDownLatch;


@ExtendWith(MockitoExtension.class)
class UserApiTest {
/*
    MainScreenController controller;

    @Mock
    PioneersApiService pioneersApiService;

    @Mock
    TokenStorage tokenStorage;

    @Mock
    App app;

    @Mock
    EventListener eventListener;

    @Mock
    Subscriber subscriber;

    @BeforeAll
    public static void initToolkit() throws Exception {
        if (!Platform.isFxApplicationThread()) {
            final CountDownLatch latch = new CountDownLatch(1);
            Platform.startup(latch::countDown);
            latch.await();
        }
    }

    @BeforeEach
    void setUp() {
        // Initialisiere Mockito-Mocks
        MockitoAnnotations.openMocks(this);

        controller = new MainScreenController();

        // Injektion der gemockten Services
        controller.pioneersApiService = pioneersApiService;
        controller.tokenStorage = tokenStorage;
        controller.app = app;
        controller.eventListener = eventListener;
        controller.subscriber = subscriber;

        // Initialisiere FXML-Komponenten
        controller.onlineUsersList = new ListView<>();

    }

    //@Test
    void testGetUsers_SuccessfulResponse() {
        String token = "mockToken";
        when(tokenStorage.getAccessToken()).thenReturn(token);

        List<UpdateUserDto> userDtos = List.of(
                new UpdateUserDto("Alice", "pw1", ""),
                new UpdateUserDto("Bob", "pw2", "")
        );
        Response<List<UpdateUserDto>> mockResponse = Response.success(userDtos);

        // Simuliere Scheduler
        TestScheduler scheduler = new TestScheduler();
        when(pioneersApiService.getUsers(token)).thenReturn(Observable.just(mockResponse).observeOn(scheduler));

        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() -> {
            controller.render();
            scheduler.triggerActions();

            // Warten auf JavaFX
            Platform.runLater(() -> {
                assertEquals(2, controller.onlineUsersList.getItems().size());
                assertEquals("Alice", controller.onlineUsersList.getItems().get(0).getName());
                assertEquals("Bob", controller.onlineUsersList.getItems().get(1).getName());
                latch.countDown();
            });
        });

        long start = System.currentTimeMillis();
        while (latch.getCount() > 0 && System.currentTimeMillis() - start < 5000) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fail("Interrupted while waiting");
            }
        }
        assertEquals(0, latch.getCount(), "Timeout exceeded");
    }

    //@Test
    void testGetUsers_ErrorResponse() {
        String token = "mockToken";
        lenient().when(tokenStorage.getAccessToken()).thenReturn(token);

        MediaType mediaType = MediaType.get("application/json");
        ResponseBody errorBody = ResponseBody.create(mediaType, "{}");
        Response<List<UpdateUserDto>> errorResponse = Response.error(404, errorBody);

        lenient().when(pioneersApiService.getUsers(token)).thenReturn(Observable.just(errorResponse));

        Platform.runLater(() -> {
            controller.render();
            assertTrue(controller.onlineUsersList.getItems().isEmpty());
        });
    }*/
}
