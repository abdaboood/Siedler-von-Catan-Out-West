
// TODO: einkommentieren sobald inGame gemockt ist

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
//import javafx.scene.layout.VBox;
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
//public class TradeMenuTest extends ApplicationTest {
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
//        app.show("/inGameScreen");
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
//        WaitForAsyncUtils.waitForFxEvents();
//        Button tradeWindowButton = lookup("#tradeWindowButton").queryAs(Button.class);
//        VBox mainContent = lookup("#mainContent").queryAs(VBox.class);
//
//        clickOn(tradeWindowButton);
//        assertTrue(tradeWindowButton.isDisabled());
//        assertTrue(mainContent.isDisabled());
//
//        clickOn("closeTradeMenuButton");
//        assertFalse(tradeWindowButton.isDisabled());
//        assertFalse(mainContent.isDisabled());
//
//    }
//
//
//}
