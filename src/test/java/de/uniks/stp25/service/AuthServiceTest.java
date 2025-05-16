package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import io.reactivex.rxjava3.core.Observable;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.junit.jupiter.api.Test;
import retrofit2.Response;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private AuthService authService = new AuthService();

//    //----------------------------------------Password-validation----------------------------------------//
//    @Test
//    public void emptyUsernameTest(){
//        assertFalse(authService.isValid("","Password-12", "Password-12"));
//    }
//
//    @Test
//    public void repeatPasswordTest() {
//        //password meets all the criteria, but it is not repeated correctly
//        assertFalse(authService.isValid("User1", "Password-12", "Password-1"));
//    }
//
//    @Test
//    public void passwordTooShortTest() {
//        //password has less than 8 figures
//        assertFalse(authService.isValid("User1", "Pass+12", "Pass+12"));
//    }
//
//    @Test
//    public void passwordMissingUpperCaseTest() {
//        //password has to contain at least one letter in Uppercase
//        assertFalse(authService.isValid("User1", "password-12", "password-12"));
//    }
//
//    @Test
//    public void passwordMissingLowerCaseTest() {
//        //password has to contain at least one letter in Lowercase
//        assertFalse(authService.isValid("User1", "PASSWORD-12", "PASSWORD-12"));
//    }
//
//    @Test
//    public void passwordMissingDigitTest() {
//        //password has to contain at least one digit
//        assertFalse(authService.isValid("User1", "Password#", "Password#"));
//    }
//
//    @Test
//    public void passwordMissingSpecialCharacterTest() {
//        //password has to contain at least one special character
//        assertFalse(authService.isValid("User1", "Password12", "Password12"));
//    }
//
//    @Test
//    public void validPasswordTest() {
//        //password meets all the criteria and should be valid
//        assertTrue(authService.isValid("User1", "Password#12", "Password#12"));
//    }
//
//    //----------------------------------------Sign-Up----------------------------------------//
//
//    @Test
//    public void signUpTest() {
//        PioneersApiService apiService = mock(PioneersApiService.class);
//        AuthService authService = new AuthService(apiService);
//
//        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", "online", "avatarUrl", null, null, null);
//
//        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
//        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
//
//        when((apiService).signUp(anyString(), anyString())).thenReturn(observable);
//
//        authService.signUp("User1", "Password1#", "Password1#");
//
//        verify(apiService, times(1)).signUp(anyString(), anyString());
//
//        //check if authservice created a new User and if the response body is used to initialise the attributes
//        assertTrue(Objects.nonNull(authService.getUser()));
//        assertEquals(mockLoginResult.name(), authService.getUser().getName());
//        assertEquals(mockLoginResult._id(), authService.getUser().getId());
//        assertEquals(mockLoginResult.status(), authService.getUser().getStatus());
//        assertEquals(mockLoginResult.avatar(), authService.getUser().getAvatar());
//    }
//
//    @Test
//    public void signUpFailedTest() {
//        PioneersApiService apiService = mock(PioneersApiService.class);
//        AuthService authService = new AuthService(apiService);
//
//        //create an error response
//        Response<LoginResultDto> mockResponse = Response.error(409, new ResponseBody() {
//            @Override
//            public MediaType contentType() {
//                return null;
//            }
//
//            @Override
//            public long contentLength() {
//                return 0;
//            }
//
//            @Override
//            public BufferedSource source() {
//                return null;
//            }
//        });
//
//        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
//        when((apiService).signUp(anyString(), anyString())).thenReturn(observable);
//
//        //call the sign-up method
//        authService.signUp("User1", "Password1#", "Password1#");
//
//        verify(apiService, times(1)).signUp(anyString(), anyString());
//        //since the sign-Up was not successful there should not be a new User
//        assertTrue(Objects.isNull(authService.getUser()));
//    }
//
//    //----------------------------------------Login----------------------------------------//
//    @Test
//    public void loginTest() {
//        PioneersApiService apiService = mock(PioneersApiService.class);
//        AuthService authService = new AuthService(apiService);
//
//        LoginResultDto mockLoginResult = new LoginResultDto(null, null, "123", "User1", "online", "avatarUrl", null, "token", null);
//
//        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);
//        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
//
//        when((apiService).login(anyString(), anyString())).thenReturn(observable);
//
//        authService.login("User1", "Password1#", false);
//
//        verify(apiService, times(1)).login(anyString(), anyString());
//
//        //check if authservice created a new User and if the response body is used to initialise the attributes
//        assertTrue(Objects.nonNull(authService.getUser()));
//        assertEquals(mockLoginResult.name(), authService.getUser().getName());
//        assertEquals(mockLoginResult._id(), authService.getUser().getId());
//        assertEquals(mockLoginResult.status(), authService.getUser().getStatus());
//        assertEquals(mockLoginResult.avatar(), authService.getUser().getAvatar());
//
//        //check if the token is saved locally
//        assertEquals(mockLoginResult.accessToken(), authService.getTokenStorage().getToken());
//        assertEquals(mockLoginResult._id(), authService.getTokenStorage().getUserId());
//    }
//
//    @Test
//    public void loginFailedTest() {
//        PioneersApiService apiService = mock(PioneersApiService.class);
//        AuthService authService = new AuthService(apiService);
//
//        //create an error response
//        Response<LoginResultDto> mockResponse = Response.error(409, new ResponseBody() {
//            @Override
//            public MediaType contentType() {
//                return null;
//            }
//
//            @Override
//            public long contentLength() {
//                return 0;
//            }
//
//            @Override
//            public BufferedSource source() {
//                return null;
//            }
//        });
//
//        Observable<Response<LoginResultDto>> observable = Observable.just(mockResponse);
//        when((apiService).login(anyString(), anyString())).thenReturn(observable);
//
//        //call the login method
//        authService.login("User1", "Password1#", false);
//
//        verify(apiService, times(1)).login(anyString(), anyString());
//        //since the sign-Up was not successful there should not be a new User
//        assertTrue(Objects.isNull(authService.getUser()));
//        //no token was saved
//        assertTrue(Objects.isNull(authService.getTokenStorage()));
//    }

}

