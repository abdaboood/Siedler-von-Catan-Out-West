package de.uniks.stp25.util;

import de.uniks.stp25.App;
import de.uniks.stp25.dagger.DaggerTestMainComponent;
import de.uniks.stp25.dagger.TestMainComponent;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PioneersTimer Tests")
@ExtendWith(ApplicationExtension.class)
public class PioneersTimerTest extends ApplicationTest {

    protected App app = new App();
    private Stage stage;
    private final CountDownLatch latch = new CountDownLatch(1);

    private double duration = 2;
    private boolean hasFinished = false;
    private PioneersTimer pioneersTimer;

    /**
     * The maximum time the timer is allowed to be off of the real time.
     * This is needed, because the timer runs on  fx animations.
     * */
    private final double ERROR_MARGIN = 0.5;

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
    @DisplayName("PioneersTimer Full Test")
    public void pioneersTimerFullTest() throws Exception {
        duration = 2;
        hasFinished = false;

        ProgressBar progressBar = new ProgressBar();
        ProgressIndicator progressIndicator = new ProgressIndicator();

        PioneersTimer pioneersTimer = new PioneersTimer(duration, this::setFinished);
        pioneersTimer.start();

        latch.await((long) (duration * 1000 + ERROR_MARGIN * 1000), TimeUnit.MILLISECONDS);
        assertTrue(hasFinished);
        hasFinished = false;

        pioneersTimer.start();
        latch.await((long) ((duration * 1000 + ERROR_MARGIN * 1000) / 2), TimeUnit.MILLISECONDS);
        pioneersTimer.pause();
        assertFalse(hasFinished);
        assertTrue(progressBar.getProgress()>25);
        assertTrue(progressBar.getProgress()<75);

        assertTrue(progressIndicator.getProgress()>25);
        assertTrue(progressIndicator.getProgress()<75);
    }

    private void setFinished() {
        hasFinished = true;
    }
}
