package de.uniks.stp25;

import de.uniks.stp25.component.LoginComponent;
import de.uniks.stp25.component.SignUpComponent;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.controlsfx.control.PopOver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ControllerTest extends ApplicationTest {

    //    @Spy
//    public final App app = new App();
//    protected Stage stage;
//
//    @Override
//    public void start(Stage stage) throws Exception {
//        super.start(stage);
//        this.stage = stage;
//        stage.requestFocus();
//        app.start(stage);
//    }


    @Test
    public void testLoginComponentSafeShowPopOverWithInvalidField() {
        LoginComponent component = new LoginComponent();
        TextField dummyField = new TextField();
        PopOver pop = new PopOver();

        // call safeShowPopOver() on a field not part of a scene
        assertDoesNotThrow(() -> component.safeShowPopOver(pop, dummyField));
    }
    @Test
    public void testSignUpComponentSafeShowPopOverWithInvalidField(){
        SignUpComponent component = new SignUpComponent();
        TextField dummyField = new TextField();
        PopOver pop = new PopOver();

        // call safeShowPopOver() on a field not part of a scene
        assertDoesNotThrow(() -> component.safeShowPopOver(pop, dummyField));
    }
}
