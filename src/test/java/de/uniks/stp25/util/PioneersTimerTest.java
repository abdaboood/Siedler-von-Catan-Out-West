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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PioneersTimer Tests")
@ExtendWith(ApplicationExtension.class)
public class PioneersTimerTest extends ApplicationTest {

    protected App app = new App();
    private Stage stage;
    private final CountDownLatch latch = new CountDownLatch(1);

    private double duration = 2;
    private boolean hasFinished = false;
    Runnable action = this::setFinished;
    PioneersTimer timer = new PioneersTimer(duration, action);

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

        hasFinished = false;
        timer = new PioneersTimer(duration, action);
    }

    @Test
    @DisplayName("PioneersTimer Run Test")
    public void pioneersTimerRunTest() throws Exception {
        // setup test
        long fullTime = (long) (duration * 1000 + ERROR_MARGIN * 1000);
        long halfTime = (long) ((duration * 1000 + ERROR_MARGIN * 1000) / 2);

        ProgressBar progressBar = timer.getProgressBar();
        ProgressIndicator progressIndicator = timer.getProgressIndicator();

        timer.start();

        // test finish
        sleep(fullTime);

        assertEquals(1, Math.round(progressBar.getProgress() * 1000) / 1000);
        assertEquals(1, Math.round(progressIndicator.getProgress() * 1000) / 1000);
        assertEquals(1, Math.round(timer.getProgress() * 1000) / 1000);

        assertTrue(hasFinished);
        hasFinished = false;

        // test pause
        timer.start();
        sleep(halfTime);
        timer.pause();
        double oldTimerProgress = timer.getProgress();
        double oldBarProgress = progressBar.getProgress();
        double oldIndicatorProgress = progressIndicator.getProgress();
        assertFalse(hasFinished);

        assertTrue((double) Math.round(progressBar.getProgress() * 1000) / 1000 >= 0.4);
        assertTrue((double) Math.round(progressIndicator.getProgress() * 1000) / 1000 >= 0.4);
        assertTrue((double) Math.round(timer.getProgress() * 1000) / 1000 >= 0.4);


        assertTrue((double) Math.round(progressBar.getProgress() * 1000) / 1000 <= 0.6);
        assertTrue((double) Math.round(progressIndicator.getProgress() * 1000) / 1000 <= 0.6);
        assertTrue((double) Math.round(timer.getProgress() * 1000) / 1000 <= 0.6);

        sleep(halfTime);
        assertEquals(oldTimerProgress, timer.getProgress());
        assertEquals(oldBarProgress, progressBar.getProgress());
        assertEquals(oldIndicatorProgress, progressIndicator.getProgress());

        timer.start();
        sleep(halfTime);
        assertTrue(hasFinished);
        hasFinished = false;

        // test stop
        timer.start();
        sleep(halfTime);
        timer.stop();
        assertFalse(hasFinished);
        assertEquals(0, timer.getProgress());
        assertEquals(0, progressBar.getProgress());
        assertEquals(0, progressIndicator.getProgress());
    }

    @Test
    @DisplayName("PioneersTimer setter and getter Test")
    public void pioneersTimerSetAndGetTest() {
        Runnable newAction = () -> {
            // Just a mock
        };

        // test getter
        assertEquals(duration, timer.getDuration());
        assertEquals(action, timer.getAction());

        // test setter
        timer.setDuration(2.0);
        timer.setAction(newAction);
        assertEquals(2.0, timer.getDuration());
        assertEquals(newAction, timer.getAction());

        // bar is singleton
        ProgressBar bar1 = timer.getProgressBar();
        ProgressBar bar2 = timer.getProgressBar();
        assertSame(bar1, bar2);
        assertNotNull(bar1);

        // indicator is singleton
        ProgressIndicator ind1 = timer.getProgressIndicator();
        ProgressIndicator ind2 = timer.getProgressIndicator();
        assertSame(ind1, ind2);
        assertNotNull(ind1);
    }

    private void setFinished() {
        hasFinished = true;
    }
}
