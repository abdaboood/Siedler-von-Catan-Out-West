package de.uniks.stp25.views;

import de.uniks.stp25.App;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.component.OwnUserComponent;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.scene.control.ColorPicker;
import javafx.stage.Stage;
import org.controlsfx.control.ToggleSwitch;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;

@ExtendWith(ApplicationExtension.class)
public class InGameScreen_RobberTest extends ApplicationTest{
    protected App app = new App();
    private Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        this.stage = stage;
        super.start(this.stage);
        TestMainComponent component = DaggerTestMainComponent.builder()
                .mainApp(app)
                .build();
        app.setComponent(component);

        this.stage.setX(0); // This fixes potential issues in headless environments
        this.stage.setY(0);
        stage.setMinWidth(1400);
        stage.setMinHeight(850);
        app.start(this.stage);
        this.stage.requestFocus();
        app.show("/mainScreen");
    }


    @BeforeEach
    public void setUp() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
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

//    @BeforeAll
//    public static void setupHeadless() {
//        System.setProperty("testfx.robot", "glass");
//        System.setProperty("testfx.headless", "true");
//        System.setProperty("prism.order", "sw");
//        System.setProperty("prism.text", "t2k");
//        System.setProperty("java.awt.headless", "true");
//        System.setProperty("headless.geometry", "1600x1200-32");
//    }


    @Test
    void test() {
        createGameTest();
    }

    void createGameTest() {
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#createGameButton");
        clickOn("#gameNameField").write("#Test");
        clickOn("#passwordField").write("123");
        clickOn("#createButton");

        assertEquals("Out West - LobbyScreen", stage.getTitle());
        ToggleSwitch ready = lookup("#readyButton").queryAs(ToggleSwitch.class);
        ready.setDisable(false);

        assertEquals("Not Ready", ready.getText());
        assertFalse(ready.isSelected());

        clickOn("#readyButton .thumb-area");
        ready.setSelected(true);

        sleep(1000);
        clickOn("#startButton");
        sleep(200000);
    }



}
