package de.uniks.stp25;

import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

public class AppTest extends ApplicationTest {
    private App app;
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        app = new App();
        try {
            app.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testApp() {
        // TODO implement
        //Assertions.assertEquals(stage.getTitle(), "Out West");

        /*TODO
         * die Entwickler koennen hier ihre GUI Test aufrufen,
         * welche sie selber zuvor deklariert und ausformuliert haben
         *
         * Vor einem PR bitte auskommentieren, siehe unten Beispiel
         *
         * */

        //exampleTest();

        //testAuthScreen();

        //testMainScreen();
    }

    public void exampleTest() {}

    public void testMainScreen() {
        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");

        TextField messageField = lookup("#messageField").query();
        clickOn(messageField).write("Test message");
        Assertions.assertEquals("Test message", messageField.getText());
        clickOn("#sendMessageButton");

        //// Create-Game Test
        clickOn("#newGameButton");
        clickOn("#gameNameField").write("TestGame");
        clickOn("#playerCount").clickOn("2");
        clickOn("#playerCount").clickOn("1");
        Assertions.assertFalse(lookup("#passwordField").query().isVisible());
        clickOn("#playerCount").clickOn("2");
        clickOn("#passwordCheckBox");
        Assertions.assertTrue(lookup("#passwordField").query().isVisible());
        clickOn("#passwordField").write("TestPassword");
        clickOn("#createGameButton");
        clickOn("#passwordCheckBox");
        Assertions.assertFalse(lookup("#passwordField").query().isVisible());
        clickOn("#returnButton");

        //// Join-Game Test
        clickOn("#joinGameButton");
        clickOn("#lobbyPasswordField").write("TestPassword");
        clickOn("#joinButton");
        clickOn("#returnButton");

        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");
    }

    public void testAuthScreen() {
        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");

        TextField username = lookup("#usernameField").query();
        PasswordField password = lookup("#passwordField").query();
        Button signIn = lookup("#signInButton").query();
        ToggleButton signUp = lookup("#signUpToggleButton").query();
        CheckBox rememberMe = lookup("#rememberMeCheckBox").query();

        clickOn(username).write("userTest");
        clickOn(password).write("passwordTest");

        Assertions.assertEquals("userTest", username.getText());
        Assertions.assertEquals("passwordTest", password.getText());

        clickOn(signIn);

        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected());

        clickOn(signUp);

        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");

        username = lookup("#usernameField").query();
        password = lookup("#passwordField").query();
        PasswordField password2 = lookup("#repeatPasswordField").query();
        ToggleButton signIn2 = lookup("#signInToggleButton").query();
        Button signUp2 = lookup("#signUpButton").query();
        rememberMe = lookup("#rememberMeCheckBox").query();


        clickOn(username).write("userTest");
        clickOn(password).write("passwordTest");
        clickOn(password2).write("passwordTest");

        Assertions.assertEquals("userTest", username.getText());
        Assertions.assertEquals("passwordTest", password.getText());
        Assertions.assertEquals("passwordTest", password2.getText());

        clickOn(signUp2);

        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected());

        clickOn(signIn2);

    }
}
