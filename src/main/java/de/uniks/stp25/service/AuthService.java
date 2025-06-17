package de.uniks.stp25.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.LOGIN_SUCCESSFUL;

public class AuthService {
    private static final int minSizePassword = 8;
    private final UsersApi usersApi;
    private final TokenStorage tokenStorage;
    private final AuthenticationApi authenticationApi;


    //Broadcast the response code or error message for the controller for example#
    //therefore you should subscribe passwordErrorObserver through AuthService
    private final PublishSubject<String> passwordErrorObserver = PublishSubject.create();
    private final PublishSubject<String> repeatPasswordErrorObserver = PublishSubject.create();
    private final PublishSubject<String> usernameObserver = PublishSubject.create();

    @Inject
    public AuthService(TokenStorage tokenStorage, AuthenticationApi authenticationApi, UsersApi usersApi) {
        this.tokenStorage = tokenStorage;
        this.authenticationApi = authenticationApi;
        this.usersApi = usersApi;
    }

//    @Inject
//    public AuthService() {
//        tokenStorage = new TokenStorage();
//        pioneersApiService = new PioneersApiService(tokenStorage);
//
//    }

    //----------------------------------------isValid----------------------------------------//
    public boolean isValid(String user1, String password1, String password2) {
        String errorMessage = "";
        //criteria for the password
        boolean emptyUsername = true;
        boolean repeatPassword = true;

        //check if username is empty
        if (user1.isEmpty()) {
            emptyUsername = false;
            usernameObserver.onNext("Username cannot be empty\n");
        }
        //check if password is repeated correctly
        if (!password1.equals(password2)) {
            repeatPassword = false;
            repeatPasswordErrorObserver.onNext("Password not repeated correctly\n");
        }

        errorMessage += passwordIsValid(password1);
        if (errorMessage.isEmpty() && repeatPassword && emptyUsername) {
            return true;
        }

        if (!errorMessage.isEmpty()) {
            //broadcast the errorMessage for the controller
            passwordErrorObserver.onNext(errorMessage);
        }
        return false;
    }
    public String passwordIsValid(String password) {
        String errorMessage = "";
        //criteria for the password
        boolean uppercase = false;
        boolean lowercase = false;
        boolean digits = false;
        boolean special = false;
        boolean minSize = true;

        //check for minimum size of password
        if (password.length() < minSizePassword) {
            minSize = false;
            errorMessage += "Password should be at least " + minSizePassword + " characters\n";
        }

        //check for uppercase,lowercase, digits and special characters
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercase = true;
            }
            if (Character.isLowerCase(c)) {
                lowercase = true;
            }
            if (Character.isDigit(c)) {
                digits = true;
            }
            if (!Character.isLetterOrDigit(c)) {
                special = true;
            }
        }
        if (uppercase && lowercase && digits && special && minSize) {
            return "";
        } else {
            if (!uppercase) {
                errorMessage += "Password should contain one letter in Uppercase\n";
            }
            if (!lowercase) {
                errorMessage += "Password should contain one letter in Lowercase\n";
            }
            if (!digits) {
                errorMessage += "Password should contain one digit\n";
            }
            if (!special) {
                errorMessage += "Password should contain one special character\n";
            }
        }
        return errorMessage;
    }

    //----------------------------------------Sign-Up----------------------------------------//
    public void signUp(String username, String password1, String password2, String avatar) {
        if (isValid(username, password1, password2)) {
             Disposable Observable = authenticationApi.signUp(username, avatar, password1).subscribe(response -> {
                if (response.isSuccessful()) {
                    //fixing potential conflict between new user and former "remember-me" feature
                    if (Objects.nonNull(tokenStorage.loadRefreshToken())) tokenStorage.removeRefreshToken();

                    //login with the new username and password
                    login(username, password1, false, avatar);

                    //save accessToken
                    assert response.body() != null;
                    tokenStorage.setAccessToken(response.body().accessToken());
                    tokenStorage.setUserId(response.body()._id());
                } else {
                    //in case of a failed sign-up broadcast the server error-message
                    assert response.errorBody() != null;
                    String errorMessage = response.errorBody().string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    passwordErrorObserver.onNext(message);
                }
            }, Throwable::printStackTrace);
        }
    }

    //----------------------------------------Login----------------------------------------//
    public void login(String username, String password, boolean rememberMe, String avatar) {
        //check if username or password cannot be empty
        boolean isEmpty = !username.isEmpty() && !password.isEmpty();
        boolean token = tokenStorage.loadRefreshToken() != null;

        if (isEmpty || token) {
            authenticationApi.login(username, avatar, password).subscribe(response -> {
                if (response.isSuccessful()) {
                    //save accessToken
                    assert response.body() != null;
                    tokenStorage.setAccessToken(response.body().accessToken());
                    tokenStorage.setUserId(response.body()._id());

                    if (response.body().avatar() != null) {
                        tokenStorage.setAvatar(response.body().avatar());
                    } else {
                        tokenStorage.setAvatar(Constants.QUESTION_PATH);
                    }

                    usernameObserver.onNext(LOGIN_SUCCESSFUL);

                    //set online status on "online"
                    usersApi.patchUser(response.body()._id(), null, "online", null, null).subscribe();


                    //save the refresh-token for rememberMe function
                    if (rememberMe) {
                        tokenStorage.saveRefreshToken(response.body().refreshToken());
                    }
                } else {
                    //in case of a failed login broadcast the server error-message
                    assert response.errorBody() != null;
                    String errorMessage = response.errorBody().string();
                    JsonObject error = JsonParser.parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    passwordErrorObserver.onNext(message);
                }
            }, Throwable::printStackTrace);

        } else {
            //if the username or password is empty then broadcast the error-message
            if (username.isEmpty()) {
                usernameObserver.onNext("Username cannot be empty\n");
            }
            if (password.isEmpty()) {
                passwordErrorObserver.onNext("Password cannot be empty");
            }
        }
    }

    public PublishSubject<String> getPasswordErrorObserver() {
        return passwordErrorObserver;
    }

    public PublishSubject<String> getRepeatPasswordErrorObserver() {
        return repeatPasswordErrorObserver;
    }

    public PublishSubject<String> getUsernameObserver() {
        return usernameObserver;
    }

    //----------------------------------------Logout----------------------------------------//

    public void logout(boolean forgetMe, Runnable onSuccess, Consumer<Throwable> onError) {
        String userId = tokenStorage.getUserId();

        if (userId != null) {
            usersApi.patchUser(userId, null, "offline", null, null)
                    .subscribe(response -> {
                        if (!response.isSuccessful()) {
                            onError.accept(new RuntimeException("Logout fehlgeschlagen mit Code: " + response.code()));
                            return;
                        }

                        // delete user session on server
                        clearLocalSession(forgetMe);
                        onSuccess.run();
                    }, onError);
        } else {

            clearLocalSession(forgetMe);
            onSuccess.run();
        }
    }

    private void clearLocalSession(boolean forgetMe) {
        tokenStorage.setAccessToken(null);
        tokenStorage.setUserId(null);
        if (forgetMe) {
            tokenStorage.removeRefreshToken();
        }
    }
}
