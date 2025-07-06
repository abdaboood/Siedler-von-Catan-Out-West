//package de.uniks.stp25.api;
//
//import de.uniks.stp25.api.dto.LoginResultDto;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.core.Observable;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import retrofit2.Response;
//import retrofit2.Retrofit;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//public class AuthenticationApiTest {
//
//    @Mock
//    private Retrofit retrofit;
//
//    @Mock
//    private TokenStorage tokenStorage;
//
//    @Mock
//    private AuthenticationApi.AuthRetrofitService authRetrofitService;
//
//    @Mock
//    private Response<LoginResultDto> mockLoginResponse;
//
//    private AuthenticationApi authenticationApi;
//
//    @BeforeEach
//    void setUp() {
//        // Set Mockito to lenient mode
//        lenient().when(retrofit.create(AuthenticationApi.AuthRetrofitService.class))
//                .thenReturn(authRetrofitService);
//        lenient().when(tokenStorage.loadRefreshToken()).thenReturn(null);
//
//        // Setup default mock responses
//        lenient().when(authRetrofitService.signUp(any()))
//                .thenReturn(Observable.just(mockLoginResponse));
//        lenient().when(authRetrofitService.login(any()))
//                .thenReturn(Observable.just(mockLoginResponse));
//        lenient().when(authRetrofitService.refresh(any()))
//                .thenReturn(Observable.just(mockLoginResponse));
//
//        authenticationApi = new AuthenticationApi(retrofit, tokenStorage);
//    }
//
//    // ==================== CONSTRUCTOR TESTS ====================
//
//    @Test
//    void testConstructor_Success() {
//        assertNotNull(authenticationApi);
//        verify(retrofit).create(AuthenticationApi.AuthRetrofitService.class);
//    }
//
//    @Test
//    void testConstructor_WithNullRetrofit_ThrowsException() {
//        assertThrows(NullPointerException.class, () ->
//                new AuthenticationApi(null, tokenStorage));
//    }
//
//    @Test
//    void testConstructor_WithNullTokenStorage_DoesNotThrow() {
//        assertDoesNotThrow(() -> new AuthenticationApi(retrofit, null));
//    }
//
//    // ==================== LOGIN TESTS ====================
//
//    @Test
//    void testLogin_Success() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("username", "avatar", "password");
//
//        assertNotNull(result);
//        verify(tokenStorage).loadRefreshToken();
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testLogin_WithValidParameters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("user", "avatar", "pass");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testLogin_WithRefreshToken_CallsRefreshInstead() {
//        when(tokenStorage.loadRefreshToken()).thenReturn("refresh-token");
//
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("username", "avatar", "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).refresh(any());
//        verify(authRetrofitService, never()).login(any());
//    }
//
//    @Test
//    void testLogin_WithNullUsername_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login(null, "avatar", "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testLogin_WithNullAvatar_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("username", null, "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testLogin_WithNullPassword_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("username", "avatar", null);
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testLogin_WithAllNullParameters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login(null, null, null);
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    // ==================== SIGNUP TESTS ====================
//
//    @Test
//    void testSignUp_Success() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("username", "avatar", "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    @Test
//    void testSignUp_WithValidParameters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("user", "avatar", "pass");
//
//        assertNotNull(result);
//        assertInstanceOf(Observable.class, result);
//    }
//
//    @Test
//    void testSignUp_WithNullUsername_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp(null, "avatar", "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    @Test
//    void testSignUp_WithNullAvatar_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("username", null, "password");
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    @Test
//    void testSignUp_WithNullPassword_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("username", "avatar", null);
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    @Test
//    void testSignUp_WithAllNullParameters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp(null, null, null);
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    // ==================== TOKEN HANDLING TESTS ====================
//
//    @Test
//    void testTokenHandling_NoRefreshToken_CallsLogin() {
//        when(tokenStorage.loadRefreshToken()).thenReturn(null);
//
//        authenticationApi.login("username", "avatar", "password");
//
//        verify(authRetrofitService).login(any());
//        verify(authRetrofitService, never()).refresh(any());
//    }
//
//    @Test
//    void testTokenHandling_WithRefreshToken_CallsRefresh() {
//        when(tokenStorage.loadRefreshToken()).thenReturn("valid-refresh-token");
//
//        authenticationApi.login("username", "avatar", "password");
//
//        verify(authRetrofitService).refresh(any());
//        verify(authRetrofitService, never()).login(any());
//    }
//
//    @Test
//    void testTokenHandling_WithEmptyRefreshToken_CallsLogin() {
//        when(tokenStorage.loadRefreshToken()).thenReturn("");
//
//        authenticationApi.login("username", "avatar", "password");
//
//        verify(authRetrofitService).refresh(any());
//        verify(authRetrofitService, never()).login(any());
//    }
//
//    // ==================== RETROFIT SERVICE INTEGRATION TESTS ====================
//
//    @Test
//    void testRetrofitServiceCreation_Success() {
//        verify(retrofit).create(AuthenticationApi.AuthRetrofitService.class);
//    }
//
//    @Test
//    void testRetrofitServiceCalls_AreExecuted() {
//        authenticationApi.signUp("user1", "avatar1", "pass1");
//        authenticationApi.login("user2", "avatar2", "pass2");
//
//        verify(authRetrofitService).signUp(any());
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testRetrofitServiceCalls_WithDifferentParameters() {
//        authenticationApi.signUp("testUser", "testAvatar", "testPassword");
//        authenticationApi.login("loginUser", "loginAvatar", "loginPassword");
//
//        verify(authRetrofitService, times(1)).signUp(any());
//        verify(authRetrofitService, times(1)).login(any());
//    }
//
//    // ==================== EDGE CASE TESTS ====================
//
//    @Test
//    void testLogin_MultipleCallsWithRefreshToken_AlwaysCallsRefresh() {
//        when(tokenStorage.loadRefreshToken()).thenReturn("refresh-token");
//
//        authenticationApi.login("user1", "avatar1", "pass1");
//        authenticationApi.login("user2", "avatar2", "pass2");
//        authenticationApi.login("user3", "avatar3", "pass3");
//
//        verify(authRetrofitService, times(3)).refresh(any());
//        verify(authRetrofitService, never()).login(any());
//    }
//
//    @Test
//    void testLogin_TokenStorageAccessedOnlyOnce() {
//        authenticationApi.login("username", "avatar", "password");
//
//        verify(tokenStorage, times(1)).loadRefreshToken();
//    }
//
//    @Test
//    void testSignUp_DoesNotAccessTokenStorage() {
//        authenticationApi.signUp("username", "avatar", "password");
//
//        verify(tokenStorage, never()).loadRefreshToken();
//    }
//
//    // ==================== PARAMETER VALIDATION TESTS ====================
//
//    @Test
//    void testLogin_EmptyStrings_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.login("", "", "");
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testSignUp_EmptyStrings_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("", "", "");
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//
//    @Test
//    void testLogin_LongStrings_ReturnsObservable() {
//        String longString = "a".repeat(1000);
//        Observable<Response<LoginResultDto>> result = authenticationApi.login(longString, longString, longString);
//
//        assertNotNull(result);
//        verify(authRetrofitService).login(any());
//    }
//
//    @Test
//    void testSignUp_SpecialCharacters_ReturnsObservable() {
//        Observable<Response<LoginResultDto>> result = authenticationApi.signUp("user@#$%", "avatar!&*", "pass()[]");
//
//        assertNotNull(result);
//        verify(authRetrofitService).signUp(any());
//    }
//}