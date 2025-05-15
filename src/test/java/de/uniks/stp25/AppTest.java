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
        //**************** WelcomeScreen ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");

        Button pressAnyButton = lookup("#pressAnyButton").query();
        clickOn(pressAnyButton);


        //**************** AuthScreen - Option ***************************

        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
        Button loginButton = lookup("#loginButton").query();
        clickOn(loginButton);


        //**************** AuthScreen - LoginScreen ***************************

        TextField username = lookup("#usernameField").query();
        PasswordField password = lookup("#passwordField").query();
        Button login = lookup("#loginButton").query();
        Button returnButton = lookup("#returnButton").query();

        clickOn(username).write("userTest");
        clickOn(password).write("passwordTest");

        Assertions.assertEquals("userTest", username.getText());
        Assertions.assertEquals("passwordTest", password.getText());

        clickOn(login);
        clickOn(returnButton);


        //**************** AuthScreen - Option ***************************

        Button signUpButton = lookup("#signUpButton").query();
        clickOn(signUpButton);


        //**************** AuthScreen - SignUp ***************************

        username = lookup("#usernameField").query();
        password = lookup("#passwordField").query();
        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
        Button signUp = lookup("#signUpButton").query();
        returnButton = lookup("#returnButton").query();

        clickOn(username).write("userTest");
        clickOn(password).write("passwordTest");
        clickOn(repeatPassword).write("passwordTest");

        Assertions.assertEquals("userTest", username.getText());
        Assertions.assertEquals("passwordTest", password.getText());
        Assertions.assertEquals("passwordTest", repeatPassword.getText());

        clickOn(signUp);
        clickOn(returnButton);


        //**************** AuthScreen ***************************

        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
    }
}
