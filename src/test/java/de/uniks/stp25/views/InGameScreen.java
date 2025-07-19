package de.uniks.stp25.views;

import de.uniks.stp25.App;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.controlsfx.control.ToggleSwitch;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)
public class InGameScreen extends ApplicationTest {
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

    @BeforeAll
    public static void setupHeadless() {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("headless.geometry", "1600x1200-32");
    }

    @Test
    void test() {
        WaitForAsyncUtils.waitForFxEvents();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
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

        //chat
        clickOn("#chatButton");
        StackPane rootPane = lookup("#rootPane").queryAs(StackPane.class);

        Platform.runLater(() -> {
            try {
                assertTrue(rootPane.isVisible());
                assertFalse(rootPane.isDisabled());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        clickOn("#exitImageView");

        Platform.runLater(() -> {
            try {
                assertFalse(rootPane.isVisible());
                assertTrue(rootPane.isDisabled());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });

        //victory-points
        clickOn("#vicoryPointDisplayButton");
        StackPane victoryPointMainRoot = lookup("#victoryPointMainRoot").queryAs(StackPane.class);
        assertTrue(victoryPointMainRoot.isVisible());
        clickOn("#victoryPointsCloseButton");
//        assertFalse(victoryPointMainRoot.isVisible());

        //2D and 3D
        clickOn("#threeDButton");
        clickOn("#twoDButton");

        clickOn("#playerButton");
        WaitForAsyncUtils.waitForFxEvents();
        VBox playerListWrapper = lookup("#playerListWrapper").queryAs(VBox.class);
//        assertTrue(playerListWrapper.isVisible());
//        assertFalse(playerListWrapper.isDisabled());

        //Build-PopUp
        clickOn("#buildButton");
        clickOn("#bank");
        clickOn("#bar");
        clickOn("#track");
        clickOn("#buildButton");

        //Soundeffect-setting
        clickOn("#soundEffectContainer");

        //trade domestic
        clickOn("#tradeWindowButton");
        Platform.runLater(() -> {
            try {
                StackPane tradeRoot = lookup("#tradeRoot").queryAs(StackPane.class);
                assertTrue(tradeRoot.isVisible());
                clickOn("#domesticTradeButton");
                //Brick
                Text giveBrickText = lookup("#giveBrickText").queryAs(Text.class);
                Text receiveBrickText = lookup("#receiveBrickText").queryAs(Text.class);
                clickOn("#giveBrickButton");
                assertEquals("-1", giveBrickText.getText());
                clickOn("#giveBrickButton");
                assertEquals("-2", giveBrickText.getText());
                clickOn("#receiveBrickButton");
                assertEquals("-1", giveBrickText.getText());
                clickOn("#receiveBrickButton");
                assertEquals("", giveBrickText.getText());
                clickOn("#receiveBrickButton");
                assertEquals("1", receiveBrickText.getText());
                clickOn("#receiveBrickButton");
                assertEquals("2", receiveBrickText.getText());
                //Grain
                Text giveGrainText = lookup("#giveGrainText").queryAs(Text.class);
                Text receiveGrainText = lookup("#receiveGrainText").queryAs(Text.class);
                clickOn("#giveGrainButton");
                assertEquals("-1", giveGrainText.getText());
                clickOn("#giveGrainButton");
                assertEquals("-2", giveGrainText.getText());
                clickOn("#receiveGrainButton");
                assertEquals("-1", giveGrainText.getText());
                clickOn("#receiveGrainButton");
                assertEquals("", giveGrainText.getText());
                clickOn("#receiveGrainButton");
                assertEquals("1", receiveGrainText.getText());
                clickOn("#receiveGrainButton");
                assertEquals("2", receiveGrainText.getText());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                latch.countDown();
            }
        });
        if (error.get() != null) {
            fail(error.get());
        }

        clickOn("#leaveButton");
    }


}
