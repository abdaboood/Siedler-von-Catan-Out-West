package de.uniks.stp25;

import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.controlsfx.control.PropertySheet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.service.query.PointQuery;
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
        //**************** WelcomeScreen ***************************
//        musicPlayerTest();
        welcomeScreen();
        //**************** AuthScreen - Option ***************************
//        musicPlayerTest();
        //**************** AuthScreen - SignUp ***************************
//        signUpScreen();
//        //**************** MainScreen ***************************
//        testLogoutPopup_changeToWelcomeScreen();
//        //**************** WelcomeScreen ***************************
//        welcomeScreen();
//        //**************** AuthScreen - Login ***************************
//        loginScreen();
//        //**************** MainScreen ***************************
//        testLogoutPopup_changeToWelcomeScreen(); //TODO RememberMe Function Test
//        //**************** WelcomeScreen ***************************
//        welcomeScreen();
//        //**************** AuthScreen - Option ***************************
//        loginScreen();
//        //**************** MainScreen ***************************
//        testLogoutPopup_WithForgetMe_changeToWelcomeScreen();
//        //**************** WelcomeScreen ***************************
//        welcomeScreen();
        //**************** AuthScreen - Option ***************************
        loginScreen();
        //**************** MainScreen ***************************
        testMainScreen();

    }

    public void welcomeScreen() {
        //**************** WelcomeScreen ***************************
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Out West - WelcomeScreen", stage.getTitle());
        StackPane root = lookup("#root").query();
        clickOn(root);
        Button pressAnyButton = lookup("#pressAnyButton").queryButton();
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(pressAnyButton);
    }

    public void loginScreen() {
        //**************** AuthScreen - Option ***************************
        assertEquals("Out West - AuthScreen", stage.getTitle());
//        if (Objects.nonNull(authController.tokenStorage.loadRefreshToken())) { //TODO Hat karim eingefuegt, als Sicherheit
//            authController.tokenStorage.removeRefreshToken();
//        }
        Button loginButton = lookup("#loginButton").queryButton();
        Assertions.assertTrue(loginButton.isVisible());
        moveTo(loginButton);
        Assertions.assertTrue(loginButton.isUnderline());
        clickOn(loginButton);
        WaitForAsyncUtils.waitForFxEvents();

        //**************** AuthScreen - LoginScreen ***************************
        clickOn("#returnButton");
        clickOn("#loginButton");

        VBox container = lookup("#container").query();
        Assertions.assertTrue(container.isVisible());

        TextField username = lookup("#usernameField").query();
        Assertions.assertTrue(username.isVisible());

        PasswordField password = lookup("#passwordField").query();
        Assertions.assertTrue(password.isVisible());

        CheckBox rememberMe = lookup("#rememberMeButton").query();
        Assertions.assertTrue(rememberMe.isVisible());

        Button login = lookup("#loginButton").queryButton();
        Assertions.assertTrue(login.isVisible());

        Button returnButton = lookup("#returnButton").queryButton();
        Assertions.assertTrue(returnButton.isVisible());

        StackPane root = lookup("#root").query();
        Assertions.assertTrue(root.isVisible());

        moveTo(login);
        Assertions.assertTrue(login.isUnderline());

        moveTo(returnButton);
        Assertions.assertTrue(returnButton.isUnderline());

        clickOn(login);

        //TODO Username und Password not allowed to be empty

        clickOn(root);

        clickOn(username).write("username");

        clickOn(login);

        //TODO Password not allowed to be empty

        clickOn(root);

        doubleClickOn(username).eraseText(username.getText().length());
        clickOn(password).write("wrongPassword");

        //TODO username is not allowed to be empty

        clickOn(root);


        // click on RememberMe
        clickOn(rememberMe);
        Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox has to be activated");

        clickOn(root);
        clickOn(login);

        //TODO password or username is invalid

        clickOn(root);

        doubleClickOn(username).write("username");
        doubleClickOn(password).write("correctPassword");

        clickOn(login);

        //TODO Login successful Notification testen


        // Prüfe hier nicht nur .isPresent(), sondern auch ob es sichtbar ist, falls .isVisible() relevant ist
//                return lookup(".popover").tryQuery().isPresent() && lookup(".popover").query().isVisible();
//            });
//        } catch (TimeoutException e) {
//            throw new AssertionError("Popover did not appear within 5 seconds", e);
//        }

        // test PopOver  - controlsfx PopOver has StyleClass "popover"
//        boolean popOverVisible = lookup(".popover").tryQuery().isPresent();
//        Assertions.assertTrue(popOverVisible, "PopOver has to be visible");
        // Optional: Text im PopOver testing
//        Label popOverLabel = lookup(".popover .label").query();
//        Assertions.assertTrue(popOverLabel.getText().toLowerCase().contains("invalid"), "PopOver-Text has to have error Messages");
    }

    public void signUpScreen() {
        //**************** AuthScreen - Option ***************************
        assertEquals("Out West - AuthScreen", stage.getTitle());
        Button signUpButton = lookup("#signUpButton").queryButton();
        Assertions.assertTrue(signUpButton.isVisible());
        clickOn(signUpButton);
        //**************** AuthScreen - SignUp ***************************
        clickOn("#returnButton");
        clickOn("#signUpButton");

        VBox container = lookup("#container").query();
        Assertions.assertTrue(container.isVisible());
        TextField username = lookup("#usernameField").query();
        Assertions.assertTrue(username.isVisible());
        PasswordField password = lookup("#passwordField").query();
        Assertions.assertTrue(password.isVisible());
        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
        Assertions.assertTrue(repeatPassword.isVisible());
        Button returnButton = lookup("#returnButton").queryButton();
        Assertions.assertTrue(returnButton.isVisible());
        StackPane root = lookup("#root").query();
        Assertions.assertTrue(root.isVisible());
        Button signUp = lookup("#signUpButton").queryButton();

        moveTo(signUpButton);
        Assertions.assertTrue(signUp.isUnderline());

        moveTo(returnButton);
        Assertions.assertTrue(returnButton.isUnderline());

        clickOn(signUp);

        // TODO Username cannot be empty

        /* TODO password: Password should be at least 8 characters
                          Password should contain one letter in Uppercase
                          Password should contain one digit
                          Password should contain one special character
                          Password should contain one letter in Lowercase
         */

        clickOn(root);
        clickOn(username);
        clickOn(password);

        doubleClickOn(repeatPassword).write("ws");
        clickOn(signUp);

        // TODO Username cannot be empty

        /* TODO password: Password should be at least 8 characters
                          Password should contain one letter in Uppercase
                          Password should contain one digit
                          Password should contain one special character
                          Password should contain one letter in Lowercase

           TODO repeatPassword: Password not repeated correctly
         */

        clickOn(root);

        clickOn(username).write("username");
        clickOn(signUp);

        /* TODO password: Password should be at least 8 characters
                          Password should contain one letter in Uppercase
                          Password should contain one digit
                          Password should contain one special character
                          Password should contain one letter in Lowercase
         */
        clickOn(root);

        clickOn(password).write("w");
        clickOn(signUp);

        /* TODO password: Password should be at least 8 characters
                          Password should contain one letter in Uppercase
                          Password should contain one digit
                          Password should contain one special character

           TODO repeatPassword: Password not repeated correctly
         */

        clickOn(root);

        doubleClickOn(password).write("wrongPa");
        clickOn(signUp);

        /* TODO password: Password should be at least 8 characters
                          Password should contain one digit
                          Password should contain one special character

           TODO repeatPassword: Password not repeated correctly
         */

        clickOn(root);

        doubleClickOn(password).write("WrongPassword");
        clickOn(signUp);

        /* TODO password: Password should contain one digit
                          Password should contain one special character

           TODO repeatPassword: Password not repeated correctly
         */

        clickOn(root);

        doubleClickOn(password).write("WrongPassword1");
        clickOn(signUp);

        /* TODO password: Password should contain one special character

           TODO repeatPassword: Password not repeated correctly
         */

        clickOn(root);

        doubleClickOn(password).write("WrongPassword1@");
        clickOn(signUp);

        // TODO repeatPassword: Password not repeated correctly

        clickOn(root);

        doubleClickOn(repeatPassword).write("WrongPassword1@");

        doubleClickOn(username).eraseText(username.getText().length());
        clickOn(signUp);

        // TODO Username cannot be empty

        clickOn(root);
        clickOn(password);
        clickOn(repeatPassword);

        clickOn(username).write("takenUsername");
        clickOn(signUp);

        // TODO Username already taken

        clickOn(root);

        doubleClickOn(username).write("newUsername");


//        // PopOver testing - controlsfx PopOver has StyleClass "popover"
//        boolean popOver = lookup(".popover").tryQuery().isPresent();
//        WaitForAsyncUtils.waitForFxEvents();
//
//        Assertions.assertTrue(popOver, "PopOver has to be visible");
//
//        // Optional: Text im PopOver testing
//        Label popOverLabel = lookup(".popover .label").query();
//        assertEquals("""
//                Password should contain one letter in Uppercase
//                Password should contain one digit
//                Password should contain one special character
//                """, popOverLabel.getText());
//
//
//        popOver = lookup(".popover").tryQuery().isPresent();
//        Assertions.assertTrue(popOver, "PopOver sollte aktiviert sein");
//        popOverLabel = lookup(".popover .label").query();
//        assertEquals("Password not repeated correctly\n", popOverLabel.getText());

// count = 5 → click right → count = 1 (sonst-Zweig)
        Label rightLabel = lookup("#rightLabel").query();
        assertEquals(">", rightLabel.getText());
        Assertions.assertTrue(rightLabel.isVisible());
        for (int i = 0; i < 6; i++) clickOn("#rightLabel");

// count = 1 → click left → count = 5 (sonst-Zweig)
        Label leftLabel = lookup("#leftLabel").query();
        assertEquals("<", leftLabel.getText());
        Assertions.assertTrue(leftLabel.isVisible());
        for (int i = 0; i < 2; i++) clickOn("#leftLabel");

        clickOn(signUp);

        //TODO Login successful Notification testen
    }

    public void testMainScreen() {
        assertEquals("Out West - MainScreen", stage.getTitle());
//        ListView<User> onlineUsersList = lookup("#onlineUsersList").query();
        clickOn((Node) lookup("#onlineUsersList .list-cell").nth(0).query());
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


    public void testLogoutPopup_WithForgetMe_changeToWelcomeScreen() {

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

    public void testLogoutPopup_changeToWelcomeScreen() {

        assertEquals("Out West - MainScreen", stage.getTitle());

        clickOn("#logoutButton");

        waitForFxEvents();
        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());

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

        moveTo("#volumeSlider").press(MouseButton.PRIMARY).moveBy(40, 0).release(MouseButton.PRIMARY);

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
