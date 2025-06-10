/*
package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.api.dto.GameDto;
import de.uniks.stp25.api.dto.Member;
import javafx.stage.Stage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Map;

public class LobbyScreenControllerTest extends ControllerTest {

    protected Stage stage;
    protected App app = new App();

    private GameDto game = new GameDto(null, null, "game1", "my Game", "user1", 2, false);
    private Member member1 = new Member(null, null, "game1", "user1", false, "");
    private Member member2 = new Member(null, null, "game1", "user2", false, "");

    // reused code for UI tests from my old project
    public void start(Stage stage) throws Exception {
        super.start(stage);

        // give scene the correct testing parameters
        tokenStorage.setUserId("user1");
        app.show("/lobbyScreen", Map.of("activeGame", game));
    }

    @Test
    public void getReadyTest() {
        // TODO click on get ready/not ready and test if it is shown correctly
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void kickMemberTest() {
        // TODO kick a member and test if it is shown correctly
        //Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void memberJoinsTest() {
        // TODO add a member and test if it is shown correctly
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void changeColourTest() {
        // TODO change users colour and test if it is shown correctly
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void leaveGameTest() {
        // TODO leave the game (as Host) and test if it is shown correctly/you can give someone else Host status
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void startGameTest() {
        // TODO start the game and test if it is shown correctly
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }

    @Test
    public void settingsTest() {
        // TODO open the settings, change the Groupname and test if it is shown correctly
        // Setup
        Assertions.assertEquals("Out West - LobbyScreen", stage.getTitle());

        // Action

        // Result
    }
}

 */


