package de.uniks.stp25.views;

import de.uniks.stp25.App;
import de.uniks.stp25.component.AvatarCardComponent;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

@ExtendWith(ApplicationExtension.class)
public class AppFullTest extends ApplicationTest {
    protected App app = new App();
    private Stage stage;
    private int count = 0;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        this.stage = stage;
        TestMainComponent component = DaggerTestMainComponent.builder()
                .mainApp(app)
                .build();
        app.setComponent(component);

        stage.setX(0); // This fixes potential issues in headless environments
        stage.setY(0);
        stage.setMinWidth(1400);
        stage.setMinHeight(850);
        app.start(stage);
        stage.requestFocus(); // Make the test use the correct stage
    }

    @BeforeAll
    public static void setupHeadless() {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("headless.geometry", "1600x1200-32");
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        RxJavaPlugins.reset();
        if (app != null) {
            app.stop();
            app = null;
        }
        if (stage != null) {
            stage.close();
            stage = null;
        }
        System.gc();
    }

    @BeforeEach
    public void setUp() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @Test
    void testApp() {
        //**************** WelcomeScreen ***************************
        musicPlayerTest();
        welcomeScreen();

        //**************** AuthScreen - Option ***************************
        musicPlayerTest();

        //**************** AuthScreen - SignUp ***************************
        signUpScreen();

        //**************** MainScreen ***************************
        testLogoutPopup_changeToWelcomeScreen();

        //**************** WelcomeScreen ***************************
        welcomeScreen();

        //**************** AuthScreen - Login ***************************
        loginScreen();

        //**************** MainScreen ***************************
        testLogoutPopup_changeToWelcomeScreen();

        //**************** WelcomeScreen ***************************
        welcomeScreen();

        //**************** AuthScreen - Option ***************************
        loginScreen();

        //**************** MainScreen ***************************
        testLogoutPopup_returnKeepsMainScreen();
        musicPlayerTest();
        //Test Setting
        mainSetting();
        //Test Chat
        chat();
        // create a game
        createGame();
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
        waitForFxEvents();
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
        Button loginButton = lookup("#loginButton").queryButton();
        Assertions.assertTrue(loginButton.isVisible());
        moveTo(loginButton);
        Assertions.assertTrue(loginButton.isUnderline());

        clickOn(loginButton);

        WaitForAsyncUtils.waitForFxEvents();

        //**************** AuthScreen - LoginScreen ***************************
        if (count == 1) {
            clickOn("#returnButton");
            WaitForAsyncUtils.waitForFxEvents();
            clickOn("#loginButton");
            count = 2;
        }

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
        assertPopOverContains("Username cannot be empty", "Password cannot be empty");

        clickOn(root);

        doubleClickOn(username).write("username");

        clickOn(root);

        clickOn(password);

        clickOn(login);

        assertPopOverContains("Password cannot be empty");

        clickOn(root);

        doubleClickOn(username).eraseText(username.getText().length());
        clickOn(password).write("wrongPassword");

        clickOn(login);

        assertPopOverContains("Username cannot be empty");

        clickOn(root);


        clickOn(root);

        clickOn(password);

        clickOn(username).write("username");

        // click on RememberMe
            clickOn(rememberMe);
            Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox has to be activated");


        clickOn(login);


        clickOn(root);

        clickOn(password);

        doubleClickOn(password).write("@Passwor123");

        clickOn(login);

        assertTrue(isNotificationVisible("Welcome to Out West"));

    }

    public void signUpScreen() {
        waitForFxEvents();
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
        //**************** AuthScreen - Option ***************************
        assertEquals("Out West - AuthScreen", stage.getTitle());
        Button signUpButton = lookup("#signUpButton").queryButton();
        Assertions.assertTrue(signUpButton.isVisible());
        clickOn(signUpButton);
        if (count == 0) {        //**************** AuthScreen - LoginScreen ***************************
            clickOn("#returnButton");
            WaitForAsyncUtils.waitForFxEvents();
            clickOn("#signUpButton");
            count = 1;
        }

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

        moveTo(signUp);
        Assertions.assertTrue(signUp.isUnderline());

        moveTo(returnButton);
        Assertions.assertTrue(returnButton.isUnderline());

        clickOn(signUp);
        assertPopOverContains(
                "Username cannot be empty",
                "Password should be at least 8 characters",
                "Password should contain one letter in Uppercase",
                "Password should contain one digit",
                "Password should contain one special character",
                "Password should contain one letter in Lowercase"
        );


        clickOn(root);
        clickOn(username);
        clickOn(password);

        doubleClickOn(repeatPassword).write("ws");
        clickOn(signUp);

        assertPopOverContains(
                "Username cannot be empty",
                "Password should be at least 8 characters",
                "Password should contain one letter in Uppercase",
                "Password should contain one digit",
                "Password should contain one special character",
                "Password should contain one letter in Lowercase",
                "Password not repeated correctly"
        );

        clickOn(root);

        clickOn(username).write("username");
        clickOn(signUp);

        assertPopOverContains(
                "Password should be at least 8 characters",
                "Password should contain one letter in Uppercase",
                "Password should contain one digit",
                "Password should contain one special character",
                "Password should contain one letter in Lowercase"
        );
        clickOn(root);

        clickOn(password).write("w");
        clickOn(signUp);
        assertPopOverContains(
                "Password should be at least 8 characters",
                "Password should contain one letter in Uppercase",
                "Password should contain one digit",
                "Password should contain one special character",
                "Password not repeated correctly"
        );

        clickOn(root);

        doubleClickOn(password).write("wrongPa");
        clickOn(signUp);

        assertPopOverContains(
                "Password should be at least 8 characters",
                "Password should contain one digit",
                "Password should contain one special character",
                "Password not repeated correctly"
        );


        clickOn(root);

        doubleClickOn(password).write("WrongPassword");
        clickOn(signUp);

        assertPopOverContains(
                "Password should contain one digit",
                "Password should contain one special character",
                "Password not repeated correctly"
        );

        clickOn(root);

        doubleClickOn(password).write("WrongPassword1");
        clickOn(signUp);

        assertPopOverContains("Password should contain one special character",
                "Password not repeated correctly");

        clickOn(root);

        doubleClickOn(password).write("WrongPassword1@");
        clickOn(signUp);

        assertPopOverContains("password not repeated correctly");
        clickOn(root);

        doubleClickOn(repeatPassword).write("WrongPassword1@");

        doubleClickOn(username).eraseText(username.getText().length());
        clickOn(signUp);

        assertPopOverContains("Username cannot be empty");

        clickOn(root);
        clickOn(password);
        clickOn(repeatPassword);

        clickOn(username).write("takenUsername");
        clickOn(signUp);


        clickOn(root);

        doubleClickOn(username).write("newUsername");


        // Test AvatarSelector
        ImageView imageView = lookup("#avatarImageView").query();
        Image oldImage = imageView.getImage();
        clickOn(imageView);
        AvatarCardComponent component = (AvatarCardComponent) lookup("#avatarDisplayField").queryAs(FlowPane.class).getChildren().getFirst();
        clickOn(component);
        assertNotEquals(oldImage, imageView.getImage());
        oldImage = imageView.getImage();
        clickOn(imageView);
        clickOn("#cancelButton");
        assertEquals(oldImage, imageView.getImage());

        clickOn(signUp);

        assertTrue(isNotificationVisible("Welcome to Out West"));
    }

    private void chat() {
        TextField messageField = lookup("#messageField").query();
        clickOn(messageField).write("Test message");
        assertEquals("Test message", messageField.getText());
        clickOn("#sendMessageButton");
    }

    private void mainSetting() {
        //// Main Settings - Game Test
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

        // Test AvatarSelector
        ImageView imageView = lookup("#avatarPreview").query();
        Image oldImage = imageView.getImage();
        clickOn(imageView);
        AvatarCardComponent component = (AvatarCardComponent) lookup("#avatarDisplayField").queryAs(FlowPane.class).getChildren().getLast();
        clickOn(component);
        assertNotEquals(oldImage, imageView.getImage());
        oldImage = imageView.getImage();
        clickOn(imageView);
        clickOn("#cancelButton");
        assertEquals(oldImage, imageView.getImage());

        clickOn("#discardButton");
    }

    private void createGame() {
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
    }


    public void testLogoutPopup_returnKeepsMainScreen() {
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals("Out West - MainScreen", stage.getTitle());

        Button logoutButton = lookup("#logoutButton").queryButton();
        Assertions.assertTrue(logoutButton.isVisible());
        clickOn(logoutButton);

        VBox contentBox = lookup("#contentBox").query();
        Button returnButton = from(contentBox).lookup("#returnButton").queryButton();
        Assertions.assertTrue(returnButton.isVisible());
        Button logoutButtonPopup = from(contentBox).lookup("#logoutButtonPopup").queryButton();
        Assertions.assertTrue(logoutButtonPopup.isVisible());


        waitForFxEvents();

        clickOn(returnButton);

        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Out West - MainScreen", stage.getTitle());


    }


    public void testLogoutPopup_WithForgetMe_changeToWelcomeScreen() {
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
        WaitForAsyncUtils.waitForFxEvents();

        assertEquals("Out West - MainScreen", stage.getTitle());

        Button logoutButton = lookup("#logoutButton").queryButton();
        Assertions.assertTrue(logoutButton.isVisible());

        clickOn(logoutButton);

        VBox contentBox = lookup("#contentBox").query();
        Button returnButton = from(contentBox).lookup("#returnButton").queryButton();
        Assertions.assertTrue(returnButton.isVisible());
        Button logoutButtonPopup = from(contentBox).lookup("#logoutButtonPopup").queryButton();
        Assertions.assertTrue(logoutButtonPopup.isVisible());
        CheckBox forgetMeCheckBox = from(contentBox).lookup("#forgetMeCheckBox").query();
        Assertions.assertTrue(forgetMeCheckBox.isVisible());


        waitForFxEvents();

        clickOn(forgetMeCheckBox);

        clickOn(logoutButtonPopup);

        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Out West - WelcomeScreen", stage.getTitle());


    }

    public void testLogoutPopup_changeToWelcomeScreen() {
        // Wait for the MainScreen to be fully loaded
        WaitForAsyncUtils.waitForFxEvents();
        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);

        assertEquals("Out West - MainScreen", stage.getTitle());

        // Open logout popup
        Button logoutButton = lookup("#logoutButton").queryButton();
        Assertions.assertTrue(logoutButton.isVisible());
        clickOn(logoutButton);

        // Find buttons within the popup content
        VBox contentBox = lookup("#contentBox").query();
        Button logoutButtonPopup = from(contentBox).lookup("#logoutButtonPopup").queryButton();
        Assertions.assertTrue(logoutButtonPopup.isVisible());

        // Click the logout button and wait for transition
        clickOn(logoutButtonPopup);

        // Verify welcome screen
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

    private List<String> getAllPopOverTexts() {
        return lookup(".popover .label").queryAll().stream()
                .map(node -> ((Labeled) node).getText().toLowerCase())
                .toList();
    }

    private void assertPopOverContains(String... expectedMessages) {
        WaitForAsyncUtils.waitForFxEvents();
        var popOverTexts = getAllPopOverTexts();
        assertFalse(popOverTexts.isEmpty(), "At least one PopOver should be visible");
        System.out.println("Visible PopOver texts: " + popOverTexts);
        for (String msg : expectedMessages) {
            assertTrue(
                    popOverTexts.stream().anyMatch(text -> text.contains(msg.toLowerCase())),
                    "Expected PopOver message not found: " + msg
            );
        }
    }

    private boolean isNotificationVisible(String expectedText) {
        return listTargetWindows().stream()
                .flatMap(window -> from(window.getScene().getRoot()).lookup(".label").queryAll().stream())
                .anyMatch(node -> ((Labeled) node).getText().equals(expectedText));
    }
}