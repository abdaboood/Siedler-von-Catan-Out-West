package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import io.reactivex.rxjava3.observers.TestObserver;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import org.junit.jupiter.api.Test;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthServiceTest {

    private AuthService authService = new AuthService();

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

    @Test
    public void signUpTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        AuthService authService = new AuthService(apiService);

        LoginResultDto mockLoginResult = mock(LoginResultDto.class);
        when(mockLoginResult.name()).thenReturn("User1");
        when(mockLoginResult.avatar()).thenReturn("avatarUrl");
        when(mockLoginResult._id()).thenReturn("123");
        when(mockLoginResult.status()).thenReturn("online");

        Call<LoginResultDto> mockCall = mock(Call.class);

        Response<LoginResultDto> mockResponse = Response.success(201, mockLoginResult);

        doAnswer(invocationOnMock -> {
            //get the callback from authservice
            Callback<LoginResultDto> callback = invocationOnMock.getArgument(2);
            //simulate a response for a successful sign-up
            callback.onResponse(mockCall, mockResponse);
            return null;
        }).when(apiService).createUser(anyString(), anyString(), any());

        TestObserver<String> testObserver = authService.getPublishSubject().test();

        authService.createUser("User1", "Password1#", "Password1#");

        //check if the observer receives the right message
        testObserver.assertValue("Sign-Up successfully");

        verify(apiService, times(1)).createUser(anyString(), anyString(), any());

        //check if authservice created a new User and if the response body is used to initialise the attributes
        assertTrue(Objects.nonNull(authService.getUser()));
        assertEquals(mockLoginResult.name(), authService.getUser().getName());
        assertEquals(mockLoginResult._id(), authService.getUser().getId());
        assertEquals(mockLoginResult.status(), authService.getUser().getStatus());
        assertEquals(mockLoginResult.avatar(), authService.getUser().getAvatar());
    }

    @Test
    public void signUpFailedTest() {
        PioneersApiService apiService = mock(PioneersApiService.class);
        AuthService authService = new AuthService(apiService);

        Call<LoginResultDto> mockCall = mock(Call.class);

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

        doAnswer(invocationOnMock -> {
            //get the callback from authservice
            Callback<LoginResultDto> callback = invocationOnMock.getArgument(2);
            //simulate a response for a failed sign-up
            callback.onResponse(mockCall, mockResponse);
            return null;
        }).when(apiService).createUser(anyString(), anyString(), any());

        TestObserver<String> testObserver = authService.getPublishSubject().test();

        //call the createUser method
        authService.createUser("User1", "Password1#", "Password1#");

        //check if the observer receives the right message for the given error-code
        testObserver.assertValue("Username already exist");

        verify(apiService, times(1)).createUser(anyString(), anyString(), any());

        //since the sign-Up was not successful there should not be a new User
        assertTrue(Objects.isNull(authService.getUser()));
    }

}

