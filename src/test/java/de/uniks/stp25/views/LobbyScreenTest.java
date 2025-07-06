//package de.uniks.stp25.views;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.dto.Member;
//import de.uniks.stp25.api.dto.Message;
//import de.uniks.stp25.dagger.DaggerTestMainComponent;
//import de.uniks.stp25.dagger.TestMainComponent;
//import io.reactivex.rxjava3.plugins.RxJavaPlugins;
//import io.reactivex.rxjava3.schedulers.Schedulers;
//import javafx.scene.control.Button;
//import javafx.scene.control.ColorPicker;
//import javafx.scene.control.ComboBox;
//import javafx.scene.control.ListView;
//import javafx.scene.input.KeyCode;
//import javafx.stage.Stage;
//import org.controlsfx.control.ToggleSwitch;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.testfx.framework.junit5.ApplicationExtension;
//import org.testfx.framework.junit5.ApplicationTest;
//import org.testfx.util.WaitForAsyncUtils;
//
//import java.awt.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@ExtendWith(ApplicationExtension.class)
//public class LobbyScreenTest extends ApplicationTest {
//
//    protected App app = new App();
//    private Stage stage;
//
//    @Override
//    public void start(Stage stage) throws Exception {
//        this.stage = stage;
//        super.start(this.stage);
//        TestMainComponent component = DaggerTestMainComponent.builder()
//                .mainApp(app)
//                .build();
//        app.setComponent(component);
//
//        this.stage.setX(0); // This fixes potential issues in headless environments
//        this.stage.setY(0);
//        stage.setMinWidth(1400);
//        stage.setMinHeight(850);
//        app.start(this.stage);
//        this.stage.requestFocus();
//        app.show("/mainScreen");
//    }
//
//
//    @BeforeEach
//    public void setUp() {
//        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
//    }
//
//    @Override
//    public void stop() throws Exception {
//        super.stop();
//        RxJavaPlugins.reset();
//        if (app != null) {
//            app.stop();
//            app = null;
//        }
//        if (stage != null) {
//            stage.close();
//            stage = null;
//        }
//
//        System.gc();
//    }
//
//    @BeforeAll
//    public static void setupHeadless() {
//        System.setProperty("testfx.robot", "glass");
//        System.setProperty("testfx.headless", "true");
//        System.setProperty("prism.order", "sw");
//        System.setProperty("prism.text", "t2k");
//        System.setProperty("java.awt.headless", "true");
//        System.setProperty("headless.geometry", "1600x1200-32");
//    }
//
//
//    @Test
//    void test() {
//        createGameTest();
//        testGroupChat();
//        testLobbySettings();
//        testOwnUser();
//
//        testDeleteLobby();
//        createGameTest();
//        testNewHost();
//
//    }
//
//    void createGameTest() {
//        WaitForAsyncUtils.waitForFxEvents();
//
//        clickOn("#createGameButton");
//        clickOn("#gameNameField").write("#Test");
//        clickOn("#passwordField").write("123");
//        clickOn("#createButton");
//
//        assertEquals("Out West - LobbyScreen", stage.getTitle());
//    }
//
//    void testDeleteLobby() {
//        WaitForAsyncUtils.waitForFxEvents();
//
//        //----------------------leave lobby with delete----------------------//
//        doubleClickOn("#leaveButton");
//        clickOn("#leaveButton");
//        clickOn("#deleteGameButton");
//        assertEquals("Out West - MainScreen", stage.getTitle());
//    }
//
//    void testNewHost() {
//        WaitForAsyncUtils.waitForFxEvents();
//
//        //----------------------leave lobby with selecting a new Host----------------------//
//        doubleClickOn("#leaveButton");
//        clickOn("#leaveButton");
//
//        //try to leave without picking a new Host
//        clickOn("#leaveAsHostButton");
//        assertEquals("Out West - LobbyScreen", stage.getTitle());
//
//        //Pick another member as Host
//        ComboBox<Member> memberComboBox = lookup("#memberComboBox").queryAs(ComboBox.class);
//        clickOn(memberComboBox);
//        type(KeyCode.DOWN);
//        type(KeyCode.ENTER);
//        clickOn("#leaveAsHostButton");
//        assertEquals("Out West - MainScreen", stage.getTitle());
//
//    }
//
//
//    void testGroupChat() {
//        WaitForAsyncUtils.waitForFxEvents();
//
//        Button chatButton = lookup("#chatButton").queryAs(Button.class);
//        doubleClickOn(chatButton);
//        clickOn(chatButton);
//        assertTrue(chatButton.isDisabled());
//        assertFalse(chatButton.isVisible());
//
//        ListView<Message> chatList = lookup("#chatList").queryAs(ListView.class);
////        assertEquals(2, chatList.getItems().size());
//        clickOn("#messageField").write("Test Message");
//        clickOn("#sendButton");
//
//        clickOn("#exitButton");
//        assertFalse(chatButton.isDisabled());
//        assertTrue(chatButton.isVisible());
//
//    }
//
//    void testOwnUser() {
//
//        //----------------------change ready-status----------------------//
//        ToggleSwitch ready = lookup("#readyButton").queryAs(ToggleSwitch.class);
//        ready.setDisable(false);
//
//        assertEquals("Not Ready", ready.getText());
//        assertFalse(ready.isSelected());
//
//        clickOn("#readyButton .thumb-area");
//        ready.setSelected(true);
//
//        sleep(1000);
//        assertEquals("Ready", ready.getText());
//        assertTrue(ready.isSelected());
//
//        //----------------------change own color----------------------//
//        ColorPicker colorPicker = lookup("#colorPicker").queryAs(ColorPicker.class);
//        clickOn(colorPicker);
//    }
//
//
//    void testLobbySettings() {
//
//        clickOn("#settingsButton");
//        clickOn("#nameField").write("Test Name");
//        clickOn("#passwordField").write("Test Password");
//        clickOn("#applyButton");
//
//        clickOn("#settingsButton");
//        clickOn("#discardButton");
//    }
//
//
//}
