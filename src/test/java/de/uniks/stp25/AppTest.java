package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.dto.LoginResultDto;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.testfx.util.WaitForAsyncUtils;
import retrofit2.Response;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;


public class AppTest extends ApplicationTest {
    private Stage stage;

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

        /*TODO
         * die Entwickler koennen hier ihre GUI Test aufrufen,
         * welche sie selber zuvor deklariert und ausformuliert haben
         *
         * Vor einem PR bitte auskommentieren, siehe unten Beispiel
         *
         * */

        musicPlayerTest();
        testAuthScreen();
        //testMainScreen();
    }

    public void testAuthScreen() {
        //**************** WelcomeScreen ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");
        StackPane root = lookup("#root").query();
        clickOn(root);

        Button pressAnyButton = lookup("#pressAnyButton").queryButton();
        sleep(3500);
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
        root = lookup("#root").query();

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

        doubleClickOn(root);

        // close PopOver or return
        clickOn(returnButton);

        loginButton = lookup("#loginButton").query();
        clickOn(loginButton);

        username = lookup("#usernameField").query();
        password = lookup("#passwordField").query();
        rememberMe = lookup("#rememberMeButton").query();
        login = lookup("#loginButton").query();

        root = lookup("#root").query();
        clickOn(root);
        clickOn(username).write("Basad");
        clickOn(password).write("@Password123");
        clickOn(rememberMe);
        clickOn(login);

        sleep(5000);


        //**************** MainScreen ***************************
        testLogoutPopup_returnKeepsMainScreen();
        testLogoutPopup_changeToWelcomeScreen();

        //**************** WelcomeScreen ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - WelcomeScreen");
        root = lookup("#root").query();
        clickOn(root);

        pressAnyButton = lookup("#pressAnyButton").queryButton();
        sleep(3500);
        clickOn(pressAnyButton);

        //**************** AuthScreen - Option ***************************
        Assertions.assertEquals(stage.getTitle(), "Out West - AuthScreen");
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

        root = lookup("#root").query();
        clickOn(root);

        clickOn(signUp);

        popOver = lookup(".popover").tryQuery().isPresent();
        Assertions.assertTrue(popOver, "PopOver sollte aktiviert sein");
        popOverLabel = lookup(".popover .label").query();
        Assertions.assertEquals(popOverLabel.getText(), "Password not repeated correctly\n");
        doubleClickOn(repeatPassword).write("Password123");

// count = 5 → click right → count = 1 (sonst-Zweig)
        for (int i = 0; i < 6; i++) clickOn("#rightLabel");

// count = 1 → click left → count = 5 (sonst-Zweig)
        for (int i = 0; i < 2; i++) clickOn("#leftLabel");


        clickOn(signUp);

        clickOn(root);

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

        Assertions.assertTrue(lookup("#forgetMeCheckBox").tryQuery().isPresent());
        clickOn("#forgetMeCheckBox");

        Assertions.assertTrue(lookup("#logoutButtonPopup").tryQuery().isPresent());
        clickOn("#logoutButtonPopup");

        WaitForAsyncUtils.waitForFxEvents();
        Assertions.assertEquals("Out West - WelcomeScreen", stage.getTitle());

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
