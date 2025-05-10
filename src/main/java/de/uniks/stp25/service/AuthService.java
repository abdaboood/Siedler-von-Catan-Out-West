package de.uniks.stp25.service;

public class AuthService {
    private static int minSizePassword = 8;
    private static String errorMessage = "";

    public boolean isValid(String user1, String password1, String password2) {
        //---------TODO----------//
        //check if username is already used
        //---------TODO----------//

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
                errorMessage += "Password should contain one letter in Uppercase";
            }
            if (!lowercase) {
                errorMessage += "Password should contain one letter in Lowercase";
            }
            if (!digits) {
                errorMessage += "Password should contain one digit";
            }
            if (!special) {
                errorMessage += "Password should contain one special character";
            }
        }
        return false;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

}
