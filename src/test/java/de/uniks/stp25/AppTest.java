package de.uniks.stp25;

import de.uniks.stp25.ws.ClientEndpoint;
import javafx.scene.control.*;
import javafx.stage.Stage;
import kong.unirest.core.MockClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.testfx.framework.junit5.ApplicationTest;

import java.net.URI;


public class AppTest extends ApplicationTest {
    private App app;
    private Stage stage;

    private MockClient mock;
//    private ClientEndpoint clientEndpoint = Mockito.spy(new ClientEndpoint("wss://localhost"));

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


    private void setupMock() throws Throwable {
        mock = MockClient.register();
//        Mockito.doNothing().when(clientEndpoint).connect();
//        Mockito.doCallRealMethod().when(clientEndpoint).onMessage(Mockito.anyString());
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

        //testMainScreen();
    }

    public void exampleTest() {}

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

        // Auf PopOver warten
        sleep(1000);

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

        sleep(1000);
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

        clickOn(username).write("newUasser");
        clickOn(password).write("newpassword");

        clickOn(signUp);


        // PopOver prüfen - controlsfx PopOver hat StyleClass "popover"
        boolean popOver = lookup(".popover").tryQuery().isPresent();
        sleep(1000);

        Assertions.assertTrue(popOver, "PopOver sollte bei fehlerhaftem Login sichtbar sein");

        // Optional: Text im PopOver prüfen
        popOverLabel = lookup(".popover .label").query();
        Assertions.assertEquals(popOverLabel.getText(),"Password should contain one letter in Uppercase\n" +
                        "Password should contain one digit\n" +
                        "Password should contain one special character\n");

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
        Assertions.assertEquals(popOverLabel.getText(),"Password not repeated correctly\n");
        doubleClickOn(repeatPassword).write("@Password123");
        clickOn(signUp);
        clickOn(signUp);
        clickOn(signUp);

//        clickOn(returnButton);

//        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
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
}
