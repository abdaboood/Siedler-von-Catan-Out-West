package de.uniks.stp25.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

}
