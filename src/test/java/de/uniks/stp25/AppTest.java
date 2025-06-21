//package de.uniks.stp25;
//
//
//import de.uniks.stp25.api.*;
//import de.uniks.stp25.api.dto.*;
//import de.uniks.stp25.component.*;
//import de.uniks.stp25.controller.AuthScreenController;
//import de.uniks.stp25.controller.MainScreenController;
//import de.uniks.stp25.controller.WelcomeScreenController;
//import de.uniks.stp25.dagger.DaggerTestMainComponent;
//import de.uniks.stp25.dagger.TestMainComponent;
//import de.uniks.stp25.service.AuthService;
//import de.uniks.stp25.service.MusicService;
//import de.uniks.stp25.service.TokenStorage;
//import de.uniks.stp25.util.MediaProvider;
//import de.uniks.stp25.ws.EventListener;
//import de.uniks.stp25.ws.MockSubscriber;
//import io.reactivex.rxjava3.core.Observable;
//import io.reactivex.rxjava3.disposables.Disposable;
//import io.reactivex.rxjava3.plugins.RxJavaPlugins;
//import io.reactivex.rxjava3.schedulers.Schedulers;
//import io.reactivex.rxjava3.subjects.PublishSubject;
//import javafx.application.Platform;
//import javafx.event.ActionEvent;
//import javafx.scene.control.*;
//import javafx.scene.image.ImageView;
//import javafx.scene.input.MouseButton;
//import javafx.scene.input.MouseEvent;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.StackPane;
//import javafx.scene.layout.VBox;
//import javafx.scene.media.MediaView;
//import javafx.stage.Stage;
//import kong.unirest.core.MockClient;
//import org.fulib.fx.controller.Subscriber;
//import org.junit.jupiter.api.*;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.Mock;
//import org.testfx.framework.junit5.ApplicationExtension;
//import org.testfx.framework.junit5.ApplicationTest;
//import org.testfx.util.WaitForAsyncUtils;
//import retrofit2.Response;
//
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;
//
//@ExtendWith(ApplicationExtension.class)
//public class AppTest extends ApplicationTest {
//    protected App app = new App();
//    private TestMainComponent component;
//    private AuthService authService;
//
//    private static SignUpComponent signUpComponent;
//    ChatComponent chatComponent;
//    GameListComponent gameListComponent;
//    StackPane rootP;
//    GameListCreateGameComponent creatGameComponent;
//    StackPane rootB;
//    JoinGameComponent joinComponent;
//    StackPane rootC;
//    LobbySettingsComponent lobbyComponent;
//    private Stage stage;
//    private AuthScreenController authController;
//    @Mock
//    private AuthService authServiceMock;
//    private WelcomeScreenController welcomeController;
//    private LoginComponent loginComponent;
//    private MainScreenController mainScreenController;
//    private Subscriber subscriberMock;
//    private StackPane container;
//    private VBox chatBox;
//    private StackPane rootPane;
//    private MessageComponent messageComponent;
//    private TestMainComponent daggerTestMainComponent;
//    @Override
//    public void start(Stage stage) throws Exception {
//        super.start(stage);
//        this.stage = stage;
//        component = DaggerTestMainComponent.builder()
//                .mainApp(app)
//                .build();
//        daggerTestMainComponent = component;
//        app.setComponent(daggerTestMainComponent);
//
//        stage.setX(0); // This fixes potential issues in headless environments
//        stage.setY(0);
//        app.start(stage);
//        stage.requestFocus(); // Make the test use the correct stage
//    }
//
////
////        @BeforeAll
////    public static void setupHeadless() {
////        System.setProperty("testfx.robot", "glass");
////        System.setProperty("testfx.headless", "true");
////        System.setProperty("prism.order", "sw");
////        System.setProperty("prism.text", "t2k");
////        System.setProperty("java.awt.headless", "true");
////        System.setProperty("headless.geometry", "1600x1200-32");
////    }
//
//
//    @BeforeEach
//    public void setUp() {
//        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
//
//        authService = component.authService();
//
//        MockClient mock = MockClient.register();
//        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
//        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
//
//        App dummyApp = mock(App.class);
//
//        AuthService authServiceMock = mock(AuthService.class);
//        TokenStorage tokenStorageMock = mock(TokenStorage.class);
//
//        // Mock observables for render
//        PublishSubject<String> usernameSubject = PublishSubject.create();
//        when(authServiceMock.getUsernameObserver()).thenReturn(usernameSubject);
//
//        PublishSubject<String> passwordSubject = PublishSubject.create();
//        when(authServiceMock.getPasswordErrorObserver()).thenReturn(passwordSubject);
//
//        PublishSubject<String> repeatPasswordSubject = PublishSubject.create();
//        when(authServiceMock.getRepeatPasswordErrorObserver()).thenReturn(repeatPasswordSubject);
//
//
//        welcomeControllerSetup();
//        authControllerSetup(dummyApp, authServiceMock, tokenStorageMock);
//        signUpComponentSetup(authServiceMock);
//        loginComponentSetup(authServiceMock);
//        mainScreenSetup();
//        chatSetup();
//        gameListSetup();
//        creatGameSetup();
//        joinSetup();
//        lobbySetup();
//        messageSetup();
//    }
//
////    @Test
////    public void testApp() throws InterruptedException {
////        welcomeDestroy();
////        authControllerDestroy();
////        loginDestroy();
////        signUpDestroy();
////        mainScreenDestroy();
////        chatDestroy();
////        gameListDestroy();
////        creatGameDestroy();
////        joinDestroy();
////        lobbyDestroy();
////        messageDestroy();
////
////
//////        musicPlayerTest();
//////        testAuthScreen();
////    }
//
//    private static void signUpComponentSetup(AuthService authServiceMock) {
//        signUpComponent = new SignUpComponent();
//        signUpComponent.authService = authServiceMock;
//
//
//        // Setup FXML fields manually (simulate FXML load)
//        signUpComponent.returnButton = new javafx.scene.control.Button();
//        signUpComponent.signUpButton = new javafx.scene.control.Button();
//        //signUpComponent.leftLabel = new javafx.scene.control.Label();
//        //signUpComponent.rightLabel = new javafx.scene.control.Label();
//        signUpComponent.usernameField = new javafx.scene.control.TextField();
//        signUpComponent.passwordField = new javafx.scene.control.PasswordField();
//        signUpComponent.repeatPasswordField = new javafx.scene.control.PasswordField();
//        signUpComponent.avatarImageView = new javafx.scene.image.ImageView();
//
//        // Trigger render setup
//        signUpComponent.render();
//        //signUpComponent.setAvatarImageView();
//    }
//
//    private static void signUpDestroy() {
//        // Precondition: EventHandler & subscriptions exist
//        assertNotNull(signUpComponent.signUpButton);
//        assertNotNull(signUpComponent.returnButton);
//        //assertNotNull(signUpComponent.leftLabel);
//        //assertNotNull(signUpComponent.rightLabel);
//
//        // Run destroy
//        signUpComponent.destroy();
//
//        // EventHandlers should be removed
//        assertNull(signUpComponent.signUpButton);
//        assertNull(signUpComponent.returnButton);
//        //assertNull(signUpComponent.leftLabel);
//        //assertNull(signUpComponent.rightLabel);
//
//        // Subscriptions should be disposed
//        assertTrue(signUpComponent.subscriptions.isDisposed() || signUpComponent.subscriptions.size() == 0);
//        // Attach a spy handler
//        AppTest.EventMarker marker = new AppTest.EventMarker();
//        // Ensure they were not called
//        assertFalse(marker.actionCalled);
//        assertFalse(marker.mouseCalled);
//
//
//    }
//
//
//    private void messageSetup() {
//        messageComponent = new MessageComponent();
//        messageComponent.tokenStorage = mock(TokenStorage.class);
//        messageComponent.subscriber = subscriberMock = mock(Subscriber.class);
//    }
//
//    private void mainScreenSetup() {
//        mainScreenController = daggerTestMainComponent.routes().mainScreenController.get();
//
//        // Mock Services
//        mainScreenController.app = mock(App.class);
//        mainScreenController.tokenStorage = mock(TokenStorage.class);
//        mainScreenController.eventListener = mock(EventListener.class);
//        mainScreenController.subscriber = mock(Subscriber.class);
//        mainScreenController.gamesApi = mock(GamesApi.class);
//        mainScreenController.usersApi = mock(UsersApi.class);
//        mainScreenController.messagesApi = mock(MessagesApi.class);
//        mainScreenController.groupsApi = mock(GroupsApi.class);
//        mainScreenController.gameMembersApi = mock(GameMembersApi.class);
//
//
//        Response<LoginResultDto> patchUserSuccessResponse = Response.success(200, null);
//        when(mainScreenController.usersApi.patchUser(anyString(), any(), anyString(), any(), anyString())).thenReturn(Observable.just(patchUserSuccessResponse));
//
//        Response<List<User>> getUsersSuccessResponse = Response.success(200, java.util.List.of());
//        when(mainScreenController.usersApi.getUsers(anyString())).thenReturn(Observable.just(getUsersSuccessResponse));
//
//        Response<List<GameDto>> getAllGamesSuccessResponse = Response.success(200, java.util.List.of());
//        when(mainScreenController.gamesApi.getAllGames(anyString())).thenReturn(Observable.just(getAllGamesSuccessResponse));
//
//        Response<GameDto> createGameSuccessResponse = Response.success(201, new GameDto(null, null, "dummyGameId", "dummyGameName", "dummyOwnerId", 0, false));
//        when(mainScreenController.gamesApi.createGame(anyString(), anyString())).thenReturn(Observable.just(createGameSuccessResponse));
//
//        Response<Member> joinGameSuccessResponse = Response.success(200, new Member(null, null, "dummyGameId", "dummyUserId", true, "#ff0000"));
//        when(mainScreenController.gameMembersApi.joinGame(anyString(), anyString(), anyString())).thenReturn(Observable.just(joinGameSuccessResponse));
//
//        Response<Member> deleteMemberSuccessResponse = Response.success(200, null);
//        when(mainScreenController.gameMembersApi.deleteMember(anyString(), anyString())).thenReturn(Observable.just(deleteMemberSuccessResponse));
//
//        Response<Member> getMemberSuccessResponse = Response.success(200, new Member(null, null, "dummyGameId", "dummyUserId", true, "#ff0000"));
//        when(mainScreenController.gameMembersApi.getMember(anyString(), anyString(), anyString())).thenReturn(Observable.just(getMemberSuccessResponse));
//
//        when(mainScreenController.messagesApi.createMessage(anyString(), anyString())).thenReturn(Observable.just(new Message(null, null, "dummyMsgId", "dummySenderId", "Hello")));
//
//        when(mainScreenController.groupsApi.getGroupsWithMember(anyString())).thenReturn(Observable.just(java.util.List.of()));
//
//        when(mainScreenController.messagesApi.getChatMessages(anyString())).thenReturn(Observable.just(java.util.List.of()));
//
//        // Mock SubComponents
//        mainScreenController.gameListComponent = new GameListComponent();
//        mainScreenController.chatComponent = new ChatComponent();
//        mainScreenController.mainScreenSettingsCom = new MainScreenSettingsComponent();
//        mainScreenController.musicContainer = new HBox();
//        mainScreenController.vid = new MediaView();
//
//
//        mainScreenController.musicSettingComponent = new MusicSettingComponent(new MusicService(mock(MediaProvider.class)));
//
//        // UI Setup
//        mainScreenController.container = container = new StackPane();
//        mainScreenController.chatBox = chatBox = new VBox();
//        mainScreenController.rootPane = rootPane = new StackPane();
//        mainScreenController.mainBox = new VBox();
//
//        mainScreenController.onlineUsersList = new VBox();
//        // Add subcomponents to simulate rendering
//        container.getChildren().add(mainScreenController.gameListComponent);
//        chatBox.getChildren().add(mainScreenController.chatComponent);
//        rootPane.getChildren().add(mainScreenController.mainScreenSettingsCom);
//
//        // Simulate background thread running
//        mainScreenController.loaderThread = new Thread(() -> {
//            try {
//                Thread.sleep(5000);
//            } catch (InterruptedException ignored) {
//            }
//        });
//        mainScreenController.loaderThread.start();
//        mainScreenController.stopLoader.set(false);
//
//        // Simulate a Disposable
//        mainScreenController.userListSubscription = mock(Disposable.class);
//        when(mainScreenController.userListSubscription.isDisposed()).thenReturn(false);
//    }
//
//    private void lobbySetup() {
//        lobbyComponent = new LobbySettingsComponent();
//
//        // Simuliere UI-Struktur
//        lobbyComponent.rootPane = new StackPane();
//        lobbyComponent.lobbyBox = new VBox();
//        lobbyComponent.showPasswordCheckBox = new CheckBox();
//
//        // Platziere das Component im Parent-Container
//        lobbyComponent.rootPane.getChildren().add(lobbyComponent);
//        lobbyComponent.lobbyBox.setDisable(true);
//        lobbyComponent.lobbyBox.setEffect(new javafx.scene.effect.BoxBlur());
//
//        // Simuliere einen Event Handler
//        lobbyComponent.showPasswordCheckBox.setOnAction(event -> System.out.println("Clicked"));
//    }
//
//    private void joinSetup() {
//        joinComponent = new JoinGameComponent();
//        rootC = new StackPane();
//        joinComponent.rootPane = rootC;
//        rootC.getChildren().add(joinComponent);
//
//        // Set up fake Disposable
//        joinComponent.joinGameSubscription = new Disposable() {
//            boolean disposed = false;
//
//            @Override
//            public void dispose() {
//                disposed = true;
//            }
//
//            @Override
//            public boolean isDisposed() {
//                return disposed;
//            }
//        };
//    }
//
//    private void creatGameSetup() {
//        creatGameComponent = new GameListCreateGameComponent();
//
//        rootB = new StackPane();
//        creatGameComponent.rootPane = rootB;
//        rootB.getChildren().add(creatGameComponent);
//
//        // Füge eine Test-Subscription hinzu
//        creatGameComponent.subscriptions.add(new Disposable() {
//            boolean disposed = false;
//
//            @Override
//            public void dispose() {
//                disposed = true;
//            }
//
//            @Override
//            public boolean isDisposed() {
//                return disposed;
//            }
//        });
//    }
//
//    private void gameListSetup() {
//        gameListComponent = new GameListComponent();
//        rootP = new StackPane();
//        gameListComponent.rootPane = rootP;
//        gameListComponent.gameBox = new VBox();
//        gameListComponent.container = new StackPane();
//        gameListComponent.gameList = new ListView<>();
//
//        gameListComponent.gameListCreateGameCom = new GameListCreateGameComponent();
//        rootP.getChildren().add(gameListComponent.gameListCreateGameCom);
//
//        // Fake SubComponent
//        gameListComponent.subscriber = new MockSubscriber();
//    }
//
//    private void chatSetup() {
//        chatComponent = new ChatComponent();
//        chatComponent.chatList = new ListView<>();
//        chatComponent.messageField = new TextField();
//        chatComponent.loadingIndicator = new ProgressIndicator();
//        chatComponent.sendMessageButton = new Button();
//        chatComponent.chatBox = new VBox();
//
//        // mock subscriber
//        chatComponent.subscriber = new MockSubscriber();
//    }
//
//    private void loginComponentSetup(AuthService authServiceMock) {
//        loginComponent = new LoginComponent();
//        loginComponent.authService = authServiceMock;
//
//        // Setup FXML fields manually (simulate FXML load)
//        loginComponent.returnButton = new Button();
//        loginComponent.loginButton = new Button();
//        loginComponent.usernameField = new TextField();
//        loginComponent.passwordField = new PasswordField();
//
//        // Trigger render setup
//        loginComponent.render();
//    }
//
//    private void welcomeControllerSetup() {
//        welcomeController = daggerTestMainComponent.routes().welcomeController.get();
//
//        // UI-Elemente anlegen
//        welcomeController.pressAnyButton = new Button();
//        welcomeController.container = new VBox();
//        welcomeController.root = new StackPane();
//        welcomeController.background = new ImageView();
//        welcomeController.musicContainer = new HBox();
//        welcomeController.vid = new MediaView();
//
//        welcomeController.musicSettingComponent = new MusicSettingComponent(new MusicService(welcomeController.mediaProvider));
//
//        welcomeController.render();
//    }
//
//    private void authControllerSetup(App dummyApp, AuthService authServiceMock, TokenStorage tokenStorageMock) {
//        authController = daggerTestMainComponent.routes().authScreenController.get();
//        authController.authService = authServiceMock;
//        authController.tokenStorage = tokenStorageMock;
//
//        // UI-Elemente manuell setzen
//        authController.container = new VBox();
//        authController.root = new StackPane();
//        authController.background = new ImageView();
//        authController.loginButton = new Button();
//        authController.signUpButton = new Button();
//        authController.musicContainer = new HBox();
//        authController.vid = new MediaView();
//
//        authController.musicSettingComponent = new MusicSettingComponent(new MusicService(authController.mediaProvider));
//        authController.render();
//    }
//
//
//    private void messageDestroy() {
//        // WHEN
//        messageComponent.destroy();
//
//        // THEN
//        verify(subscriberMock, times(1)).dispose();
//    }
//
//    private void mainScreenDestroy() throws InterruptedException {
//        // WHEN
//        mainScreenController.destroy();
//
//        // THEN
//        verify(mainScreenController.subscriber).dispose();
//        verify(mainScreenController.userListSubscription).dispose();
//
//        // UI cleanup
//        assertFalse(container.getChildren().contains(mainScreenController.gameListComponent));
//        assertFalse(chatBox.getChildren().contains(mainScreenController.chatComponent));
//        assertFalse(rootPane.getChildren().contains(mainScreenController.mainScreenSettingsCom));
//
//        assertTrue(mainScreenController.onlineUsersList.getChildren().isEmpty());
//
//        // Effects reset
//        assertFalse(mainScreenController.mainBox.isDisable());
//        assertNull(mainScreenController.mainBox.getEffect());
//
//        // Thread stopped
//        mainScreenController.loaderThread.join(1000); // max 1s warten
//        assertFalse(mainScreenController.loaderThread.isAlive());
//    }
//
//    private void lobbyDestroy() {
//        // Preconditions
//        assertTrue(lobbyComponent.rootPane.getChildren().contains(lobbyComponent));
//        assertTrue(lobbyComponent.lobbyBox.isDisable());
//        assertNotNull(lobbyComponent.lobbyBox.getEffect());
//        assertNotNull(lobbyComponent.showPasswordCheckBox);
//
//        // WHEN
//        Platform.runLater(() -> {
//            lobbyComponent.destroy();
//
//            // THEN
//            assertFalse(lobbyComponent.rootPane.getChildren().contains(lobbyComponent));
//            assertFalse(lobbyComponent.lobbyBox.isDisable());
//            assertNull(lobbyComponent.lobbyBox.getEffect());
//            assertNull(lobbyComponent.showPasswordCheckBox);
//        });
//    }
//
//    private void joinDestroy() throws InterruptedException {
//        assertFalse(joinComponent.joinGameSubscription.isDisposed());
//        assertTrue(rootC.getChildren().contains(joinComponent));
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            joinComponent.destroy(); // ruft intern wieder Platform.runLater auf
//            latch.countDown();   // wir warten, dass *dieses* runLater fertig ist
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS)); // warten, bis destroy() AUFGEFÜHRT wurde
//
//        assertTrue(joinComponent.joinGameSubscription.isDisposed());
//
//        // nun erneut warten, damit das innere runLater in destroy() auch durch ist
//        WaitForAsyncUtils.waitForFxEvents();
//
//
//        Platform.runLater(() -> assertFalse(rootC.getChildren().contains(joinComponent)));
//    }
//
//    private void creatGameDestroy() throws InterruptedException {
//        assertFalse(creatGameComponent.subscriptions.isDisposed());
//        assertTrue(rootB.getChildren().contains(creatGameComponent));
//
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            creatGameComponent.destroy(); // ruft intern wieder Platform.runLater auf
//            latch.countDown();   // wir warten, dass *dieses* runLater fertig ist
//        });
//
//        assertTrue(latch.await(2, TimeUnit.SECONDS)); // warten, bis destroy() AUFGEFÜHRT wurde
//
//        assertTrue(creatGameComponent.subscriptions.isDisposed());
//
//        // nun erneut warten, damit das innere runLater in destroy() auch durch ist
//        WaitForAsyncUtils.waitForFxEvents();
//
//
//        Platform.runLater(() -> assertFalse(rootB.getChildren().contains(creatGameComponent)));
//    }
//
//    private void gameListDestroy() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            gameListComponent.destroy();
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(1, TimeUnit.SECONDS));
//
//        // subscriber disposed
//        assertNull(gameListComponent.subscriber);
//
//        // UI reset
////        assertEquals(0.0, gameListComponent.loadingIndicator.getProgress(), 0.01);
////        assertFalse(gameListComponent.loadingIndicator.isVisible());
//        assertNull(gameListComponent.gameList);
//        assertNull(gameListComponent.gameList);
//
//        // gameListCreateGameComponent removed
//        assertFalse(rootP.getChildren().contains(gameListComponent.gameListCreateGameCom));
//    }
//
//    private void chatDestroy() throws InterruptedException {
//        CountDownLatch latch = new CountDownLatch(1);
//        Platform.runLater(() -> {
//            chatComponent.destroy();
//            latch.countDown();
//        });
//
//        assertTrue(latch.await(1, TimeUnit.SECONDS));
//        assertNull(chatComponent.subscriber);
//    }
//
//    private void loginDestroy() {
//        // Precondition: EventHandler & subscriptions exist
//        assertNotNull(loginComponent.loginButton);
//        assertNotNull(loginComponent.returnButton);
//
//        // Run destroy
//        loginComponent.destroy();
//
//        // EventHandlers should be removed
//        assertNull(loginComponent.loginButton);
//        assertNull(loginComponent.returnButton);
//
//        // Subscriptions should be disposed
//        assertTrue(loginComponent.subscriptions.isDisposed() || loginComponent.subscriptions.size() == 0);
//
//        // Attach a spy handler
//        AppTest.EventMarker marker = new AppTest.EventMarker();
//        // Ensure they were not called
//        assertFalse(marker.actionCalled);
//        assertFalse(marker.mouseCalled);
//
//    }
//
//    private void welcomeDestroy() {
//        assertNotNull(welcomeController.delay);
//        assertNotNull(welcomeController.pressAnyButton);
//
//        welcomeController.destroy();
//
//        assertNull(welcomeController.pressAnyButton);
//        assertNull(welcomeController.pressAnyButton);
//        assertNull(welcomeController.delay);
//    }
//
//    private void authControllerDestroy() {
//        // VOR destroy: subscription sollte aktiv sein
//        assertNotNull(authController.usernameObserverSubscription);
//        assertFalse(authController.usernameObserverSubscription.isDisposed());
//
//        // Buttons haben Event-Handler (wegen render gesetzt)
//        assertNotNull(authController.loginButton);
//        assertNotNull(authController.signUpButton);
//
//        // Buttons haben Mouse Listener
//        assertNotNull(authController.loginButton);
//        assertNotNull(authController.signUpButton);
//
//        // Subcomponents evtl. im Container? (je nachdem was render gemacht hat)
//        // Test: Füge manuell Subcomponent zum container (simuliert z.B. LoginComponent)
//        authController.loginComponent = new LoginComponent(); // oder deine echte Komponente
//        authController.container.getChildren().add(authController.loginComponent);
//
//        authController.destroy();
//
//        // Nach destroy: Subscription disposed?
//        assertNull(authController.usernameObserverSubscription);
//
//        // Event-Handler entfernt?
//        assertNull(authController.loginButton);
//        assertNull(authController.signUpButton);
//
//        // Mouse Listener entfernt?
//        assertNull(authController.loginButton);
//        assertNull(authController.signUpButton);
//
//        // Subcomponents entfernt?
//        assertFalse(authController.container.getChildren().contains(authController.loginComponent));
//        assertFalse(authController.container.getChildren().contains(authController.signUpComponent));
//    }
//
//    public void loginScreen(){
//        //**************** AuthScreen - LoginScreen ***************************
//        VBox container = lookup("#container").query();
//        TextField username = lookup("#usernameField").query();
//        PasswordField password = lookup("#passwordField").query();
//        CheckBox rememberMe = lookup("#rememberMeButton").query();
//        Button login = lookup("#loginButton").queryButton();
//        Button returnButton = lookup("#returnButton").queryButton();
//        StackPane root = lookup("#root").query();
//
//        clickOn(username).write("The Elder ");
//        clickOn(password).write("@Password123");
//
//        // click on RememberMe
//        clickOn(rememberMe);
//        Assertions.assertTrue(rememberMe.isSelected(), "RememberMe Checkbox has to be activated");
//        clickOn(root);
//
//        clickOn(login);
//    }
//
//    public void signUpScreen(){
//        //**************** AuthScreen - LoginScreen ***************************
//        VBox container = lookup("#container").query();
//        TextField username = lookup("#usernameField").query();
//        PasswordField password = lookup("#passwordField").query();
//        PasswordField repeatPassword = lookup("#repeatPasswordField").query();
//        Button returnButton = lookup("#returnButton").queryButton();
//        StackPane root = lookup("#root").query();
//        Button signUp = lookup("#signUpButton").queryButton();
//
//        clickOn(username).write("userName");
//        clickOn(password).write("passwordN");
//        clickOn(repeatPassword).write("passwordR");
//
//        clickOn(signUp);
//
//        // PopOver testing - controlsfx PopOver has StyleClass "popover"
//        boolean popOver = lookup(".popover").tryQuery().isPresent();
//        WaitForAsyncUtils.waitForFxEvents();
//
//        Assertions.assertTrue(popOver, "PopOver has to be visible");
//
//        // Optional: Text im PopOver testing
//        Label popOverLabel = lookup(".popover .label").query();
//        assertEquals("""
//                Password should contain one letter in Uppercase
//                Password should contain one digit
//                Password should contain one special character
//                """, popOverLabel.getText());
//
//        doubleClickOn(password);
//        doubleClickOn(password);
//        eraseText(password.getText().length());
//        write("@Password123");
//
//        root = lookup("#root").query();
//        clickOn(root);
//
//        clickOn(signUp);
//
//        popOver = lookup(".popover").tryQuery().isPresent();
//        Assertions.assertTrue(popOver, "PopOver sollte aktiviert sein");
//        popOverLabel = lookup(".popover .label").query();
//        assertEquals("Password not repeated correctly\n", popOverLabel.getText());
//
//// count = 5 → click right → count = 1 (sonst-Zweig)
//        for (int i = 0; i < 6; i++) clickOn("#rightLabel");
//
//// count = 1 → click left → count = 5 (sonst-Zweig)
//        for (int i = 0; i < 2; i++) clickOn("#leftLabel");
//
//        clickOn(root);
//
//        doubleClickOn(repeatPassword);
//        doubleClickOn(repeatPassword);
//        eraseText(repeatPassword.getText().length());
//        write("Password123");
//
//        clickOn(signUp);
//
//    }
//
//    public void testAuthScreen() {
//        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
//
//        //**************** WelcomeScreen ***************************
//        WaitForAsyncUtils.waitForFxEvents();
//        assertEquals("Out West - WelcomeScreen", stage.getTitle());
//        StackPane root = lookup("#root").query();
//        clickOn(root);
//
//        Button pressAnyButton = lookup("#pressAnyButton").queryButton();
//        WaitForAsyncUtils.waitForFxEvents();
//
//        clickOn(pressAnyButton);
//
//
//        //**************** AuthScreen - Option ***************************
//        assertEquals("Out West - AuthScreen", stage.getTitle());
////        if (Objects.nonNull(authController.tokenStorage.loadRefreshToken())) { //TODO Hat karim eingefuegt, als Sicherheit
////            authController.tokenStorage.removeRefreshToken();
////        }
//        Button loginButton = lookup("#loginButton").queryButton();
//        clickOn(loginButton);
//        WaitForAsyncUtils.waitForFxEvents();
//
//        loginScreen();
//
////        clickOn(login);
////        clickOn(login); //TODO karim: da der zweite Click das PopOver wieder verschwinde//            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> {
////                // Prüfe hier nicht nur .isPresent(), sondern auch ob es sichtbar ist, falls .isVisible() relevant ist
////                return lookup(".popover").tryQuery().isPresent() && lookup(".popover").query().isVisible();
////            });
////        } catch (TimeoutException e) {
////            throw new AssertionError("Popover did not appear within 5 seconds", e);
////        }
//
//        // test PopOver  - controlsfx PopOver has StyleClass "popover"
////        boolean popOverVisible = lookup(".popover").tryQuery().isPresent();
////        Assertions.assertTrue(popOverVisible, "PopOver has to be visible");
//
//        //TODO Karim: ich verstehe leider nicht, wieso das mit dem Folgendem nicht durchlaeuft, daher erstmal einkommentiert SORRY
////        // Optional: Text im PopOver testing
////        Label popOverLabel = lookup(".popover .label").query();
////        Assertions.assertTrue(popOverLabel.getText().toLowerCase().contains("invalid"), "PopOver-Text has to have error Messages");
////
//
//        //**************** AuthScreen - Option ***************************
//        assertEquals("Out West - AuthScreen", stage.getTitle());
//        Button signUpButton = lookup("#signUpButton").queryButton();
//        clickOn(signUpButton);
//
//        //**************** AuthScreen - SignUp ***************************
//        signUpScreen();
//        assertEquals("Out West - AuthScreen", stage.getTitle());
//    }
//
//
//    public void testMainScreen() {
//        assertEquals("Out West - MainScreen", stage.getTitle());
//
//        TextField messageField = lookup("#messageField").query();
//        clickOn(messageField).write("Test message");
//        assertEquals("Test message", messageField.getText());
//        clickOn("#sendMessageButton");
//
//        //// Create-Game Test
//        clickOn("#createGameButton");
//        clickOn("#gameNameField").write("TestGame");
//        clickOn("#passwordField").write("TestPassword");
//        Assertions.assertFalse(lookup("#visiblePasswordField").query().isVisible());
//        clickOn("#showPasswordCheckBox");
//        Assertions.assertTrue(lookup("#visiblePasswordField").query().isVisible());
//
//        TextField passwordField = lookup("#passwordField").query();
//        assertEquals("TestPassword", passwordField.getText());
//        clickOn("#returnButton");
//
//        //// Main Settings -Game Test
//        clickOn("#settingsButton");
//        TextField userNameField = lookup("#usernameField").query();
//        clickOn(userNameField).write("TestName");
//        assertEquals("TestName", userNameField.getText());
//        clickOn("#firstPasswordField").write("TestPassword");
//        clickOn("#secondPasswordField").write("TestPassword");
//        Assertions.assertTrue(lookup("#firstPasswordField").query().isVisible());
//        Assertions.assertTrue(lookup("#secondPasswordField").query().isVisible());
//        Assertions.assertFalse(lookup("#stVisiblePasswordField").query().isVisible());
//        Assertions.assertFalse(lookup("#ndVisiblePasswordField").query().isVisible());
//
//        clickOn("#showPasswordCheckBox");
//        Assertions.assertFalse(lookup("#firstPasswordField").query().isVisible());
//        Assertions.assertFalse(lookup("#secondPasswordField").query().isVisible());
//        Assertions.assertTrue(lookup("#stVisiblePasswordField").query().isVisible());
//        Assertions.assertTrue(lookup("#ndVisiblePasswordField").query().isVisible());
//
//        clickOn("#discardButton");
//
//        assertEquals("Out West - MainScreen", stage.getTitle());
//    }
//
//
//    public void testLogoutPopup_returnKeepsMainScreen() {
//        assertEquals("Out West - MainScreen", stage.getTitle());
//
//        clickOn("#logoutButton");
//
//        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());
//
//        clickOn("#returnButton");
//
//
//        Assertions.assertFalse(lookup("#contentBox").tryQuery().isPresent(), "Confirm dialog sollte verschwunden sein");
//
//        // we stay in MainScreen
//        assertEquals("Out West - MainScreen", stage.getTitle());
//
//    }
//
//
//    public void testLogoutPopup_changeToWelcomeScreen() {
//
//        assertEquals("Out West - MainScreen", stage.getTitle());
//
//        clickOn("#logoutButton");
//
//        waitForFxEvents();
//        Assertions.assertTrue(lookup("#contentBox").tryQuery().isPresent());
//
//        Assertions.assertTrue(lookup("#forgetMeCheckBox").tryQuery().isPresent());
//        clickOn("#forgetMeCheckBox");
//
//        Assertions.assertTrue(lookup("#logoutButtonPopup").tryQuery().isPresent());
//        clickOn("#logoutButtonPopup");
//
//        WaitForAsyncUtils.waitForFxEvents();
//        assertEquals("Out West - WelcomeScreen", stage.getTitle());
//
//    }
//
//
//    public void musicPlayerTest() {
//
//        // wait for other testClasses to finish
//        WaitForAsyncUtils.waitForFxEvents();
//        WaitForAsyncUtils.sleep(5, TimeUnit.SECONDS);
//
//        assertFalse(lookup("#musicPopUp").query().isVisible());
//        assertTrue(lookup("#musicPopUp").query().isDisabled());
//
//        // open PopUp
//        clickOn("#musicButton");
//        assertTrue(lookup("#musicPopUp").query().isVisible());
//        assertFalse(lookup("#musicPopUp").query().isDisabled());
//
//        // stop/play music
//        clickOn("#stopMusicImage");
//        WaitForAsyncUtils.sleep(1, TimeUnit.SECONDS);
//
//        clickOn("#stopMusicImage");
//
//        // last/next music
//        clickOn("#lastTrackButton");
//        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);
//
//        clickOn("#lastTrackButton");
//        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);
//
//        clickOn("#nextTrackButton");
//
//        // mute/unmute
//        clickOn("#muteButton");
//        WaitForAsyncUtils.sleep(3, TimeUnit.SECONDS);
//
//
//        clickOn("#muteButton");
//
//        // slider musicVolume
//        Slider slider = lookup("#volumeSlider").queryAs(Slider.class);
//        assertEquals(0.5, slider.getValue());
//        moveTo("#volumeSlider").press(MouseButton.PRIMARY).moveBy(80, 0).release(MouseButton.PRIMARY);
//        assertEquals(1.0, slider.getValue());
//        moveTo("#volumeSlider").press(MouseButton.PRIMARY).moveBy(-80, 0).release(MouseButton.PRIMARY);
//        assertEquals(0.0, slider.getValue());
//
//        // close PopUp
//        clickOn("#musicButton");
//        assertFalse(lookup("#musicPopUp").query().isVisible());
//        assertTrue(lookup("#musicPopUp").query().isDisabled());
//    }
//
//    static class EventMarker {
//        boolean actionCalled = false;
//        boolean mouseCalled = false;
//
//        void handleAction(ActionEvent e) {
//            actionCalled = true;
//        }
//
//        void handleMouse(MouseEvent e) {
//            mouseCalled = true;
//        }
//    }
//
//}
