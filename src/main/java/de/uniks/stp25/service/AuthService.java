package de.uniks.stp25.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;

public class AuthService {
    private final PioneersApiService pioneersApiService;
    private final TokenStorage tokenStorage;

    //Broadcast the response code or error message for the controller for example#
    //therefore you should subscribe passwordErrorObserver through AuthService
    private final PublishSubject<String> passwordErrorObserver = PublishSubject.create();
    private final PublishSubject<String> repeatPasswordErrorObserver = PublishSubject.create();
    private final PublishSubject<String> usernameObserver = PublishSubject.create();

    @Inject
    public AuthService(PioneersApiService pioneersApiService, TokenStorage tokenStorage) {
        this.pioneersApiService = pioneersApiService;
        this.tokenStorage = tokenStorage;
    }

    public AuthService() {
        pioneersApiService = new PioneersApiService(null);
        tokenStorage = new TokenStorage();
    }

    //----------------------------------------isValid----------------------------------------//
    public boolean isValid(String user1, String password1, String password2) {
        String errorMessage = "";
        //criteria for the password
        boolean emptyUsername = true;
        boolean uppercase = false;
        boolean lowercase = false;
        boolean digits = false;
        boolean special = false;
        boolean minSize = true;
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
        //check for minimum size of password
        int minSizePassword = 8;
        if (password1.length() < minSizePassword) {
            minSize = false;
            errorMessage += "Password should be at least " + minSizePassword + " characters\n";
        }
        //check for uppercase,lowercase, digits and special characters
        for (char c : password1.toCharArray()) {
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
        if (uppercase && lowercase && digits && special && minSize && repeatPassword && emptyUsername) {
            return true;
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

        if (!errorMessage.isEmpty()) {
            //broadcast the errorMessage for the controller
            passwordErrorObserver.onNext(errorMessage);
        }
        return false;
    }

    //----------------------------------------Sign-Up----------------------------------------//
    public void signUp(String username, String password1, String password2, String avatar) {
        if (isValid(username, password1, password2)) {
            pioneersApiService.signUp(username, avatar, password1).subscribe(response -> {
                if (response.isSuccessful()) {
                    usernameObserver.onNext("Sign-Up successfully");

                    //save accessToken
                    assert response.body() != null;
                    tokenStorage.setAccessToken(response.body().accessToken());
                    tokenStorage.setUserId(response.body()._id());
                    tokenStorage.setAvatar(response.body().avatar());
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
            pioneersApiService.login(username, avatar, password).subscribe(response -> {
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

                    usernameObserver.onNext("Login successfully");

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


}
