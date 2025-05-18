package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.GameDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.observers.TestObserver;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.junit.jupiter.api.Test;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class GameServiceTest {

    @Test
    public void createGameTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        GameService gameService = new GameService(apiService);

        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        GameDto mockGameDto = new GameDto("123", "Test-Game", "User1", 1);
        Response<GameDto> mockResponse = Response.success(mockGameDto);
        Observable<Response<GameDto>> observable = Observable.just(mockResponse);

        when((apiService).createGame(anyString(), anyString())).thenReturn(observable);
        gameService.createGame("Test-Game", "Password1#");
        verify(apiService, times(1)).createGame(anyString(), anyString());

        //check if createGame was successful
        assertEquals(gameService.getHost(), mockResponse.body().owner());
        testObserver.assertValue(value ->
                value.contains("Game created successfully")
        );
    }

    @Test
    public void createGameFailedTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        GameService gameService = new GameService(apiService);

        Response<GameDto> mockResponse = Response.error(401, new ResponseBody() {
            @Override
            public MediaType contentType() {
                return null;
            }

            @Override
            public long contentLength() {
                return 0;
            }

            @Override
            public BufferedSource source() {
                return null;
            }
        });

        Observable<Response<GameDto>> observable = Observable.just(mockResponse);
        when((apiService).createGame(anyString(), anyString())).thenReturn(observable);
        gameService.createGame("Test-Game", "Password1#");

        //check the error-Message
        //no game has been created
        assertNull(mockResponse.body());
    }
}
