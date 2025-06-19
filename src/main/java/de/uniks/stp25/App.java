package de.uniks.stp25;

import de.uniks.stp25.api.AuthenticationApi;
import de.uniks.stp25.component.GroupMemberList;
import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.hex.record.HexSidePair;
import de.uniks.stp25.util.Constants;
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
    Boolean test;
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
    private GroupMemberList groupMemberList;
    private HexSidePair lastClickedLocation;

    @Inject
    public App() {
        super();
        this.mainComp = DaggerMainComponent.builder().mainApp(this).build();
        this.mainComp.inject(this);

    }

    // for testing
    public void setComponent(MainComponent mainComponent) {
        this.mainComp = mainComponent;
        this.mainComp.inject(this);
    }

    @Override
    public void start(Stage primaryStage) {
        Font.loadFont(getClass().getResourceAsStream("/icons/Ravie Regular.ttf"), 12);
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

            primaryStage.setMaximized(true);


            if (Constants.isRunningInCI()){
                // Set minimal window size
                primaryStage.setMinWidth(1200);
                primaryStage.setMinHeight(750);
            } else {
                primaryStage.setMinWidth(1400);
                primaryStage.setMinHeight(850);
            }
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

        if (authService != null && tokenStorage != null && tokenStorage.getUserId() != null) {
            CountDownLatch logoutLatch = new CountDownLatch(1);
            authService.logout(
                    false,
                    () -> {
                        System.out.println("Logged out successfully during shutdown (async).");
                        logoutLatch.countDown();
                    },
                    throwable -> {
                        System.err.println("Error during logout on shutdown (async): " + throwable.getMessage());
                        logoutLatch.countDown();
                    }
            );
            try {
                logoutLatch.await(2, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Shutdown interrupted while waiting for logout completion.");
            }
        } else {
            System.out.println("No active user session or AuthService/TokenStorage not available for logout.");
        }
        if (eventListener != null) {
            eventListener.close();
            System.out.println("WebSocket connection definitively closed.");
        } else {
            System.err.println("EventListener was null during shutdown. Cannot close WebSocket.");
        }
        if (okHttpClient != null) {
            okHttpClient.dispatcher().cancelAll();
            okHttpClient.dispatcher().executorService().shutdownNow();
            okHttpClient.connectionPool().evictAll();
            // okHttpClient.cache().close(); // TODO: vielleicht fuer zukunft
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

        Unirest.shutDown();
        System.out.println("Unirest HTTP client shut down.");
        super.stop();
        System.out.println("App.stop() completed. JVM should now terminate.");
    }

    public void seedWebSockets(ClientEndpoint clientEndpoint) {
        this.endpoint = clientEndpoint;
    }

    public GroupMemberList getGroupMemberList() {
        return groupMemberList;
    }

    public void setGroupMemberList(GroupMemberList groupMemberList) {
        this.groupMemberList = groupMemberList;
    }

    public HexSidePair getLastClickedLocation() {
        return lastClickedLocation;
    }
    public void setLastClickedLocation(HexSidePair lastClickedLocation) {
        this.lastClickedLocation = lastClickedLocation;
    }
}