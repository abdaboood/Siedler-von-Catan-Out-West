package de.uniks.stp25;

import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.controller.*;
import de.uniks.stp25.service.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.fulib.fx.FulibFxApp;

import java.io.IOException;

public class App extends FulibFxApp {
    private Stage stage;

    private AuthController authCon;
    private GameRoomController gameRoomCon;
    private MainController mainCon;
    private MainScreenController mainScreenCon;

    //TODO Alle Dependencies muessen entsprechend gekennzeichnet werden
    // eventuell mit Dagger und Co optimieren -- alles eine Frage der Zeit

    private AuthService authService;
    private GameService gameService;
    private MessageService messageService;
    private UserService userService;
    private WebSocketService webSocketService;

    private PioneersApiService apiService;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.stage.setScene(new Scene(new Label("Loading...")));
        this.stage.setTitle("Out West");

        // TODO In der Anfangsphase
        // Fuer lokale Tests anderer Screens - koennt Ihr hier euren jeweiligen Screen aufrufen
        //this.showAuthScreen();
        show("/mainScreen");
        //this.showMainScreen();
        this.stage.show();
    }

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
