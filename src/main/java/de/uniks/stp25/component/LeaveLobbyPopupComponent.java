package de.uniks.stp25.component;

import de.uniks.stp25.App;
import de.uniks.stp25.api.GameMembersApi;
import de.uniks.stp25.api.GamesApi;
import de.uniks.stp25.api.PioneersApiService;
import de.uniks.stp25.api.UsersApi;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import de.uniks.stp25.api.dto.User;
import de.uniks.stp25.service.TokenStorage;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.util.StringConverter;
import org.fulib.fx.annotation.controller.Component;
import retrofit2.Response;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component(view = "LeaveLobbyPopup.fxml")
public class LeaveLobbyPopupComponent extends StackPane {

    @FXML
    ComboBox<Member> memberComboBox;
    @FXML
    Button leaveAsHostButton;
    @FXML
    Button deleteGameButton;
    @FXML
    VBox memberSection;
    @FXML
    VBox memberConfirmSection;

    @FXML
    public VBox mainBox;

    @Inject
    App app;
    @Inject
    GamesApi apiService;
    @Inject
    GameMembersApi gameMembersApi;
    @Inject
    UsersApi usersApi;
    @Inject
    public TokenStorage tokenStorage;

    public GameDto gameDto;
    public String currentGameId;
    public String currentUserId;

    @Inject
    public LeaveLobbyPopupComponent() {}

    @FXML
    private void initialize() {
        //Platform.runLater(this::initIfPossible);
    }

    private void initIfPossible() {
        if (gameDto == null || tokenStorage.getUserId() == null) {
            System.out.println("Fehler: gameDto oder User nicht gesetzt.");
            return;
        }

        String userId = tokenStorage.getUserId();
        String gameId = gameDto._id();

        apiService.getGame(gameId)
                .subscribe(response -> {
                    if (!response.isSuccessful()) {
                        System.out.println("Fehler beim Abrufen des Spiels: " + response.code());
                        return;
                    }
                    String hostId = response.body().owner();
                    boolean isHost = hostId.equals(userId);
                    Platform.runLater(() -> setupUI(gameId, userId, isHost));
                }, error -> {
                    System.out.println("Fehler bei getGame: " + error.getMessage());
                });
    }

    private void setupUI(String gameId, String userId, boolean isHost) {
        this.currentGameId = gameId;
        this.currentUserId = userId;

        // both sections are initially hidden
        memberSection.setVisible(false);
        memberSection.setManaged(false);
        memberConfirmSection.setVisible(false);
        memberConfirmSection.setManaged(false);

        if (isHost) {
            memberSection.setVisible(true);
            memberSection.setManaged(true);
            loadMembers();
        } else {
            memberConfirmSection.setVisible(true);
            memberConfirmSection.setManaged(true);
        }
    }

    private void loadMembers() {
        Observable<Response<List<Member>>> membersObs = gameMembersApi.getMembers(currentGameId);
        Observable<Response<List<User>>> usersObs = usersApi.getUsers(tokenStorage.getAccessToken());

        Observable.zip(membersObs, usersObs, (membersRes, usersRes) -> {
            if (!membersRes.isSuccessful() || !usersRes.isSuccessful()) {
                throw new RuntimeException("Fehler beim Laden von Members oder Users");
            }

            List<Member> members = membersRes.body().stream()
                    .filter(m -> !m.userId().equals(currentUserId))
                    .collect(Collectors.toList());

            Map<String, String> userIdToName = usersRes.body().stream()
                    .collect(Collectors.toMap(User::_id, User::name));

            return new Object[]{members, userIdToName};
        }).subscribe(result -> {
            List<Member> members = (List<Member>) result[0];
            Map<String, String> userIdToName = (Map<String, String>) result[1];

            Platform.runLater(() -> {
                memberComboBox.getItems().setAll(members);
                leaveAsHostButton.setDisable(true);

                memberComboBox.setConverter(new StringConverter<>() {
                    @Override
                    public String toString(Member member) {
                        if (member == null) return "";
                        return userIdToName.getOrDefault(member.userId(), member.userId());
                    }

                    @Override
                    public Member fromString(String string) {
                        return null;
                    }
                });

                memberComboBox.getSelectionModel().selectedItemProperty().addListener((obs, o, n) ->
                        leaveAsHostButton.setDisable(n == null));
            });

        }, error -> {
            System.out.println("Fehler beim Laden von Members oder Users: " + error.getMessage());
        });
    }



    @FXML
    public void onLeaveAsHostClicked() {
        Member selected = memberComboBox.getValue();
        if (selected == null) {
            System.out.println("Kein Member ausgewählt!");
            return;
        }

        System.out.println("Starte Host-Transfer an: " + selected.userId());
        System.out.println("Aktueller Host (UserID): " + currentUserId);

        apiService.patchGame(currentGameId, selected.userId(), gameDto.name(), null)
                .flatMap(response -> {
                    if (response.isSuccessful()) {
                        System.out.println("Host erfolgreich übertragen.");
                        return gameMembersApi.deleteMember(currentGameId, currentUserId);
                    } else {
                        System.out.println("Fehler beim Host-Transfer: " + response.code());
                        return Observable.error(new RuntimeException("Host-Transfer fehlgeschlagen"));
                    }
                })
                .subscribe(deleteResponse -> {
                    if (deleteResponse.isSuccessful()) {
                        System.out.println("Host hat das Spiel verlassen.");
                        Platform.runLater(this::goToMainScreen);
                    } else {
                        System.out.println("Fehler beim Verlassen der Lobby nach Hostwechsel: " + deleteResponse.code());
                    }
                }, error -> {
                    System.out.println("Fehler beim Hostwechsel: " + error.getMessage());
                });
    }

    @FXML
    public void onDeleteGameClicked() {
        System.out.println("Versuche, das Spiel zu löschen...");
        apiService.deleteGame(currentGameId)
                .subscribe(response -> {
                    if (response.isSuccessful()) {
                        System.out.println("Spiel wurde erfolgreich gelöscht.");
                        Platform.runLater(this::goToMainScreen);
                    } else {
                        System.out.println("Fehler beim Löschen des Spiels: " + response.code());
                    }
                }, error -> {
                    System.out.println("Fehler beim Löschen des Spiels: " + error.getMessage());
                });
    }

    @FXML
    public void onLeaveAsMemberClicked() {
        if (memberSection.isVisible()) {
            System.out.println("Warnung: Host klickt auf Member-Leave!");
            return;
        }

        gameMembersApi.deleteMember(currentGameId, currentUserId)
                .subscribe(response -> {
                    if (response.isSuccessful()) {
                        System.out.println("Spiel erfolgreich verlassen.");
                        Platform.runLater(this::goToMainScreen);
                    } else {
                        System.out.println("Fehler beim Verlassen: " + response.code());
                    }
                }, error -> {
                    System.out.println("Fehler beim Verlassen des Spiels: " + error.getMessage());
                });
    }

    @FXML
    public void onCloseClicked() {
        if (getParent() instanceof Pane parent) {
            parent.getChildren().remove(this);
        }
        if (mainBox != null) {
            mainBox.setEffect(null);
            mainBox.setDisable(false);
        }
    }

    private void goToMainScreen() {
        app.show("/mainScreen");
    }
    public void setGameDto(GameDto gameDto) {
        this.gameDto = gameDto;

        if (tokenStorage.getUserId() == null || gameDto == null) {
            System.out.println("Fehler: gameDto oder User nicht gesetzt.");
            return;
        }

        String userId = tokenStorage.getUserId();
        String gameId = gameDto._id();

        this.currentUserId = userId;
        this.currentGameId = gameId;

        apiService.getGame(gameId)
                .subscribe(response -> {
                    if (!response.isSuccessful()) {
                        System.out.println("Fehler beim Abrufen des Spiels: " + response.code());
                        return;
                    }

                    String hostId = response.body().owner();
                    boolean isHost = hostId.equals(userId);
                    Platform.runLater(() -> setupUI(gameId, userId, isHost));
                }, error -> {
                    System.out.println("Fehler bei getGame: " + error.getMessage());
                });
    }
}

