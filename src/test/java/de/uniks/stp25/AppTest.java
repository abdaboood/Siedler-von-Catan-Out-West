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

//        testAuthScreen();


    }

    public void exampleTest() {

    }

    public void testAuthScreen() {
        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");

        Button pressAnyButton = lookup("#pressAnyButton").query();
        clickOn(pressAnyButton);


        //**************** OptionScreen ***************************

        Button loginButton = lookup("#loginButton").query();
        clickOn(loginButton);


        //**************** LoginScreen ***************************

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


        //**************** OptionScreen ***************************

        Button signUpButton = lookup("#signUpButton").query();
        clickOn(signUpButton);


        //**************** SignUpScreen ***************************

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


        //**************** OptionScreen ***************************

        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");
    }
}
