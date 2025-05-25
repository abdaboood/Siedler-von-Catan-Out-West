package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import retrofit2.Response;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;


public class AppTest extends ApplicationTest {
    private Stage stage;

    //    private ClientEndpoint clientEndpoint = Mockito.spy(new ClientEndpoint("wss://localhost"));

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        App app = new App();
        try {
            stage.setMaximized(true);
// oder
            stage.setWidth(1280);
            stage.setHeight(720);
            app.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @BeforeEach
    public void setUp() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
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
        Assertions.assertEquals(popOverLabel.getText(),"Password not repeated correctly\n");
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


    public void testLogoutPopup_returnKeepsMainScreen() {
        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");

        clickOn("#logoutButton");

        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());

        clickOn("#returnButton");


        Assertions.assertFalse(lookup("#contentBox").tryQuery().isPresent(), "Confirm dialog sollte verschwunden sein");

        // we stay in MainScreen
        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");

    }


    public void testLogoutPopup_changeToWelcomeScreen() {

        Assertions.assertEquals(stage.getTitle(), "Out West - MainScreen");

        clickOn("#logoutButton");

        waitForFxEvents();
        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());

        Assertions.assertTrue(lookup("#logoutButtonPopup").tryQuery().isPresent());
        clickOn("#logoutButtonPopup");

        WaitForAsyncUtils.waitForFxEvents();
        Assertions.assertEquals("Out West - WelcomeScreen", stage.getTitle());

    }

}

