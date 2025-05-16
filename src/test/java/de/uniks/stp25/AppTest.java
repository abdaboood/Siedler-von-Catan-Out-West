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

        // 1. Fehlerhaften Login simulieren (um PopOver zu testen)
        clickOn(username).write("wrongUser");
        clickOn(password).write("wrongPassword");

        // RememberMe anklicken
        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox sollte aktiviert sein");

        clickOn(login);
        clickOn(login);
        clickOn(login);

        // Auf PopOver warten
        sleep(3000);

        // PopOver prüfen - controlsfx PopOver hat StyleClass "popover"
        boolean popOverVisible = lookup(".popover").tryQuery().isPresent();
        Assertions.assertTrue(popOverVisible, "PopOver sollte bei fehlerhaftem Login sichtbar sein");

        // Optional: Text im PopOver prüfen
        Label popOverLabel = lookup(".popover .label").query();
        Assertions.assertTrue(popOverLabel.getText().toLowerCase().contains("invalid"),
                "PopOver-Text sollte Fehlernachricht enthalten");

        // PopOver schließen oder zurück gehen
        clickOn(returnButton);
        clickOn(returnButton);
        clickOn(returnButton);

        //**************** AuthScreen - Option ***************************

        // SignUp Test ebenfalls möglich:
        Button signUpButton = lookup("#signUpButton").queryButton();
        clickOn(signUpButton);

        //**************** AuthScreen - SignUp ***************************

        username = lookup("#usernameField").query();
        password = lookup("#passwordField").query();
        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
        Button signUp = lookup("#signUpButton").queryButton();
        returnButton = lookup("#returnButton").queryButton();

        clickOn(username).write("newUser");
        clickOn(password).write("newPassword");
        clickOn(repeatPassword).write("newPassword");

        clickOn(signUp);
        clickOn(signUp);
        clickOn(signUp);

        // PopOver prüfen - controlsfx PopOver hat StyleClass "popover"
        var popOvers = lookup(".popover").queryAll();
        Assertions.assertTrue(popOvers.size() >= 2, "Es sollten mindestens zwei PopOvers angezeigt werden");
        sleep(5000);

        Assertions.assertTrue(popOverVisible, "PopOver sollte bei fehlerhaftem Login sichtbar sein");

        clickOn(returnButton);

        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
    }
}
