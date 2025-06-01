package de.uniks.stp25;

import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;


public class AppTest extends ApplicationTest {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        App app = new App();
        try {
            stage.setMaximized(true);
            stage.setWidth(1280);
            stage.setHeight(720);
            app.start(stage);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @BeforeEach
    public void setUp() {

    }

    @Test
    public void testApp() throws InterruptedException {

        testAuthScreen();
    }

    public void testAuthScreen() {

    }
}