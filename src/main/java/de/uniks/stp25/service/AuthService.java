package de.uniks.stp25.service;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.UpdateUserDto;
import de.uniks.stp25.model.User;
import io.reactivex.rxjava3.subjects.PublishSubject;

import javax.inject.Inject;
import java.util.Objects;

public class AuthService {
    User user;
    private static int minSizePassword = 8;
    private String errorMessage = "";
    @Inject
     PioneersApiService pioneersApiService;
    @Inject
    TokenStorage tokenStorage;

    //Broadcast the response code or error message for the controller for example#
    //therefore you should subscribe passwordErrorObserver through AuthService
    private PublishSubject<String> passwordErrorObserver = PublishSubject.create();
    private PublishSubject<String> repeatPasswordErrorObserver = PublishSubject.create();
    private PublishSubject<String> usernameObserver = PublishSubject.create();

    @Inject
    public AuthService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }



    //----------------------------------------isValid----------------------------------------//
    public boolean isValid(String user1, String password1, String password2) {
        errorMessage = "";
        //criteria for the password
        boolean emptyUsername = true;
        boolean uppercase = false;
        boolean lowercase = false;
        boolean digits = false;
        boolean special = false;
        boolean minSize = true;
        boolean repeatPassword = true;

        //check if username is empty
        if (user1.length() == 0) {
            emptyUsername = false;
            usernameObserver.onNext("Username cannot be empty\n");
        }
        //check if password is repeated correctly
        if (!password1.equals(password2)) {
            repeatPassword = false;
            repeatPasswordErrorObserver.onNext("Password not repeated correctly\n");
        }
        //check for minimum size of password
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

        if (errorMessage != "") {
            //broadcast the errorMessage for the controller
            passwordErrorObserver.onNext(errorMessage);
        }
        return false;
    }

    //----------------------------------------Sign-Up----------------------------------------//
    public void signUp(String username, String password1, String password2) {
        if (isValid(username, password1, password2)) {
            pioneersApiService.signUp(username, password1).subscribe(response -> {
                if (response.isSuccessful()) {
                    usernameObserver.onNext("Sign-Up successfully");
                    user = new User();
                    user.setName(response.body().name());
                    user.setAvatar(response.body().avatar());
                    user.setId(response.body()._id());
                    user.setStatus(response.body().status());
                } else {
                    //in case of a failed sign-up broadcast the server error-message
                    String errorMessage = response.errorBody().string();
                    JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    passwordErrorObserver.onNext(message);
                }
            }, throwable -> {
                throwable.printStackTrace();
            });
        }
    }

    //----------------------------------------Login----------------------------------------//
    public void login(String username, String password, boolean rememberMe) {
        //check if username or password cannot be empty
        boolean isEmpty = !username.isEmpty() && !password.isEmpty();
        boolean token = tokenStorage.loadToken() != null;

        if (isEmpty || token) {
            pioneersApiService.login(username, password).subscribe(response -> {
                if (response.isSuccessful()) {
                    user = new User();
                    user.setName(response.body().name());
                    user.setAvatar(response.body().avatar());
                    user.setId(response.body()._id());
                    user.setStatus(response.body().status());
                    usernameObserver.onNext("Login successfully");
                    // HIER wird der Access-Token gespeichert
                    tokenStorage.setAccessToken(response.body().accessToken());

                    //--------------------------getUser------------------------//
                    pioneersApiService.getUsers(response.body().accessToken()).subscribe(response2 -> {
                        for (UpdateUserDto dto : response2.body()){
                            System.out.println(dto.name() + "\n");
                        }
                    });
                    //--------------------------getUser------------------------//
                    //save the refresh-token for rememberMe function
                    if (rememberMe) {
                        tokenStorage.saveToken(response.body().refreshToken());
                    }
                } else {
                    //in case of a failed login broadcast the server error-message
                    String errorMessage = response.errorBody().string();
                    JsonObject error = new JsonParser().parseString(errorMessage).getAsJsonObject();
                    String message = error.get("message").getAsString();
                    passwordErrorObserver.onNext(message);
                }
            }, throwable -> {
                throwable.printStackTrace();
            });

        } else {
            //if the username or password is empty then broadcast the error-message
            if (username.length() == 0) {
                usernameObserver.onNext("Username cannot be empty\n");
            }
            if (password.length() == 0) {
                passwordErrorObserver.onNext("Password cannot be empty");
            }
        }
    }

    public TokenStorage getTokenStorage() {
        return tokenStorage;
    }

    public User getUser() {
        return user;
    }

    public PublishSubject<String> getPasswordErrorObserver() {
        return passwordErrorObserver;
    }

    public PublishSubject<String> getRepeatPasswordErrorObserver() {
        return repeatPasswordErrorObserver;
    }

    public PublishSubject<String> getUsernameObserver() {
        return usernameObserver;
    }}
