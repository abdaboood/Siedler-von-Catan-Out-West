//package de.uniks.stp25.controller;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.dagger.DaggerTestMainComponent;
//import de.uniks.stp25.dagger.TestMainComponent;
//import de.uniks.stp25.service.TokenStorage;
//import io.reactivex.rxjava3.plugins.RxJavaPlugins;
//import javafx.stage.Stage;
//import org.testfx.framework.junit5.ApplicationTest;
//
//import javax.inject.Inject;
//
//// Helper class for UI tests (got this from my old project hopefully integrated it well)
//public class ControllerTest extends ApplicationTest {
//
//    @Inject
//    protected TokenStorage tokenStorage;
//
//    TestMainComponent daggerTestMainComponent;
//    protected App app = new App();
//    protected Stage stage;
//
//    @Inject
//    public ControllerTest() {
//        daggerTestMainComponent = DaggerTestMainComponent.builder().mainApp(app).build();
//        app.setComponent(daggerTestMainComponent);
//    }
//
//    @Override
//    public void start(Stage stage) throws Exception {
//        super.start(stage);
//        this.stage = stage;
//        stage.setX(0); // This fixes potential issues in headless environments
//        stage.setY(0);
//        app.start(stage);
//        stage.requestFocus(); // Make the test use the correct stage
//    }
//
//    @Override
//    public void stop() throws Exception {
//        super.stop();
//        RxJavaPlugins.reset();
//        app.stop();
//        app = null;
//        stage.close();
//        stage = null;
//    }
//}