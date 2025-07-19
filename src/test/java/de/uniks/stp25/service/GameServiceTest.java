package de.uniks.stp25.service;

import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.GameSettingsDto;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.observers.TestObserver;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameServiceTest {
    @Mock
    GamesApi gamesApi;
    GameService gameService = new GameService();

    //-----------------------------isValid-----------------------------//
    @Test
    public void gameNameEmptyTest() {
        TestObserver<String> testObserver = gameService.getCreateGameUsernameErrorObserver().test();

        gameService.isValid("", "Password");

        testObserver.assertValue(value ->
                value.contains("Game name cannot be empty")
        );

        //isValid method should return false
        assertFalse(gameService.isValid("", "Password"));
    }

    @Test
    public void gamePasswordEmptyTest() {
        TestObserver<String> testObserver = gameService.getCreateGamePasswordErrorObserver().test();

        gameService.isValid("name", "");

        testObserver.assertValue(value ->
                value.contains("Game password cannot be empty")
        );

        //isValid method should return false
        assertFalse(gameService.isValid("name", ""));
    }

    @Test
    public void gameNameTooLongTest() {
        TestObserver<String> testObserver = gameService.getCreateGameUsernameErrorObserver().test();

        //username with more than 32 characters
        gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", "password");

        testObserver.assertValue(value ->
                value.contains("Game name has to be less than 32 characters")
        );

        //isValid method should return false
        assertFalse(gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", "password"));
    }

    @Test
    public void invalidNameAndPasswordTest() {
        TestObserver<String> testObserver1 = gameService.getCreateGameUsernameErrorObserver().test();
        TestObserver<String> testObserver2 = gameService.getCreateGamePasswordErrorObserver().test();

        gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", "");

        testObserver1.assertValue(value ->
                value.contains("Game name has to be less than 32 characters\n")
        );
        testObserver2.assertValue(value ->
                value.contains("Game password cannot be empty\n")
        );

        //isValid method should return false
        assertFalse(gameService.isValid("abcdefghijklmnopqrstuvwxyz1234562", ""));
    }

    @Test
    public void validGameNameAndPassword() {
        assertTrue(gameService.isValid("name", "password"));
    }


    //-----------------------------createGame-----------------------------//
    @Test
    public void createGameTest() {
        //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);
        boolean dummyBoolean = false;

        GameDto mockGameDto = new GameDto("10:00", "11:00", "123", "Test-Game", "User1", 1, false, dummySettings);
        Response<GameDto> mockResponse = Response.success(mockGameDto);
        Observable<Response<GameDto>> observable = Observable.just(mockResponse);

        String name1 = anyString();
        String password1 = anyString();
        when((gamesApi).createGame(name1, password1, any(), anyBoolean())).thenReturn(observable);
        gamesApi.createGame("Test-Game", "Password1#", dummySettings, dummyBoolean);
        verify(gamesApi, times(1));
        String name = anyString();
        String password = anyString();
        gamesApi.createGame(name, password, any(), anyBoolean());

        //check if createGame was successful
        assertTrue(gameService.isValid("Test-Game", "Password1#"));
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

        //todo hier fuer api v3 gamesettingsDto/boolean values hinzugefuegt ,immer false
        GameSettingsDto dummySettings = new GameSettingsDto(3, 10, null, false, 0);
        boolean dummyBoolean = false;

        Observable<Response<GameDto>> observable = Observable.just(mockResponse);
        String name = anyString();
        String password = anyString();
        when((gamesApi).createGame(name, password, any(), anyBoolean())).thenReturn(observable);
        gamesApi.createGame("Test-Game", "Password1#", dummySettings, dummyBoolean);

        //check the error-Message
        //no game has been created
        assertNull(mockResponse.body());
    }

}
