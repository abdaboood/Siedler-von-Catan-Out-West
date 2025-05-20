package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.service.*;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.fulib.fx.FulibFxApp;

import javax.inject.Inject;
import java.nio.file.Path;

import static javafx.scene.input.KeyEvent.KEY_PRESSED;

public class App extends FulibFxApp {
    private final MainComponent mainComp;

    //TODO Alle Dependencies muessen entsprechend gekennzeichnet werden
    // eventuell mit Dagger und Co optimieren -- alles eine Frage der Zeit

    private AuthService authService;
    private GameService gameService;
    private MessageService messageService;
    private UserService userService;
    private WebSocketService webSocketService;
    private PioneersApiService apiService;
    private int count;

    @Inject
    public App() {
        super();
        this.mainComp = DaggerMainComponent.builder().mainApp(this).build();
    }

    @Override
    public void start(Stage primaryStage) {
        try {

            // Starting the framework, initializes all the necessary components
            super.start(primaryStage);

            // Registering the routes of the application. See Routing.java for more information.
            registerRoutes(mainComp.routes());

            // TODO WHAT IS THIS?
            stage().addEventHandler(KEY_PRESSED, event -> {
                if (event.getCode() == KeyCode.F5) {
                    this.refresh();
                }
            });

            // Set default window size
            primaryStage.setWidth(1200);
            primaryStage.setHeight(800);

            // Set minimal window size
            primaryStage.setMinWidth(720);
            primaryStage.setMinHeight(480);
            autoRefresher().setup(Path.of("src/main/resources/de/uniks/stp25"));

            primaryStage.setTitle("Out West");
            show("/welcomeScreen");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void show(String route, int count) {
        setCount(count);
        show(route);
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getCount() {
        return count;
    }

    @Override
    public void stop() {
        /*TODO Alle Services und Verbindungen abmelden
            alle CONTROLLER Destroy
            also logout
            unirest.shutdown
            und alle websocket trennen
        */
    }
}
