package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.junit.jupiter.api.Test;
import retrofit2.Response;

import java.util.Objects;

import static de.uniks.stp25.util.Constants.ONLINE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {


    //----------------------------------------Password-validation----------------------------------------//
    public AuthService authService = new AuthService();

    @Test
    public void emptyUsernameTest() {
        assertFalse(authService.isValid("", "Password-12", "Password-12"));
    }

    @Test
    public void repeatPasswordTest() {
        //password meets all the criteria, but it is not repeated correctly
        assertFalse(authService.isValid("User1", "Password-12", "Password-1"));
    }

    @Test
    public void passwordTooShortTest() {
        //password has less than 8 figures
        assertFalse(authService.isValid("User1", "Pass+12", "Pass+12"));
    }

    @Test
    public void passwordMissingUpperCaseTest() {
        //password has to contain at least one letter in Uppercase
        assertFalse(authService.isValid("User1", "password-12", "password-12"));
    }

    @Test
    public void passwordMissingLowerCaseTest() {
        //password has to contain at least one letter in Lowercase
        assertFalse(authService.isValid("User1", "PASSWORD-12", "PASSWORD-12"));
    }

    @Test
    public void passwordMissingDigitTest() {
        //password has to contain at least one digit
        assertFalse(authService.isValid("User1", "Password#", "Password#"));
    }

    @Test
    public void passwordMissingSpecialCharacterTest() {
        //password has to contain at least one special character
        assertFalse(authService.isValid("User1", "Password12", "Password12"));
    }

    @Test
    public void validPasswordTest() {
        //password meets all the criteria and should be valid
        assertTrue(authService.isValid("User1", "Password#12", "Password#12"));
    }

    //----------------------------------------Sign-Up----------------------------------------//

    @Test
    public void signUpTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        TokenStorage tokenStorage = new TokenStorage();
        AuthService authService = new AuthService(apiService, tokenStorage);

        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", "online", "avatarUrl", null, "accessToken", null);

        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);

        when((apiService).signUp(anyString(), anyString(), anyString())).thenReturn(observable);

        authService.signUp("User1", "Password1#", "Password1#", Constants.QUESTION_PATH);

        verify(apiService, times(1)).signUp(anyString(), anyString(), anyString());


        //after the registration it should login with the given username and password
        verify(apiService, times(1)).login(anyString(), anyString(), anyString());

    }

    @Test
    public void signUpFailedTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        TokenStorage tokenStorage = new TokenStorage();
        AuthService authService = new AuthService(apiService, tokenStorage);

        //create an error response
        Response<LoginResultDto> mockResponse = Response.error(409, new ResponseBody() {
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

        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
        when((apiService).signUp(anyString(), anyString(), anyString())).thenReturn(observable);

        //call the sign-up method
        authService.signUp("User1", "Password1#", "Password1#", Constants.QUESTION_PATH);

        verify(apiService, times(1)).signUp(anyString(), anyString(), anyString());


        //since the registration was not successful there is no login
        verify(apiService, times(0)).login(anyString(), anyString(), anyString());

    }

    //----------------------------------------Login----------------------------------------//
    @Test
    public void loginTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        TokenStorage tokenStorage = new TokenStorage();
        AuthService authService = new AuthService(apiService, tokenStorage);


        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", ONLINE, "avatarUrl", null, "accessToken", null);


        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);

        when((apiService).login(anyString(), anyString(), anyString())).thenReturn(observable);

        authService.login("User1", "Password1#", false, Constants.QUESTION_PATH);

        verify(apiService, times(1)).login(anyString(), anyString(), anyString());

        //check if accessToken is saved
        assertEquals("accessToken", tokenStorage.getAccessToken());
        assertEquals("123", tokenStorage.getUserId());
    }

    @Test
    public void loginFailedTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        TokenStorage tokenStorage = new TokenStorage();
        AuthService authService = new AuthService(apiService, tokenStorage);

        //create an error response
        Response<LoginResultDto> mockResponse = Response.error(409, new ResponseBody() {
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

        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
        when((apiService).login(anyString(), anyString(), anyString())).thenReturn(observable);

        //call the login method
        authService.login("User1", "Password1#", false, Constants.QUESTION_PATH);

        verify(apiService, times(1)).login(anyString(), anyString(), anyString());

        //check that no accessToken was saved
        assertTrue(Objects.isNull(tokenStorage.getAccessToken()));
    }

}

