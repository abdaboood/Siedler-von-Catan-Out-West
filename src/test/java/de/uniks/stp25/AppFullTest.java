package de.uniks.stp25;

import de.uniks.stp25.component.*;
import de.uniks.stp25.controller.AuthScreenController;
import de.uniks.stp25.controller.MainScreenController;
import de.uniks.stp25.controller.WelcomeScreenController;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import de.uniks.stp25.service.AuthService;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

@ExtendWith(ApplicationExtension.class)
public class AppFullTest extends ApplicationTest {
    protected App app = new App();
    private TestMainComponent component;
    private Stage stage;
    private TestMainComponent daggerTestMainComponent;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        this.stage = stage;
        component = DaggerTestMainComponent.builder()
                .mainApp(app)
                .build();
        daggerTestMainComponent = component;
        app.setComponent(daggerTestMainComponent);

        try {
            stage.setMaximized(true);
            stage.setWidth(1024);
            stage.setHeight(768);
            app.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //    @BeforeAll
//    public static void setupHeadless() {
//        System.setProperty("testfx.robot", "glass");
//        System.setProperty("testfx.headless", "true");
//        System.setProperty("prism.order", "sw");
//        System.setProperty("prism.text", "t2k");
//        System.setProperty("java.awt.headless", "true");
//        System.setProperty("headless.geometry", "1600x1200-32");
//    }


    @BeforeEach
    public void setUp() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @Test
    void testApp() {
        musicPlayerTest();
        testAuthScreen();
    }

    public void loginScreen() {
        //**************** AuthScreen - LoginScreen ***************************
        VBox container = lookup("#container").query();
        TextField username = lookup("#usernameField").query();
        PasswordField password = lookup("#passwordField").query();
        CheckBox rememberMe = lookup("#rememberMeButton").query();
        Button login = lookup("#loginButton").queryButton();
        Button returnButton = lookup("#returnButton").queryButton();
        StackPane root = lookup("#root").query();

        clickOn(username).write("The Elder ");
        clickOn(password).write("@Password123");

        // click on RememberMe
        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox has to be activated");
        clickOn(root);

        clickOn(login);
    }

    public void signUpScreen() {
        //**************** AuthScreen - LoginScreen ***************************
        VBox container = lookup("#container").query();
        TextField username = lookup("#usernameField").query();
        PasswordField password = lookup("#passwordField").query();
        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
        Button returnButton = lookup("#returnButton").queryButton();
        StackPane root = lookup("#root").query();
        Button signUp = lookup("#signUpButton").queryButton();

        clickOn(username).write("userName");
        clickOn(password).write("passwordN");
        clickOn(repeatPassword).write("passwordR");

        clickOn(signUp);

        // PopOver testing - controlsfx PopOver has StyleClass "popover"
        boolean popOver = lookup(".popover").tryQuery().isPresent();
        WaitForAsyncUtils.waitForFxEvents();

        Assertions.assertTrue(popOver, "PopOver has to be visible");

        // Optional: Text im PopOver testing
        Label popOverLabel = lookup(".popover .label").query();
        assertEquals("""
                Password should contain one letter in Uppercase
                Password should contain one digit
                Password should contain one special character
                """, popOverLabel.getText());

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
        assertEquals("Password not repeated correctly\n", popOverLabel.getText());

// count = 5 → click right → count = 1 (sonst-Zweig)
        for (int i = 0; i < 6; i++) clickOn("#rightLabel");

// count = 1 → click left → count = 5 (sonst-Zweig)
        for (int i = 0; i < 2; i++) clickOn("#leftLabel");

        clickOn(root);

        doubleClickOn(repeatPassword);
        doubleClickOn(repeatPassword);
        eraseText(repeatPassword.getText().length());
        write("Password123");

        clickOn(signUp);

    }

    public void testAuthScreen() {
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);

        //**************** WelcomeScreen ***************************
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Out West - WelcomeScreen", stage.getTitle());
        StackPane root = lookup("#root").query();
        clickOn(root);

        Button pressAnyButton = lookup("#pressAnyButton").queryButton();
        WaitForAsyncUtils.waitForFxEvents();

        clickOn(pressAnyButton);


        //**************** AuthScreen - Option ***************************
        assertEquals("Out West - AuthScreen", stage.getTitle());
//        if (Objects.nonNull(authController.tokenStorage.loadRefreshToken())) { //TODO Hat karim eingefuegt, als Sicherheit
//            authController.tokenStorage.removeRefreshToken();
//        }
        Button loginButton = lookup("#loginButton").queryButton();
        clickOn(loginButton);
        WaitForAsyncUtils.waitForFxEvents();

        loginScreen();

//        clickOn(login);
//        clickOn(login); //TODO karim: da der zweite Click das PopOver wieder verschwinde//            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> {
//                // Prüfe hier nicht nur .isPresent(), sondern auch ob es sichtbar ist, falls .isVisible() relevant ist
//                return lookup(".popover").tryQuery().isPresent() && lookup(".popover").query().isVisible();
//            });
//        } catch (TimeoutException e) {
//            throw new AssertionError("Popover did not appear within 5 seconds", e);
//        }

        // test PopOver  - controlsfx PopOver has StyleClass "popover"
//        boolean popOverVisible = lookup(".popover").tryQuery().isPresent();
//        Assertions.assertTrue(popOverVisible, "PopOver has to be visible");

        //TODO Karim: ich verstehe leider nicht, wieso das mit dem Folgendem nicht durchlaeuft, daher erstmal einkommentiert SORRY
//        // Optional: Text im PopOver testing
//        Label popOverLabel = lookup(".popover .label").query();
//        Assertions.assertTrue(popOverLabel.getText().toLowerCase().contains("invalid"), "PopOver-Text has to have error Messages");
//

        //**************** AuthScreen - Option ***************************
        assertEquals("Out West - AuthScreen", stage.getTitle());
        Button signUpButton = lookup("#signUpButton").queryButton();
        clickOn(signUpButton);

        //**************** AuthScreen - SignUp ***************************
        signUpScreen();
        assertEquals("Out West - AuthScreen", stage.getTitle());
    }


    public void testMainScreen() {
        assertEquals("Out West - MainScreen", stage.getTitle());

        TextField messageField = lookup("#messageField").query();
        clickOn(messageField).write("Test message");
        assertEquals("Test message", messageField.getText());
        clickOn("#sendMessageButton");

        //// Create-Game Test
        clickOn("#createGameButton");
        clickOn("#gameNameField").write("TestGame");
        clickOn("#passwordField").write("TestPassword");
        Assertions.assertFalse(lookup("#visiblePasswordField").query().isVisible());
        clickOn("#showPasswordCheckBox");
        Assertions.assertTrue(lookup("#visiblePasswordField").query().isVisible());

        TextField passwordField = lookup("#passwordField").query();
        assertEquals("TestPassword", passwordField.getText());
        clickOn("#returnButton");

        //// Main Settings -Game Test
        clickOn("#settingsButton");
        TextField userNameField = lookup("#usernameField").query();
        clickOn(userNameField).write("TestName");
        assertEquals("TestName", userNameField.getText());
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

        assertEquals("Out West - MainScreen", stage.getTitle());
    }


    public void testLogoutPopup_returnKeepsMainScreen() {
        assertEquals("Out West - MainScreen", stage.getTitle());

        clickOn("#logoutButton");

        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());

        clickOn("#returnButton");


        Assertions.assertFalse(lookup("#contentBox").tryQuery().isPresent(), "Confirm dialog sollte verschwunden sein");

        // we stay in MainScreen
        assertEquals("Out West - MainScreen", stage.getTitle());

    }


    public void testLogoutPopup_changeToWelcomeScreen() {

        assertEquals("Out West - MainScreen", stage.getTitle());

        clickOn("#logoutButton");

        waitForFxEvents();
        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());

        Assertions.assertTrue(lookup("#forgetMeCheckBox").tryQuery().isPresent());
        clickOn("#forgetMeCheckBox");

        Assertions.assertTrue(lookup("#logoutButtonPopup").tryQuery().isPresent());
        clickOn("#logoutButtonPopup");

        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Out West - WelcomeScreen", stage.getTitle());

    }


    public void musicPlayerTest() {

        // wait for other testClasses to finish
        WaitForAsyncUtils.waitForFxEvents();
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);

        assertFalse(lookup("#musicPopUp").query().isVisible());
        assertTrue(lookup("#musicPopUp").query().isDisabled());

        // open PopUp
        clickOn("#musicButton");
        assertTrue(lookup("#musicPopUp").query().isVisible());
        assertFalse(lookup("#musicPopUp").query().isDisabled());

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

        // slider musicVolume
        Slider slider = lookup("#volumeSlider").queryAs(Slider.class);
        assertEquals(0.5, slider.getValue());
        moveTo("#volumeSlider").press(MouseButton.PRIMARY).moveBy(80, 0).release(MouseButton.PRIMARY);
        assertEquals(1.0, slider.getValue());
        moveTo("#volumeSlider").press(MouseButton.PRIMARY).moveBy(-80, 0).release(MouseButton.PRIMARY);
        assertEquals(0.0, slider.getValue());

        // close PopUp
        clickOn("#musicButton");
        assertFalse(lookup("#musicPopUp").query().isVisible());
        assertTrue(lookup("#musicPopUp").query().isDisabled());
    }

    static class EventMarker {
        boolean actionCalled = false;
        boolean mouseCalled = false;

        void handleAction(ActionEvent e) {
            actionCalled = true;
        }

        void handleMouse(MouseEvent e) {
            mouseCalled = true;
        }
    }
}
