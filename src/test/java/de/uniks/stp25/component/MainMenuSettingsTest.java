package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.ControllerTest;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;

public class MainMenuSettingsTest extends ControllerTest {

    protected Stage stage;
    protected App app = new App();

    String userId = "user1";

    public void start(Stage stage) throws Exception {
        super.start(stage);

        // give scene the correct testing parameters
        tokenStorage.setUserId(userId);
        app.show("/mainScreen");
    }

    @Test
    public void mainMenuSettingsFullTest() {

    }
}
