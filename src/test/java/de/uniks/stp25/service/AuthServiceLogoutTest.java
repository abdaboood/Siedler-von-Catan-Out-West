package de.uniks.stp25.service;

import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.LoginResultDto;
import io.reactivex.rxjava3.core.Observable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.Response;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceLogoutTest {
    @Mock
    PioneersApiService apiService;
    @Mock
    UsersApi usersApi;
    @Mock
    AuthenticationApi authenticationApi;
    @Mock
    TokenStorage tokenStorage;
    AuthService authService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(apiService, tokenStorage, authenticationApi, usersApi);
    }

    @Test
    void logoutSuccess_clearsTokens_forgetMeTrue() {
        // simulate a successful logout response
        Response<LoginResultDto> response = Response.success(200, null);

        String id = any();
        String name = any();
        String status = any();
        String avatar = any();
        String password = any();
        when(usersApi.patchUser(id, name, status, avatar, password)).thenReturn(Observable.just(response));
        when(tokenStorage.getUserId()).thenReturn("user123");

        AtomicBoolean onSuccessCalled = new AtomicBoolean(false);
        authService.logout(true,
                () -> onSuccessCalled.set(true),
                throwable -> fail("Logout sollte nicht fehlschlagen"));


        verify(tokenStorage).setAccessToken(null);
        verify(tokenStorage).setUserId(null);
        verify(tokenStorage).removeRefreshToken();

        assertTrue(onSuccessCalled.get());
    }

    @Test
    void logoutSuccess_clearsTokens_forgetMeFalse() {
        Response<LoginResultDto> response = Response.success(200, null);
        String id = any();
        String name = any();
        String status = any();
        String avatar = any();
        String password = any();
        when(usersApi.patchUser(id, name, status, avatar, password)).thenReturn(Observable.just(response));
        when(tokenStorage.getUserId()).thenReturn("user123");

        AtomicBoolean onSuccessCalled = new AtomicBoolean(false);
        authService.logout(false,
                () -> onSuccessCalled.set(true),
                throwable -> fail("Logout sollte nicht fehlschlagen"));

        verify(tokenStorage).setAccessToken(null);
        verify(tokenStorage).setUserId(null);
        verify(tokenStorage, never()).removeRefreshToken();

        assertTrue(onSuccessCalled.get());
    }

    @Test
    void logoutError_callsOnError_and_doesNotClearTokens() {
        when(tokenStorage.getUserId()).thenReturn("user123");
        String id = any();
        String name = any();
        String status = any();
        String avatar = any();
        String password = any();
        when(usersApi.patchUser(id, name, status, avatar, password)).thenReturn(Observable.error(new RuntimeException("Server error")));

        AtomicBoolean onErrorCalled = new AtomicBoolean(false);


        authService.logout(true,
                () -> fail("onSuccess darf nicht aufgerufen werden"),
                throwable -> {
                    onErrorCalled.set(true);
                    assertEquals("Server error", throwable.getMessage());
                });

        verify(tokenStorage, never()).setAccessToken(null);
        verify(tokenStorage, never()).setUserId(null);
        verify(tokenStorage, never()).removeRefreshToken();

        assertTrue(onErrorCalled.get());
    }

    @Test
    void logoutWithoutUserId_clearsTokens() {
        when(tokenStorage.getUserId()).thenReturn(null);

        AtomicBoolean onSuccessCalled = new AtomicBoolean(false);
        authService.logout(true,
                () -> onSuccessCalled.set(true),
                throwable -> fail("onError sollte nicht aufgerufen werden"));

        verify(tokenStorage).setAccessToken(null);
        verify(tokenStorage).setUserId(null);
        verify(tokenStorage).removeRefreshToken();

        assertTrue(onSuccessCalled.get());
    }
}
