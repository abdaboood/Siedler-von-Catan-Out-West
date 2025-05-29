package de.uniks.stp25;

import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class AppTest extends ApplicationTest {
    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        App app = new App();
        app.start(stage);
    }


    @Test
    public void testApp() {
        // TODO implement

        /*TODO
         * die Entwickler koennen hier ihre GUI Test aufrufen,
         * welche sie selber zuvor deklariert und ausformuliert haben
         *
         * Vor einem PR bitte auskommentieren, siehe unten Beispiel
         *
         * */

        musicPlayerTest();
//        testAuthScreen();
//        testMainScreen();
    }

    public void testAuthScreen() {
        //**************** WelcomeScreen ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");

        Button pressAnyButton = lookup("#pressAnyButton").queryButton();
        clickOn(pressAnyButton);

        //**************** AuthScreen - Option ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
        Button loginButton = lookup("#loginButton").queryButton();
        clickOn(loginButton);

        //**************** AuthScreen - LoginScreen ***************************

        TextField username = lookup("#usernameField").query();
        PasswordField password = lookup("#passwordField").query();
        CheckBox rememberMe = lookup("#rememberMeButton").query();
        Button login = lookup("#loginButton").queryButton();
        Button returnButton = lookup("#returnButton").queryButton();

        clickOn(username).write("wrongUser");
        clickOn(password).write("wrongPassword");

        // click on RememberMe
        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox has to be activated");

        clickOn(login);

        // wait for popOver
        sleep(1000);

        // test PopOver  - controlsfx PopOver has StyleClass "popover"
        boolean popOverVisible = lookup(".popover").tryQuery().isPresent();
        Assertions.assertTrue(popOverVisible, "PopOver has to be visible");

        // Optional: Text im PopOver testing
        Label popOverLabel = lookup(".popover .label").query();
        Assertions.assertTrue(popOverLabel.getText().toLowerCase().contains("invalid"),
                "PopOver-Text has to have error Messages");

        // close PopOver or return
        clickOn(returnButton);
        clickOn(returnButton);
        clickOn(returnButton);

        sleep(1000);
        //**************** AuthScreen - Option ***************************

        Button signUpButton = lookup("#signUpButton").queryButton();
        clickOn(signUpButton);

        //**************** AuthScreen - SignUp ***************************

        username = lookup("#usernameField").query();
        password = lookup("#passwordField").query();
        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
        Button signUp = lookup("#signUpButton").queryButton();
        returnButton = lookup("#returnButton").queryButton();

        clickOn(username).write("newUasser");
        clickOn(password).write("newpassword");
        clickOn(repeatPassword).write("newpassword");

        clickOn(signUp);


        // PopOver testing - controlsfx PopOver has StyleClass "popover"
        boolean popOver = lookup(".popover").tryQuery().isPresent();
        sleep(1000);

        Assertions.assertTrue(popOver, "PopOver has to be visible");

        // Optional: Text im PopOver testing
        popOverLabel = lookup(".popover .label").query();
        Assertions.assertEquals(popOverLabel.getText(), """
                Password should contain one letter in Uppercase
                Password should contain one digit
                Password should contain one special character
                """);

        doubleClickOn(password);
        doubleClickOn(password);
        eraseText(password.getText().length());
        write("@Password123");
        clickOn(signUp);
        clickOn(signUp);
        clickOn(signUp);

        popOver = lookup(".popover").tryQuery().isPresent();
        Assertions.assertTrue(popOver, "PopOver sollte aktiviert sein");
        popOverLabel = lookup(".popover .label").query();
        Assertions.assertEquals(popOverLabel.getText(), "Password not repeated correctly\n");
        doubleClickOn(repeatPassword).write("Password123");

        Label left = lookup("#leftLabel").query();
        Label right = lookup("#rightLabel").query();

        clickOn(right);
        clickOn(left);

        clickOn(signUp);
        clickOn(signUp);
        clickOn(signUp);

        clickOn(returnButton);

        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
    }



    public void testMainScreen() {
        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");

        TextField messageField = lookup("#messageField").query();
        clickOn(messageField).write("Test message");
        Assertions.assertEquals("Test message", messageField.getText());
        clickOn("#sendMessageButton");

        //// Create-Game Test
        clickOn("#createGameButton");
        clickOn("#gameNameField").write("TestGame");
        clickOn("#passwordField").write("TestPassword");
        Assertions.assertFalse(lookup("#visiblePasswordField").query().isVisible());
        clickOn("#showPasswordCheckBox");
        Assertions.assertTrue(lookup("#visiblePasswordField").query().isVisible());

        TextField passwordField = lookup("#passwordField").query();
        Assertions.assertEquals("TestPassword", passwordField.getText());
        clickOn("#returnButton");

        //// Main Settings -Game Test
        clickOn("#settingsButton");
        TextField userNameField = lookup("#usernameField").query();
        clickOn(userNameField).write("TestName");
        Assertions.assertEquals("TestName", userNameField.getText());
        clickOn("#firstPasswordField").write("TestPassword");
        clickOn("#secondPasswordField").write("TestPassword");
        Assertions.assertTrue(lookup("#firstPasswordField").query().isVisible());
        Assertions.assertTrue(lookup("#secondPasswordField").query().isVisible());
        Assertions.assertFalse(lookup("#stVisiblePasswordField").query().isVisible());
        Assertions.assertFalse(lookup("#ndVisiblePasswordField").query().isVisible());

        clickOn("#showPasswordCheckBox");
        Assertions.assertFalse(lookup("#firstPasswordField").query().isVisible());
        Assertions.assertFalse(lookup("#secondPasswordField").query().isVisible());
        Assertions.assertTrue(lookup("#stVisiblePasswordField").query().isVisible());
        Assertions.assertTrue(lookup("#ndVisiblePasswordField").query().isVisible());

        clickOn("#discardButton");

        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");
    }



    public void musicPlayerTest() {

        // wait for other testClasses to finish
        WaitForAsyncUtils.waitForFxEvents();
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);

        assertFalse(lookup("#musicPopUp").query().isVisible());
        assertTrue(lookup("#musicPopUp").query().isDisabled());

        // open PopUp
        clickOn("#musicButton");

        // stop/play music
        clickOn("#stopMusicImage");
        WaitForAsyncUtils.sleep(1, TimeUnit.SECONDS);

        clickOn("#stopMusicImage");

        // last/next music
        clickOn("#lastTrackButton");
        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);

        clickOn("#lastTrackButton");
        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);

        clickOn("#nextTrackButton");

        // mute/unmute
        clickOn("#muteButton");
        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);

        clickOn("#muteButton");

        // close PopUp
        clickOn("#musicButton");
        assertFalse(lookup("#musicPopUp").query().isVisible());
        assertTrue(lookup("#musicPopUp").query().isDisabled());
    }
}
