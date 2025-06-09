package de.uniks.stp25;

import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.ws.ClientEndpoint;
import de.uniks.stp25.ws.EventListener;
import javafx.scene.input.KeyCode;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import kong.unirest.core.Unirest;
import okhttp3.OkHttpClient;
import org.fulib.fx.FulibFxApp;

import javax.inject.Inject;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static javafx.scene.input.KeyEvent.KEY_PRESSED;

public class App extends FulibFxApp {
    @Inject
    public EventListener eventListener;
    @Inject
    AuthService authService;
    @Inject
    AuthenticationApi authenticationApi;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    OkHttpClient okHttpClient;
    private MainComponent mainComp;
    private ClientEndpoint endpoint;

    @Inject
    public App() {
        super();
        this.mainComp = DaggerMainComponent.builder().mainApp(this).build();
        this.mainComp.inject(this);

    }

    // for testing
    void setComponent(MainComponent mainComponent) {
        this.mainComp = mainComponent;
        this.mainComp.inject(this);
    }

    @Override
    public void start(Stage primaryStage) {
        Font.loadFont(getClass().getResourceAsStream("/icons/Ravie Regular.ttf"), 12);
//        if (Objects.isNull(endpoint)) {
//            try {
//                endpoint = new ClientEndpoint(new URI(Constants.WS_URL));
//            } catch (URISyntaxException e) {
//                throw new RuntimeException(e);
//            }
//        }
        try {

            // Starting the framework, initializes all the necessary components
            super.start(primaryStage);

            // Registering the routes of the application. See Routing.java for more information.
            registerRoutes(mainComp.routes());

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
        System.out.println("App is stopping. Performing graceful shutdown...");

        // --- Start der kritischen Shutdown-Logik ---

        // 1. Asynchronen Logout versuchen (wenn AuthService verfügbar und Benutzer eingeloggt)
        if (authService != null && tokenStorage != null && tokenStorage.getUserId() != null) {
            CountDownLatch logoutLatch = new CountDownLatch(1);
            authService.logout(
                    false, // 'forgetMe' auf false setzen
                    () -> {
                        System.out.println("Logged out successfully during shutdown (async).");
                        logoutLatch.countDown();
                    },
                    throwable -> {
                        System.err.println("Error during logout on shutdown (async): " + throwable.getMessage());
                        logoutLatch.countDown(); // Trotz Fehler weitermachen
                    }
            );
            try {
                // Warten Sie eine kurze Zeit auf den Abschluss des Logouts.
                logoutLatch.await(2, TimeUnit.SECONDS); // Max. 2 Sekunden warten
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Shutdown interrupted while waiting for logout completion.");
            }
        } else {
            System.out.println("No active user session or AuthService/TokenStorage not available for logout.");
        }

        // 2. WebSocket-Verbindung immer schließen
        //    Dies ist unabhängig vom Logout-Erfolg oder der Verfügbarkeit des AuthService.
        if (eventListener != null) {
            eventListener.close();
            System.out.println("WebSocket connection definitively closed.");
        } else {
            System.err.println("EventListener was null during shutdown. Cannot close WebSocket.");
        }
        if (okHttpClient != null) {
            okHttpClient.dispatcher().cancelAll(); // Alle laufenden Anfragen abbrechen
            okHttpClient.dispatcher().executorService().shutdownNow(); // Dispatcher-Pool sofort beenden
            okHttpClient.connectionPool().evictAll(); // Alle Verbindungen im Pool schließen
            // okHttpClient.cache().close(); // Falls Sie einen Cache nutzen
            // Warten Sie eventuell kurz, damit die Threads Zeit haben, sich zu beenden.
            try {
                if (!okHttpClient.dispatcher().executorService().awaitTermination(5, TimeUnit.SECONDS)) {
                    System.err.println("OkHttp Dispatcher executor did not terminate in time.");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("OkHttp Client resources explicitly shut down.");
        } else {
            System.err.println("OkHttpClient was null during shutdown. Cannot explicitly shut down its resources.");
        }

        // 3. Unirest (HTTP-Client) herunterfahren
        Unirest.shutDown();
        System.out.println("Unirest HTTP client shut down.");

        // --- Ende der kritischen Shutdown-Logik ---

        // Der Aufruf der Superklasse am Ende
        super.stop();
        System.out.println("App.stop() completed. JVM should now terminate.");
    }

    public void seedWebSockets(ClientEndpoint clientEndpoint) {
        this.endpoint = clientEndpoint;
    }
}
