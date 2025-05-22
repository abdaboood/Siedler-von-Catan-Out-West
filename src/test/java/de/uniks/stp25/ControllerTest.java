package de.uniks.stp25;

import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationTest;

public class ControllerTest extends ApplicationTest {

    @Spy
    public final App app = new App();
    protected Stage stage;
    protected TestComponent testComponent;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        this.stage = stage;
    testComponent = (TestComponent) DaggerTestComponent.builder().mainApp(app).build();
    app.setComponent(testComponent);
        stage.requestFocus();
        app.start(stage);
    }

}
