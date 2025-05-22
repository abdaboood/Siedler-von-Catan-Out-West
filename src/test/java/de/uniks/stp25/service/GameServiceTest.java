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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class GameServiceTest {
    PioneersApiService apiService = mock(PioneersApiService.class);
    GameService gameService = new GameService(apiService);

    //-----------------------------isValid-----------------------------//
    @Test
    public void gameNameEmptyTest() {
        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        assertFalse(gameService.isValid("", "Password"));

        testObserver.assertValue(value ->
                value.contains("Game name cannot be empty")
        );

    }

    @Test
    public void gamePasswordEmptyTest() {
        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        assertFalse(gameService.isValid("name", ""));

        testObserver.assertValue(value ->
                value.contains("Game password cannot be empty")
        );

    }

    @Test
    public void gameNameTooLongTest() {
        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        //username with more than 32 characters
        assertFalse(gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", "password"));

        testObserver.assertValue(value ->
                value.contains("Game name has to be less than 32 characters")
        );

    }

    @Test
    public void invalidNameAndPasswordTest() {
        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        assertFalse(gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", ""));

        assertEquals("Game name has to be less than 32 characters\n", testObserver.values().get(0));
        assertEquals("Game password cannot be empty\n", testObserver.values().get(1));

    }

    @Test
    public void validGameNameAndPassword() {
        assertTrue(gameService.isValid("name", "password"));
    }


    //-----------------------------createGame-----------------------------//
    @Test
    public void createGameTest() {
        TestObserver<String> testObserver = gameService.getCreateGameErrorObserver().test();

        GameDto mockGameDto = new GameDto("10:00", "11:00","123", "Test-Game", "User1", 1);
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
