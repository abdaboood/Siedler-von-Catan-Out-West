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


    }

    public void exampleTest() {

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
