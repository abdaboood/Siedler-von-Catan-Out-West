//package de.uniks.stp25.views;
//
//import de.uniks.stp25.App;
//import de.uniks.stp25.api.dto.GameDto;
//import de.uniks.stp25.api.dto.User;
//import de.uniks.stp25.dagger.DaggerTestMainComponent;
//import de.uniks.stp25.dagger.TestMainComponent;
//import de.uniks.stp25.ws.EventListener;
//import io.reactivex.rxjava3.plugins.RxJavaPlugins;
//import io.reactivex.rxjava3.schedulers.Schedulers;
//import javafx.scene.control.ListView;
//import javafx.stage.Stage;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.testfx.framework.junit5.ApplicationExtension;
//import org.testfx.framework.junit5.ApplicationTest;
//import org.testfx.util.WaitForAsyncUtils;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//@ExtendWith(ApplicationExtension.class)
//public class MainScreenTest extends ApplicationTest {
//    protected App app = new App();
//
//    @Override
//    public void start(Stage stage) throws Exception {
//        super.start(stage);
//        TestMainComponent component = DaggerTestMainComponent.builder()
//                .mainApp(app)
//                .build();
//        app.setComponent(component);
//
//        stage.setX(0); // This fixes potential issues in headless environments
//        stage.setY(0);
//        app.start(stage);
//        stage.requestFocus();
//        app.show("/mainScreen");
//    }
//
//    @BeforeEach
//    public void setUp() {
//        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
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
//    @Test
//    void testLobbySearch() {
//        WaitForAsyncUtils.waitForFxEvents();
//        ListView<GameDto> listView = lookup("#gameList").queryAs(ListView.class);
//
//        clickOn("#searchLobbyTextField").write("Game1");
//
//        assertEquals(1, listView.getItems().size());
//        assertEquals("Game1", listView.getItems().getFirst().name());
//
//        clickOn("#searchLobbyTextField").eraseText(6);
//        clickOn("#searchLobbyTextField").write("Game");
//        assertEquals(3, listView.getItems().size());
//
//        clickOn("#searchHostTextField").write("User2");
//        assertEquals(1, listView.getItems().size());
//        assertEquals("Game2", listView.getItems().getFirst().name());
//
//        clickOn("#searchLobbyTextField").eraseText(6);
//        clickOn("#searchHostTextField").eraseText(6);
//        clickOn("#searchHostTextField").write("User");
//        assertEquals(3, listView.getItems().size());
//
//        clickOn("#searchHostTextField").write("3");
//        assertEquals(1, listView.getItems().size());
//        assertEquals("Game3", listView.getItems().getFirst().name());
//
//        clickOn("#searchHostTextField").write("4");
//        assertEquals(0, listView.getItems().size());
//
//
//        ListView<User> list = lookup("#usersList").queryAs(ListView.class);
//
//        clickOn("#searchTextField").write("User");
//        assertEquals(3, list.getItems().size());
//
//        clickOn("#searchTextField").write("1");
//        assertEquals(1, list.getItems().size());
//
//        clickOn("#searchTextField").write("12313");
//        assertEquals(0, list.getItems().size());
//    }
//
//}
