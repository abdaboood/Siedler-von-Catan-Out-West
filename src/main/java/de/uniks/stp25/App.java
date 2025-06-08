package de.uniks.stp25;

import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.ws.ClientEndpoint;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import kong.unirest.core.Unirest;
import org.fulib.fx.FulibFxApp;

import javax.inject.Inject;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

import static javafx.scene.input.KeyEvent.KEY_PRESSED;

public class App extends FulibFxApp {
    @Inject
    AuthService authService;
    @Inject
    AuthenticationApi authenticationApi;
    private MainComponent mainComp;
    private ClientEndpoint endpoint;

    @Inject
    public App() {
        super();
        this.mainComp = DaggerMainComponent.builder().mainApp(this).build();
    }

    // for testing
    void setComponent(MainComponent mainComponent) {
        this.mainComp = mainComponent;
    }

    @Override
    public void start(Stage primaryStage) {
        Font.loadFont(getClass().getResourceAsStream("/icons/Ravie Regular.ttf"), 12);
        if (Objects.isNull(endpoint)) {
            try {
                endpoint = new ClientEndpoint(new URI(Constants.WS_URL));
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
        }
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

            if (System.getenv("CI") != null) {
                primaryStage.setWidth(1024);
                primaryStage.setHeight(768);
                primaryStage.setFullScreen(true);
            } else {
                primaryStage.setWidth(1600);
                primaryStage.setHeight(800);
            }

            // Set minimal window size
            primaryStage.setMinWidth(1200);
            primaryStage.setMinHeight(750);
            autoRefresher().setup(Path.of("src/main/resources/de/uniks/stp25"));

            primaryStage.setTitle("Out West");
            show("/welcomeScreen");
        } catch (Exception e) {
            System.err.println("Failed to start application: " + e.getMessage());
            e.printStackTrace(System.err);
        }
    }

    @Override
    public void stop() {
        System.out.println("App is stopping. Attempting to log out...");

        AuthService authService = mainComp.authService();

        if (authService != null) {
            authService.logout(
                    false, // 'forgetMe' auf false setzen
                    () -> System.out.println("Logged out successfully during shutdown."),
                    throwable -> System.err.println("Error during logout on shutdown: " + throwable.getMessage())
            );

            try {
                Thread.sleep(1000); // 1000 Millisekunden = 1 Sekunde
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Shutdown interrupted while waiting for logout.");
            }
        } else {
            System.err.println("AuthService was null during shutdown. Cannot perform logout.");
        }

        Unirest.shutDown();
        super.stop();
    }

    public void seedWebSockets(ClientEndpoint clientEndpoint) {
        this.endpoint = clientEndpoint;
    }
}