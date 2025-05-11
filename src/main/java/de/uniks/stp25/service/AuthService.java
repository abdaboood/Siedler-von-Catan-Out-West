package de.uniks.stp25.service;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.model.User;
import io.reactivex.rxjava3.subjects.PublishSubject;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthService {
    User user;
    private static int minSizePassword = 8;
    private String errorMessage = "";
    private PioneersApiService pioneersApiService;

    //Broadcast the response code or error message for the controller for example#
    //therefore you should subscribe publishSubject through AuthService
    private PublishSubject<String> publishSubject = PublishSubject.create();

    public AuthService(PioneersApiService pioneersApiService) {
        this.pioneersApiService = pioneersApiService;
    }

    public AuthService() {
        pioneersApiService = new PioneersApiService();
    }

    public boolean isValid(String user1, String password1, String password2) {
        errorMessage = "";
        //criteria for the password
        boolean uppercase = false;
        boolean lowercase = false;
        boolean digits = false;
        boolean special = false;
        boolean minSize = true;
        boolean repeatPassword = true;

        //check if password is repeated correctly
        if (!password1.equals(password2)) {
            repeatPassword = false;
            errorMessage += "Password not repeated correctly\n";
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
        if (uppercase && lowercase && digits && special && minSize && repeatPassword) {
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
        return false;
    }

    public void createUser(String username, String password1, String password2) {
        if (isValid(username, password1, password2)) {
            pioneersApiService.createUser(username, password1, new Callback<LoginResultDto>() {
                @Override
                public void onResponse(Call<LoginResultDto> call, Response<LoginResultDto> response) {
                    if(response.isSuccessful()){
                        //create a new User with the response body
                        publishSubject.onNext("Sign-Up successfully");
                        user = new User();
                        user.setName(response.body().name());
                        user.setAvatar(response.body().avatar());
                        user.setId(response.body()._id());
                        user.setStatus(response.body().status());
                    }else {
                        switch (response.code()) {
                            case 400:
                                publishSubject.onNext("Invalid username or password");
                                break;
                            case 409:
                                publishSubject.onNext("Username already exist");
                                break;
                            case 429:
                                publishSubject.onNext("Rate Limit reached");
                                break;
                        }
                    }
                }

                @Override
                public void onFailure(Call<LoginResultDto> call, Throwable throwable) {
                    publishSubject.onNext("Connection to Server failed\n");
                }
            });
        } else {
            //in the case that the validation fails the errorMessage should be broadcast
            publishSubject.onNext(errorMessage);
        }
    }

    public User getUser() {
        return user;
    }

    public PublishSubject<String> getPublishSubject() {
        return publishSubject;
    }

}
