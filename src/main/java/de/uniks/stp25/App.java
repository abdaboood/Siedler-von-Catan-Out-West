package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.controller.*;
//import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.service.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import org.fulib.fx.FulibFxApp;

import java.io.IOException;
import java.nio.file.Path;

import static javafx.scene.input.KeyEvent.KEY_PRESSED;


public class App extends FulibFxApp {
    private Stage stage;

    private AuthController authCon;
    private GameRoomController gameRoomCon;
    private MainController mainCon;
    private MainScreenController mainScreenCon;
    private MainComponent component;

    //TODO Alle Dependencies muessen entsprechend gekennzeichnet werden
    // eventuell mit Dagger und Co optimieren -- alles eine Frage der Zeit

    private AuthService authService;
    private GameService gameService;
    private MessageService messageService;
    private UserService userService;
    private WebSocketService webSocketService;

    private PioneersApiService apiService;

    public App() {
        super();
        this.component = DaggerMainComponent.builder().mainApp(this).build();
    }

    @Override
    public void start(Stage primaryStage) {
        try {

            // Starting the framework, initializes all the necessary components
            super.start(primaryStage);

            // Registering the routes of the application. See Routing.java for more information.
            registerRoutes(component.routes());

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
            show("/mainScreen");


        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    /*
     this.stage = primaryStage;
        this.stage.setScene(new Scene(new Label("Loading...")));
        this.stage.setTitle("Out West");

        // TODO In der Anfangsphase
        // Fuer lokale Tests anderer Screens - koennt Ihr hier euren jeweiligen Screen aufrufen
        //this.showAuthScreen();
        show("/mainScreen");
        //this.showMainScreen();
        this.stage.show();
     */

    public void show(Controller controller) {
        cleanUp();
        controller.init();
        try {
            //TODO
            // Im Moment wirft hier es eine Exception
            // Implementiere esrstmal authService

            stage.getScene().setRoot(controller.render());
            stage.sizeToScene();

        } catch (IOException ex) {
            ex.printStackTrace();
            return;
        }
        cleanUp();
        stage.setTitle(controller.getTitle());
    }

    public void showAuthScreen() {
        authCon = new AuthController(this);
        show(authCon);
    }

    public void showMainScreen() {
        mainScreenCon = new MainScreenController();

        show(mainScreenCon);
    }

    public void showGameRoomScreen() {
        //TODO
        //GameRoomController implementieren

        // gameRoomCon = new GameRoomController(this);
        // show(gameRoomCon);
    }

    private void cleanUp() {
        if (authCon != null) {
            authCon.destroy();
            authCon = null;
        }
        if (gameRoomCon != null) {
            gameRoomCon.destroy();
            gameRoomCon = null;
        }
        if (mainCon != null) {
            mainCon.destroy();
            mainCon = null;
        }
    }

    @Override
    public void stop() {

        cleanUp();
        /*TODO Alle Services und Verbindungen abmelden
            also logout
            unirest.shutdown
            und alle websocket trennen
        */

    }
}
