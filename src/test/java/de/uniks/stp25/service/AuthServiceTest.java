package de.uniks.stp25.service;

import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.LoginResultDto;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import java.util.Objects;

import static de.uniks.stp25.util.Constants.ONLINE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    public AuthService authService;

    @Mock
    UsersApi usersApi;
    @Mock
    PioneersApiService apiService;
    @Mock
    AuthenticationApi authenticationApi;

    TokenStorage tokenStorage;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        tokenStorage = new TokenStorage();
        authService = new AuthService(apiService, tokenStorage, authenticationApi, usersApi);
    }

    //----------------------------------------Password-validation----------------------------------------//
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
        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", "online", "avatarUrl", null, "accessToken", null);

        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);

        String username1 = anyString();
        String avatar1 = anyString();
        String password1 = anyString();
        when((authenticationApi).signUp(username1, avatar1, password1)).thenReturn(observable);

        authService.signUp("User1", "Password1#", "Password1#", "");

        verify(authenticationApi, times(1));
        String username = anyString();
        String avatar = anyString();
        String password = anyString();
        authenticationApi.signUp(username, avatar, password);


        //after the registration it should login with the given username and password
        verify(authenticationApi, times(1)).login(anyString(), anyString(), anyString());

    }

    @Test
    public void signUpFailedTest() {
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
        String username1 = anyString();
        String avatar1 = anyString();
        String password1 = anyString();
        when((authenticationApi).signUp(username1, avatar1, password1)).thenReturn(observable);

        //call the sign-up method
        authService.signUp("User1", "Password1#", "Password1#", "");

        verify(authenticationApi, times(1));
        String username = anyString();
        String avatar = anyString();
        String password = anyString();
        authenticationApi.signUp(username, avatar, password);


        //since the registration was not successful there is no login
        verify(authenticationApi, times(0)).login(anyString(), anyString(), anyString());

    }

    //----------------------------------------Login----------------------------------------//
    @Test
    public void loginTest() {
        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", ONLINE, "avatarUrl", null, "accessToken", null);


        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);

        when((authenticationApi).login(anyString(), anyString(), anyString())).thenReturn(observable);

        authService.login("User1", "Password1#", false, "");

        verify(authenticationApi, times(1)).login(anyString(), anyString(), anyString());

        //check if accessToken is saved
        assertEquals("accessToken", tokenStorage.getAccessToken());
        assertEquals("123", tokenStorage.getUserId());
    }

    @Test
    public void loginFailedTest() {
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
            public @NotNull BufferedSource source() {
                return null;
            }
        });

        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
        when((authenticationApi).login(anyString(), anyString(), anyString())).thenReturn(observable);

        //call the login method
        authService.login("User1", "Password1#", false, "");


        verify(authenticationApi, times(1)).login(anyString(), anyString(), anyString());

        //check that no accessToken was saved
        assertTrue(Objects.isNull(tokenStorage.getAccessToken()));
    }

}

